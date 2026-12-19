package com.blogapp.mapper;

import com.blogapp.dto.CommentReqDto;
import com.blogapp.dto.CommentResDto;
import com.blogapp.entity.Comment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CommentMapper {

    public CommentResDto toCommentResDto(Comment comment) {
        CommentResDto dto = new CommentResDto();
        dto.setId(comment.getId());
        dto.setName(comment.getName());
        dto.setEmail(comment.getEmail());
        dto.setComment(comment.getComment());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        return dto;
    }

    public List<CommentResDto> toCommentResDtoList(List<Comment> comments) {
        return comments.stream()
                .map(this::toCommentResDto)
                .toList();
    }

    public Comment toComment(CommentReqDto dto) {
        Comment comment = new Comment();
        updateCommentFields(comment, dto);
        return comment;
    }

    public void updateCommentFields(Comment comment, CommentReqDto dto) {
        comment.setName(dto.getName().trim());
        comment.setEmail(dto.getEmail().trim());
        comment.setComment(dto.getComment().trim());
    }

    public CommentReqDto toCommentReqDto(Comment comment) {
        CommentReqDto dto = new CommentReqDto();
        dto.setName(comment.getName());
        dto.setEmail(comment.getEmail());
        dto.setComment(comment.getComment());
        return dto;
    }
}