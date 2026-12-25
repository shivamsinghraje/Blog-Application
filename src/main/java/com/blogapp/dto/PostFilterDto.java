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

    // example URl format-  ?authorId=1&authorId=2
    private List<Long> authorId = new ArrayList<>();

    // example URl format- ?tagId=1&tagId=2
    private List<Long> tagId = new ArrayList<>();

    private String tagSearch = "";
    private String authorSearch = "";

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate publishedFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate publishedTo;

//    only publishedAt is permitted for sorting
    private String sortField = "publishedAt";

//    default descending order for sorting
    private String order = "desc";

    //
    private Integer start = 1;

    //Page size
    private Integer limit = 10;
}