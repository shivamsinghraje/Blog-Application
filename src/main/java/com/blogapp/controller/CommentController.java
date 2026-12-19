package com.blogapp.controller;

import com.blogapp.dto.CommentReqDto;
import com.blogapp.service.CommentService;
import com.blogapp.service.PostService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CommentController {

    private final CommentService commentService;
    private final PostService postService;

    public CommentController(CommentService commentService, PostService postService) {
        this.commentService = commentService;
        this.postService = postService;
    }

    @PostMapping("/posts/{postId}/comments")
    public String addComment(@PathVariable Long postId,
                             @Valid @ModelAttribute("commentForm") CommentReqDto commentForm,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("post", postService.getPublishedPostById(postId));
            return "posts/details";
        }

        commentService.addComment(postId, commentForm);

        redirectAttributes.addFlashAttribute("successMessage", "Comment added successfully.");

        return "redirect:/posts/" + postId;
    }

    @GetMapping("/comments/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {

        model.addAttribute("commentForm", commentService.getCommentForEdit(id));
        model.addAttribute("commentId", id);
        model.addAttribute("postId", commentService.getPostIdByCommentId(id));

        return "comments/edit";
    }

    @PostMapping("/comments/{id}/update")
    public String updateComment(@PathVariable Long id,
                                @Valid @ModelAttribute("commentForm") CommentReqDto commentForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("commentId", id);
            model.addAttribute("postId", commentService.getPostIdByCommentId(id));
            return "comments/edit";
        }

        Long postId = commentService.updateComment(id, commentForm);

        redirectAttributes.addFlashAttribute("successMessage", "Comment updated successfully.");

        return "redirect:/posts/" + postId;
    }

    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        Long postId = commentService.deleteComment(id);

        redirectAttributes.addFlashAttribute("successMessage", "Comment deleted successfully.");

        return "redirect:/posts/" + postId;
    }
}