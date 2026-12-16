    package com.blogapp.mapper;

    import com.blogapp.dto.PostsReqDto;
    import com.blogapp.dto.PostsResDto;
    import com.blogapp.entity.Post;
    import org.springframework.stereotype.Component;

    import java.util.List;
    import java.util.Optional;

    @Component
    public class PostMapper {

        // Entity -> Response DTO (single post)
        public PostsResDto toPostResDto(Post post) {

            PostsResDto dto = new PostsResDto();

            dto.setId(post.getId());
            dto.setAuthor(post.getAuthor());
            dto.setContent(post.getContent());
            dto.setExcerpt(post.getExcerpt());
            dto.setTitle(post.getTitle());
            dto.setUpdated_at(post.getUpdated_at());
            dto.setCreated_at(post.getCreated_at());
            dto.setIs_published(post.getIs_published());
            dto.setPublished_at(post.getPublished_at());

            return dto;
        }



        // Entity List -> DTO List
        public List<PostsResDto> toPostResDtoList(List<Post> posts) {

            return posts.stream()
                    .map(this::toPostResDto)
                    .toList();
        }


        // Entity List -> DTO Optinal
        public Optional<PostsResDto> toPostResDtoOptional(Optional<Post> posts){
            return posts.map(this::toPostResDto);
        }



        // Request DTO -> Entity
        public Post toPost(PostsReqDto postsReqDto){

            Post post = new Post();

            post.setAuthor(postsReqDto.getAuthor());
            post.setContent(postsReqDto.getContent());
//            post.setId(postsReqDto.getId());
            post.setTitle(postsReqDto.getTitle());
//            post.setCreated_at(postsReqDto.getCreated_at());
            post.setExcerpt(postsReqDto.getExcerpt());
            post.setIs_published(postsReqDto.getIs_published());
//            post.setUpdated_at(postsReqDto.getUpdated_at());
            post.setPublished_at(postsReqDto.getPublished_at());

            return post;
        }


        // Entity -> Request DTO
        public PostsReqDto toPostReqDto(Post post) {

            PostsReqDto dto = new PostsReqDto();

            dto.setTitle(post.getTitle());
            dto.setExcerpt(post.getExcerpt());
            dto.setContent(post.getContent());
            dto.setAuthor(post.getAuthor());
            dto.setPublished_at(post.getPublished_at());
            dto.setIs_published(post.getIs_published());

            return dto;
        }

    }
