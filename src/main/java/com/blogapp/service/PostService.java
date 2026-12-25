package com.blogapp.service;

import com.blogapp.dto.PostFilterDto;
import com.blogapp.dto.PostsReqDto;
import com.blogapp.dto.PostsResDto;
import com.blogapp.dto.UserResDto;
import com.blogapp.entity.Post;
import com.blogapp.entity.Role;
import com.blogapp.entity.User;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.mapper.PostMapper;
import com.blogapp.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PostService {

    public static final int MAX_LIMIT = 10;
    private static final int EXCERPT_WORD_LIMIT = 50;
    private static final Pattern WORD_PATTERN = Pattern.compile("\\S+");

    //representing the published date field.
    private static final String SORT_FIELD_PUBLISHED_AT = "publishedAt";

    private final PostRepository postRepository;
    private final TagService tagService;
    private final UserService userService;
    private final PostMapper postMapper;

    public PostService(PostRepository postRepository,
                       TagService tagService,
                       UserService userService,
                       PostMapper postMapper) {
        this.postRepository = postRepository;
        this.tagService = tagService;
        this.userService = userService;
        this.postMapper = postMapper;
    }

    //  Reading all Published Posts
    @Transactional(readOnly = true)
    public Page<PostsResDto> searchPublishedPosts(PostFilterDto filter) {

        normalizeFilter(filter);

        List<Long> authorIds = filter.getAuthorId();
        boolean filterByAuthors = !authorIds.isEmpty();

        List<Long> tagIds = filter.getTagId();
        boolean filterByTags = !tagIds.isEmpty();

        LocalDateTime publishedFrom = (filter.getPublishedFrom() == null)
                ? LocalDate.of(1900, 1, 1).atStartOfDay()
                : filter.getPublishedFrom().atStartOfDay();

        LocalDateTime publishedBefore = (filter.getPublishedTo() == null)
                ? LocalDate.of(2999, 12, 31).atStartOfDay()
                : filter.getPublishedTo().plusDays(1).atStartOfDay();

        Page<Post> page = postRepository.searchPublishedPosts(
                toLikePattern(filter.getSearch()),
                filterByAuthors,
                filterByAuthors ? authorIds : List.of(-1L),
                publishedFrom,
                publishedBefore,
                filterByTags,
                filterByTags ? tagIds : List.of(-1L),
                buildPageable(filter));

        User viewer = userService.findCurrentUser().orElse(null);

        return page.map(post -> toDto(post, viewer));
    }

    //normalize the received data field from the user
    private void normalizeFilter(PostFilterDto filter) {

        if (filter.getSearch() == null) {
            filter.setSearch("");
        }
        if (filter.getTagSearch() == null) {
            filter.setTagSearch("");
        }
        if (filter.getAuthorSearch() == null) {
            filter.setAuthorSearch("");
        }

        if (filter.getAuthorId() == null) {
            filter.setAuthorId(new ArrayList<>());
        }
        filter.getAuthorId().removeIf(authorId -> authorId == null);

        if (filter.getTagId() == null) {
            filter.setTagId(new ArrayList<>());
        }
        filter.getTagId().removeIf(tagId -> tagId == null);

//        Pagination validation

        if (filter.getStart() == null || filter.getStart() < 1) {
            filter.setStart(1);
        }
        if (filter.getLimit() == null || filter.getLimit() < 1 || filter.getLimit() > MAX_LIMIT) {
            filter.setLimit(MAX_LIMIT);
        }

//      Sorting validation
        if (!SORT_FIELD_PUBLISHED_AT.equals(filter.getSortField())) {
            filter.setSortField(SORT_FIELD_PUBLISHED_AT);
        }
        if (!"asc".equalsIgnoreCase(filter.getOrder()) && !"desc".equalsIgnoreCase(filter.getOrder())) {
            filter.setOrder("desc");
        }
        filter.setOrder(filter.getOrder().toLowerCase());
    }

    private Pageable buildPageable(PostFilterDto filter) {

        int pageIndex = (filter.getStart() - 1) / filter.getLimit();

        Sort.Direction direction = "asc".equals(filter.getOrder())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Sort sort = Sort.by(direction, SORT_FIELD_PUBLISHED_AT)
                .and(Sort.by(direction, "id"));

        return PageRequest.of(pageIndex, filter.getLimit(), sort);
    }

    private String toLikePattern(String text) {
        return "%" + text.trim().toLowerCase() + "%";
    }


    // Admin can see all drafts and Authors can see only their own drafts.
    @Transactional(readOnly = true)
    public List<PostsResDto> getDraftPosts() {

        User user = currentUserOrThrow();

        List<Post> drafts = (user.getRole() == Role.ADMIN)
                ? postRepository.findByIsPublishedFalseOrderByUpdatedAtDesc()
                : postRepository.findByIsPublishedFalseAndUserIdOrderByUpdatedAtDesc(user.getId());

        return drafts.stream()
                .map(post -> toDto(post, user))
                .toList();
    }

    // Public page: unpublished posts are hidden
    @Transactional(readOnly = true)
    public PostsResDto getPublishedPostById(Long id) {

        Post post = postRepository.findByIdAndIsPublishedTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with ID: " + id));

        PostsResDto dto = postMapper.toPostResDtoWithComments(post);
        dto.setCanManage(canManage(post, userService.findCurrentUser().orElse(null)));

        return dto;
    }

    @Transactional(readOnly = true)
    public PostsReqDto getPostForEdit(Long id) {
        return postMapper.toPostReqDto(findManageablePost(id, currentUserOrThrow()));
    }

    // form for "Create Post" with the logged-in user preselected as author
    @Transactional(readOnly = true)
    public PostsReqDto newPostForm() {

        PostsReqDto form = new PostsReqDto();
        form.setAuthorId(currentUserOrThrow().getId());

        return form;
    }

    // Admin: every registered user.
    @Transactional(readOnly = true)
    public List<UserResDto> getAuthorOptions() {

        User user = currentUserOrThrow();

        return (user.getRole() == Role.ADMIN)
                ? userService.getAllUsers()
                : List.of(new UserResDto(user.getId(), user.getName()));
    }

    //  Writing posts

    @Transactional
    public PostsResDto createPost(PostsReqDto postsReqDto) {

        User currentUser = currentUserOrThrow();

        Post post = postMapper.toPost(postsReqDto);
        post.setUser(resolveAuthor(postsReqDto.getAuthorId(), currentUser, currentUser));
        applyDerivedFields(post);
        post.setTags(tagService.resolveTags(postsReqDto.getTagIds(), collectNewTagNames(postsReqDto)));

        return postMapper.toPostResDto(postRepository.save(post));
    }

    @Transactional
    public PostsResDto updatePost(Long id, PostsReqDto postsReqDto) {

        User currentUser = currentUserOrThrow();
        Post post = findManageablePost(id, currentUser);

        postMapper.updatePostFields(post, postsReqDto);
        post.setUser(resolveAuthor(postsReqDto.getAuthorId(), currentUser, post.getUser()));
        applyDerivedFields(post);

        post.getTags().clear();
        post.getTags().addAll(
                tagService.resolveTags(postsReqDto.getTagIds(), collectNewTagNames(postsReqDto)));

        return postMapper.toPostResDto(post);
    }

    @Transactional
    public void deletePost(Long id) {
        postRepository.delete(findManageablePost(id, currentUserOrThrow()));
    }

    //  Authorization helpers
    private User currentUserOrThrow() {
        return userService.findCurrentUser()
                .orElseThrow(() -> new AccessDeniedException("Please log in"));
    }

    //helper method for searchPublishedPosts
    private PostsResDto toDto(Post post, User viewer) {

        PostsResDto dto = postMapper.toPostResDto(post);
        dto.setCanManage(canManage(post, viewer));

        return dto;
    }

    // an admin manages every post anyone else only their own
    private boolean canManage(Post post, User user) {
        return user != null
                && (user.getRole() == Role.ADMIN || post.getUser().getId().equals(user.getId()));
    }

    private void checkCanManage(Post post, User user) {
        if (!canManage(post, user)) {
            throw new AccessDeniedException("You do not have permission to manage this post");
        }
    }

    // Used by CommentService
    public void checkCanManage(Post post) {
        checkCanManage(post, userService.findCurrentUser().orElse(null));
    }

    private Post findManageablePost(Long id, User user) {

        Post post = findPostOrThrow(id);
        checkCanManage(post, user);

        return post;
    }


    private User resolveAuthor(Long requestedAuthorId, User currentUser, User fallback) {

        if (currentUser.getRole() != Role.ADMIN || requestedAuthorId == null) {
            return fallback;
        }

        return userService.getById(requestedAuthorId);
    }

    // Other helpers
    private Post findPostOrThrow(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with ID: " + id));
    }

    private List<String> collectNewTagNames(PostsReqDto form) {

        List<String> names = new ArrayList<>(form.getNewTagNames());

        if (form.getNewTagInput() != null && !form.getNewTagInput().isBlank()) {
            names.add(form.getNewTagInput());
        }

        return names;
    }

    private void applyDerivedFields(Post post) {

        if (Boolean.TRUE.equals(post.getIsPublished()) && post.getPublishedAt() == null) {
            post.setPublishedAt(LocalDateTime.now());
        }

        post.setExcerpt(generateExcerpt(post.getContent()));
    }

    private String generateExcerpt(String content) {

        if (content == null || content.isBlank()) {
            return "";
        }

        String trimmedContent = content.trim();
        String excerpt = trimmedContent;

        Matcher matcher = WORD_PATTERN.matcher(trimmedContent);
        int wordCount = 0;

        while (matcher.find()) {
            wordCount++;
            if (wordCount == EXCERPT_WORD_LIMIT) {
                excerpt = trimmedContent.substring(0, matcher.end());
                break;
            }
        }

        return excerpt.replaceAll("\\s+", " ");
    }

}