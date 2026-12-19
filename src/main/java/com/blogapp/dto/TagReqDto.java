package com.blogapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TagReqDto {

    @NotBlank(message = "Tag name is required")
    @Size(max = 255, message = "Tag name must be at most 255 characters")
    private String name;
}