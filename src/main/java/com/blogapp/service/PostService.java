package com.blogapp.service;

import com.blogapp.dto.PostFilterDto;
import com.blogapp.dto.PostsReqDto;
import com.blogapp.dto.PostsResDto;
import com.blogapp.entity.Post;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.mapper.PostMapper;
import com.blogapp.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    private static final String SORT_FIELD_PUBLISHED_AT = "publishedAt";

    private final PostRepository postRepository;
    private final TagService tagService;
    private final PostMapper postMapper;

    public PostService(PostRepository postRepository,
                       TagService tagService,
                       PostMapper postMapper) {
        this.postRepository = postRepository;
        this.tagService = tagService;
        this.postMapper = postMapper;
    }


    @Transactional(readOnly = true)
    public Page<PostsResDto> searchPublishedPosts(PostFilterDto filter) {

        normalizeFilter(filter);

        List<String> authors = filter.getAuthor();
        boolean filterByAuthors = !authors.isEmpty();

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
                filterByAuthors ? authors : List.of(""),
                publishedFrom,
                publishedBefore,
                filterByTags,
                filterByTags ? tagIds : List.of(-1L),
                buildPageable(filter));

        return page.map(postMapper::toPostResDto);
    }


    @Transactional(readOnly = true)
    public List<String> searchAuthors(String keyword) {

        String cleanKeyword = (keyword == null) ? "" : keyword.trim().toLowerCase();

        return postRepository.searchPublishedAuthors("%" + cleanKeyword + "%");
    }


    @Transactional(readOnly = true)
    public List<PostsResDto> getDraftPosts() {
        return postMapper.toPostResDtoList(
                postRepository.findByIsPublishedFalseOrderByUpdatedAtDesc());
    }


    @Transactional(readOnly = true)
    public PostsResDto getPublishedPostById(Long id) {

        Post post = postRepository.findByIdAndIsPublishedTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with ID: " + id));

        return postMapper.toPostResDtoWithComments(post);
    }


    @Transactional(readOnly = true)
    public PostsReqDto getPostForEdit(Long id) {
        return postMapper.toPostReqDto(findPostOrThrow(id));
    }


    @Transactional
    public PostsResDto createPost(PostsReqDto postsReqDto) {

        Post post = postMapper.toPost(postsReqDto);
        applyDerivedFields(post);
        post.setTags(tagService.resolveTags(postsReqDto.getTagIds(), collectNewTagNames(postsReqDto)));

        return postMapper.toPostResDto(postRepository.save(post));
    }


    @Transactional
    public PostsResDto updatePost(Long id, PostsReqDto postsReqDto) {

        Post post = findPostOrThrow(id);

        postMapper.updatePostFields(post, postsReqDto);
        applyDerivedFields(post);

        post.getTags().clear();
        post.getTags().addAll(
                tagService.resolveTags(postsReqDto.getTagIds(), collectNewTagNames(postsReqDto)));

        return postMapper.toPostResDto(post);
    }


    @Transactional
    public void deletePost(Long id) {
        postRepository.delete(findPostOrThrow(id));
    }

    //helper methods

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

        if (filter.getAuthor() == null) {
            filter.setAuthor(new ArrayList<>());
        }
        filter.getAuthor().removeIf(name -> name == null || name.isBlank());

        if (filter.getTagId() == null) {
            filter.setTagId(new ArrayList<>());
        }
        filter.getTagId().removeIf(tagId -> tagId == null);

        if (filter.getStart() == null || filter.getStart() < 1) {
            filter.setStart(1);
        }
        if (filter.getLimit() == null || filter.getLimit() < 1 || filter.getLimit() > MAX_LIMIT) {
            filter.setLimit(MAX_LIMIT);
        }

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
}