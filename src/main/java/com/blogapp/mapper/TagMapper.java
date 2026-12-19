package com.blogapp.mapper;

import com.blogapp.dto.TagResDto;
import com.blogapp.entity.Tag;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Component
public class TagMapper {

    public TagResDto toTagResDto(Tag tag) {
        TagResDto dto = new TagResDto();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        return dto;
    }

    // Tags are sorted alphabetically
    public List<TagResDto> toTagResDtoList(Collection<Tag> tags) {
        return tags.stream()
                .sorted(Comparator.comparing(Tag::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toTagResDto)
                .toList();
    }
}