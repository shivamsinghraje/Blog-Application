package com.blogapp.mapper;

import com.blogapp.dto.PostsReqDto;
import com.blogapp.dto.PostsResDto;
import com.blogapp.entity.Post;
import com.blogapp.entity.Tag;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PostMapper {

    private final TagMapper tagMapper;
    private final CommentMapper commentMapper;

    public PostMapper(TagMapper tagMapper, CommentMapper commentMapper) {
        this.tagMapper = tagMapper;
        this.commentMapper = commentMapper;
    }

    public PostsResDto toPostResDto(Post post) {

        PostsResDto dto = new PostsResDto();

        dto.setId(post.getId());
        dto.setAuthor(post.getAuthor());
        dto.setContent(post.getContent());
        dto.setExcerpt(post.getExcerpt());
        dto.setTitle(post.getTitle());
        dto.setUpdatedAt(post.getUpdatedAt());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setIsPublished(post.getIsPublished());
        dto.setPublishedAt(post.getPublishedAt());
        dto.setTags(tagMapper.toTagResDtoList(post.getTags()));

        return dto;
    }

    public PostsResDto toPostResDtoWithComments(Post post) {

        PostsResDto dto = toPostResDto(post);
        dto.setComments(commentMapper.toCommentResDtoList(post.getComments()));

        return dto;
    }

    public List<PostsResDto> toPostResDtoList(List<Post> posts) {

        return posts.stream()
                .map(this::toPostResDto)
                .toList();
    }

    public Post toPost(PostsReqDto postsReqDto) {

        Post post = new Post();
        updatePostFields(post, postsReqDto);

        return post;
    }

    public void updatePostFields(Post post, PostsReqDto dto) {

        post.setTitle(dto.getTitle().trim());
        post.setContent(dto.getContent());
        post.setAuthor(dto.getAuthor().trim());
        post.setIsPublished(Boolean.TRUE.equals(dto.getIsPublished()));
        post.setPublishedAt(dto.getPublishedAt());
    }

    public PostsReqDto toPostReqDto(Post post) {

        PostsReqDto dto = new PostsReqDto();

        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setAuthor(post.getAuthor());
        dto.setPublishedAt(post.getPublishedAt());
        dto.setIsPublished(post.getIsPublished());

        Set<Long> tagIds = new HashSet<>();
        for (Tag tag : post.getTags()) {
            tagIds.add(tag.getId());
        }
        dto.setTagIds(tagIds);

        return dto;
    }
}