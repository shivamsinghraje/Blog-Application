package com.blogapp.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PostFilterDto {

    private String search = "";

    private List<String> author = new ArrayList<>();

    private List<Long> tagId = new ArrayList<>();

    private String tagSearch = "";
    private String authorSearch = "";

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate publishedFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate publishedTo;

    // Sorting
    private String sortField = "publishedAt";
    private String order = "desc";

    private Integer start = 1;
    private Integer limit = 10;
}