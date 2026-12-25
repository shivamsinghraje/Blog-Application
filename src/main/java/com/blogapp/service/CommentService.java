package com.blogapp.service;

import com.blogapp.dto.CommentReqDto;
import com.blogapp.entity.Comment;
import com.blogapp.entity.Post;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.mapper.CommentMapper;
import com.blogapp.repository.CommentRepository;
import com.blogapp.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final PostService postService;
    private final CommentMapper commentMapper;

    public CommentService(CommentRepository commentRepository,
                          PostRepository postRepository,
                          PostService postService,
                          CommentMapper commentMapper) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.postService = postService;
        this.commentMapper = commentMapper;
    }

    // Anyone may comment
    @Transactional
    public void addComment(Long postId, CommentReqDto commentReqDto) {

        Post post = postRepository.findByIdAndIsPublishedTrue(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with ID: " + postId));

        post.getComments().add(commentMapper.toComment(commentReqDto));
    }

    @Transactional(readOnly = true)
    public CommentReqDto getCommentForEdit(Long commentId) {

        findManageablePostOf(commentId);

        return commentMapper.toCommentReqDto(findCommentOrThrow(commentId));
    }


    @Transactional
    public Long updateComment(Long commentId, CommentReqDto commentReqDto) {

        Post post = findManageablePostOf(commentId);

        commentMapper.updateCommentFields(findCommentOrThrow(commentId), commentReqDto);

        return post.getId();
    }


    @Transactional
    public Long deleteComment(Long commentId) {

        Post post = findManageablePostOf(commentId);

        // orphanRemoval = true
        post.getComments().removeIf(comment -> comment.getId().equals(commentId));

        return post.getId();
    }

    @Transactional(readOnly = true)
    public Long getPostIdByCommentId(Long commentId) {
        return findManageablePostOf(commentId).getId();
    }

    private Post findManageablePostOf(Long commentId) {

        Post post = postRepository.findByCommentId(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with ID: " + commentId));

        postService.checkCanManage(post);

        return post;
    }

    private Comment findCommentOrThrow(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with ID: " + commentId));
    }
}