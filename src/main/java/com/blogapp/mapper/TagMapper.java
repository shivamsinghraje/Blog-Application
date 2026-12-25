package com.blogapp.mapper;

import com.blogapp.dto.TagResDto;
import com.blogapp.entity.Tag;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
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
        List<Tag> sortedTags = new ArrayList<>(tags);

        sortedTags.sort((Tag tag1, Tag tag2) ->
                String.CASE_INSENSITIVE_ORDER.compare(
                        tag1.getName(),
                        tag2.getName()
                )
        );

        List<TagResDto> result = new ArrayList<>();

        for (Tag tag : sortedTags) {
            result.add(toTagResDto(tag));
        }

        return result;
    }


}