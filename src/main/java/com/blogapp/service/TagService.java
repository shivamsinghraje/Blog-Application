package com.blogapp.service;

import com.blogapp.dto.PostsReqDto;
import com.blogapp.dto.TagResDto;
import com.blogapp.entity.Tag;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.mapper.TagMapper;
import com.blogapp.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final TagMapper tagMapper;

    public TagService(TagRepository tagRepository, TagMapper tagMapper) {
        this.tagRepository = tagRepository;
        this.tagMapper = tagMapper;
    }


    @Transactional(readOnly = true)
    public List<TagResDto> getAllTags() {
        return searchTags("");
    }

    // Tags whose name contains the keyword (case-insensitive), A-Z. Empty keyword = all tags.
    @Transactional(readOnly = true)
    public List<TagResDto> searchTags(String keyword) {

        String cleanKeyword = (keyword == null) ? "" : keyword.trim().toLowerCase();

        return tagRepository.searchByName("%" + cleanKeyword + "%")
                .stream()
                .map(tagMapper::toTagResDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TagResDto> getTagsByIds(Collection<Long> tagIds) {

        if (tagIds == null || tagIds.isEmpty()) {
            return List.of();
        }

        return tagMapper.toTagResDtoList(tagRepository.findAllById(tagIds));
    }


    @Transactional(readOnly = true)
    public void applyTagActions(PostsReqDto form, Long removeTagId, String removeNewTag) {

        if (removeTagId != null) {
            form.getTagIds().remove(removeTagId);
        }

        if (removeNewTag != null) {
            String nameToRemove = removeNewTag.trim();
            form.getNewTagNames().removeIf(name -> name.trim().equalsIgnoreCase(nameToRemove));
        }

        addTypedTag(form);
    }


    private void addTypedTag(PostsReqDto form) {

        String name = (form.getNewTagInput() == null) ? "" : form.getNewTagInput().trim();
        form.setNewTagInput("");

        if (name.isEmpty()) {
            return;
        }

        Optional<Tag> existingTag = tagRepository.findFirstByNameIgnoreCaseOrderByIdAsc(name);

        if (existingTag.isPresent()) {
            form.getTagIds().add(existingTag.get().getId());
            return;
        }

        boolean alreadyQueued = form.getNewTagNames().stream()
                .anyMatch(queuedName -> queuedName.trim().equalsIgnoreCase(name));

        if (!alreadyQueued) {
            form.getNewTagNames().add(name);
        }
    }


    @Transactional
    public Set<Tag> resolveTags(Set<Long> tagIds, List<String> newTagNames) {

        Map<Long, Tag> tagsById = new LinkedHashMap<>();

        if (tagIds != null && !tagIds.isEmpty()) {
            List<Tag> existingTags = tagRepository.findAllById(tagIds);

            if (existingTags.size() != tagIds.size()) {
                throw new ResourceNotFoundException("One or more selected tags do not exist");
            }
            for (Tag tag : existingTags) {
                tagsById.put(tag.getId(), tag);
            }
        }

        if (newTagNames != null) {
            for (String rawName : newTagNames) {
                Tag tag = findOrCreateTag(rawName);
                if (tag != null) {
                    tagsById.put(tag.getId(), tag);
                }
            }
        }

        return new HashSet<>(tagsById.values());
    }


    @Transactional
    public Tag findOrCreateTag(String rawName) {

        if (rawName == null || rawName.isBlank()) {
            return null;
        }

        String name = rawName.trim();

        return tagRepository.findFirstByNameIgnoreCaseOrderByIdAsc(name)
                .orElseGet(() -> createTag(name));
    }

    private Tag createTag(String name) {
        Tag tag = new Tag();
        tag.setName(name);
        return tagRepository.save(tag);
    }
}