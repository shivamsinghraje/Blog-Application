package com.blogapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class PostsReqDto {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;

    @NotBlank(message = "Content is required")
    private String content;

    @NotBlank(message = "Author is required")
    @Size(max = 255, message = "Author must be at most 255 characters")
    private String author;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime publishedAt;

    private Boolean isPublished = false;


    private Set<Long> tagIds = new HashSet<>();


    private List<@Size(max = 255, message = "Tag name must be at most 255 characters") String> newTagNames
            = new ArrayList<>();

    // Text typed in the "Add New Tag" box (never saved)
    @Size(max = 255, message = "Tag name must be at most 255 characters")
    private String newTagInput = "";

    // Keyword typed in the tag search box inside the dropdown (never saved)
    private String tagSearch = "";
}