package com.blogapp.controller;

import com.blogapp.dto.CommentReqDto;
import com.blogapp.dto.PostFilterDto;
import com.blogapp.dto.PostsReqDto;
import com.blogapp.dto.PostsResDto;
import com.blogapp.dto.TagResDto;
import com.blogapp.dto.UserResDto;
import com.blogapp.service.PostService;
import com.blogapp.service.TagService;
import com.blogapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller ("posts")
public class PostController {

    private final PostService postService;
    private final TagService tagService;
    private final UserService userService;

    public PostController(PostService postService, TagService tagService, UserService userService) {
        this.postService = postService;
        this.tagService = tagService;
        this.userService = userService;
    }

    // Public pages
    @GetMapping("/")
    public String listPosts(@ModelAttribute("filter") PostFilterDto filter,
                            BindingResult bindingResult,
                            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage",
                    "Some parameters were invalid, so default values were used.");
        }

        Page<PostsResDto> page = postService.searchPublishedPosts(filter);

        int currentPage = page.getNumber() + 1;
        int limit = filter.getLimit();


        List<TagResDto> matchingTags = tagService.searchTags(filter.getTagSearch());
        Set<Long> matchingTagIds = matchingTags.stream()
                .map(TagResDto::getId)
                .collect(Collectors.toSet());

        List<UserResDto> matchingAuthors = userService.searchPublishedAuthors(filter.getAuthorSearch());
        Set<Long> matchingAuthorIds = matchingAuthors.stream()
                .map(UserResDto::getId)
                .collect(Collectors.toSet());

        model.addAttribute("matchingTags", matchingTags);
        model.addAttribute("matchingTagIds", matchingTagIds);
        model.addAttribute("selectedTags", tagService.getTagsByIds(filter.getTagId()));
        model.addAttribute("matchingAuthors", matchingAuthors);
        model.addAttribute("matchingAuthorIds", matchingAuthorIds);
        model.addAttribute("selectedAuthors", userService.getAuthorsByIds(filter.getAuthorId()));

        model.addAttribute("posts", page.getContent());
        model.addAttribute("totalPosts", page.getTotalElements());
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", Math.max(page.getTotalPages(), 1));
        model.addAttribute("hasPrevious", page.hasPrevious());
        model.addAttribute("hasNext", page.hasNext());
        model.addAttribute("prevUrl", buildPageUrl(filter, (currentPage - 2) * limit + 1));
        model.addAttribute("nextUrl", buildPageUrl(filter, currentPage * limit + 1));

        return "posts/list";
    }

    @GetMapping("/posts/{id}")
    public String viewPost(@PathVariable Long id, Model model) {

        model.addAttribute("post", postService.getPublishedPostById(id));
        model.addAttribute("commentForm", new CommentReqDto());

        return "posts/details";
    }

    // Drafts
    @GetMapping("/drafts")
    public String listDrafts(Model model) {

        model.addAttribute("drafts", postService.getDraftPosts());

        return "posts/drafts";
    }

    //  Create Post
    @GetMapping("/posts/create")
    public String showCreateForm(Model model) {

        PostsReqDto postForm = postService.newPostForm();
        model.addAttribute("postForm", postForm);
        prepareForm(model, postForm, "/posts", "/posts/refresh", "Create Post");

        return "posts/create";
    }

    //

    @PostMapping("/posts/refresh")
    public String refreshCreateForm(@ModelAttribute("postForm") PostsReqDto postForm,
                                    BindingResult bindingResult,
                                    @RequestParam(required = false) Long removeTagId,
                                    @RequestParam(required = false) String removeNewTag,
                                    Model model) {

        tagService.applyTagActions(postForm, removeTagId, removeNewTag);
        prepareForm(model, postForm, "/posts", "/posts/refresh", "Create Post");

        return "posts/create";
    }

    //Save Post
    @PostMapping("/posts")
    public String savePost(@Valid @ModelAttribute("postForm") PostsReqDto postForm,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            prepareForm(model, postForm, "/posts", "/posts/refresh", "Create Post");
            return "posts/create";
        }

        PostsResDto savedPost;
        try {
            savedPost = postService.createPost(postForm);
        } catch (DataIntegrityViolationException ex) {
            showSaveConflict(bindingResult);
            prepareForm(model, postForm, "/posts", "/posts/refresh", "Create Post");
            return "posts/create";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Post created successfully.");

        return redirectAfterSave(savedPost);
    }

    //  Edit/ Update Post

    @GetMapping("/posts/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {

        PostsReqDto postForm = postService.getPostForEdit(id);
        model.addAttribute("postForm", postForm);
        prepareForm(model, postForm, "/posts/" + id + "/update", "/posts/" + id + "/refresh", "Edit Post");

        return "posts/edit";
    }

    @PostMapping("/posts/{id}/refresh")
    public String refreshEditForm(@PathVariable Long id,
                                  @ModelAttribute("postForm") PostsReqDto postForm,
                                  BindingResult bindingResult,
                                  @RequestParam(required = false) Long removeTagId,
                                  @RequestParam(required = false) String removeNewTag,
                                  Model model) {

        tagService.applyTagActions(postForm, removeTagId, removeNewTag);
        prepareForm(model, postForm, "/posts/" + id + "/update", "/posts/" + id + "/refresh", "Edit Post");

        return "posts/edit";
    }

    @PostMapping("/posts/{id}/update")
    public String updatePost(@PathVariable Long id,
                             @Valid @ModelAttribute("postForm") PostsReqDto postForm,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {

        String formAction = "/posts/" + id + "/update";
        String refreshAction = "/posts/" + id + "/refresh";

        if (bindingResult.hasErrors()) {
            prepareForm(model, postForm, formAction, refreshAction, "Edit Post");
            return "posts/edit";
        }

        PostsResDto updatedPost;
        try {
            updatedPost = postService.updatePost(id, postForm);
        } catch (DataIntegrityViolationException ex) {
            showSaveConflict(bindingResult);
            prepareForm(model, postForm, formAction, refreshAction, "Edit Post");
            return "posts/edit";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Post updated successfully.");

        return redirectAfterSave(updatedPost);
    }

    //  Delete Post

    @PostMapping("/posts/{id}/delete")
    public String deletePost(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        postService.deletePost(id);

        redirectAttributes.addFlashAttribute("successMessage", "Post deleted successfully.");

        return "redirect:/";
    }

    //  Helpers

    private void prepareForm(Model model, PostsReqDto form,
                             String formAction, String refreshAction, String pageTitle) {

        List<TagResDto> matchingTags = tagService.searchTags(form.getTagSearch());
        Set<Long> matchingTagIds = matchingTags.stream()
                .map(TagResDto::getId)
                .collect(Collectors.toSet());

        model.addAttribute("matchingTags", matchingTags);
        model.addAttribute("matchingTagIds", matchingTagIds);
        model.addAttribute("selectedTags", tagService.getTagsByIds(form.getTagIds()));
        model.addAttribute("authorOptions", postService.getAuthorOptions());
        model.addAttribute("formAction", formAction);
        model.addAttribute("refreshAction", refreshAction);
        model.addAttribute("pageTitle", pageTitle);
    }

    private void showSaveConflict(BindingResult bindingResult) {
        bindingResult.reject("saveConflict",
                "The post could not be saved because of a conflict (for example, the same tag was "
                        + "just created by someone else). Please submit the form again.");
    }

    private String redirectAfterSave(PostsResDto post) {
        if (Boolean.TRUE.equals(post.getIsPublished())) {
            return "redirect:/posts/" + post.getId();
        }
        return "redirect:/drafts";
    }


    private String buildPageUrl(PostFilterDto filter, int start) {

        List<String> params = new ArrayList<>();

        addParam(params, "search", filter.getSearch());
        for (Long authorId : filter.getAuthorId()) {
            addParam(params, "authorId", String.valueOf(authorId));
        }
        for (Long tagId : filter.getTagId()) {
            addParam(params, "tagId", String.valueOf(tagId));
        }
        if (filter.getPublishedFrom() != null) {
            addParam(params, "publishedFrom", filter.getPublishedFrom().toString());
        }
        if (filter.getPublishedTo() != null) {
            addParam(params, "publishedTo", filter.getPublishedTo().toString());
        }
        addParam(params, "tagSearch", filter.getTagSearch());
        addParam(params, "authorSearch", filter.getAuthorSearch());

        if ("asc".equals(filter.getOrder())) {
            addParam(params, "order", "asc");
        }

        addParam(params, "start", String.valueOf(start));
        if (filter.getLimit() != PostService.MAX_LIMIT) {
            addParam(params, "limit", String.valueOf(filter.getLimit()));
        }

        return "/?" + String.join("&", params);
    }

    private void addParam(List<String> params, String name, String value) {
        if (value != null && !value.isBlank()) {
            params.add(name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8));
        }
    }
}