package com.blogapp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PostsResDto {

    private Long id;
    private String title;
    private String excerpt;
    private String content;
    private String author;
    private LocalDateTime publishedAt;
    private Boolean isPublished;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<TagResDto> tags = new ArrayList<>();
    private List<CommentResDto> comments = new ArrayList<>();

    // Used to show buttons only based on the role. true when the logged-in viewer may edit/delete this post (owner or admin)
    private boolean canManage;
}