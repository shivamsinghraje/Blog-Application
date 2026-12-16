package com.blogapp.service;

import com.blogapp.dto.PostsReqDto;
import com.blogapp.dto.PostsResDto;
import com.blogapp.entity.Post;
import com.blogapp.mapper.PostMapper;
import com.blogapp.repository.PostRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final PostMapper postMapper;

    public PostService(PostRepository postRepository, PostMapper postMapper) {
        this.postRepository = postRepository;
        this.postMapper= postMapper;
    }


    //Find all posts
    public List<PostsResDto> getAllPosts() {

        List< Post> post1 = postRepository.findAll();

       return postMapper.toPostResDtoList(post1);
    }


    //Find Post By Id
    public Optional<PostsResDto> getById(Long id) {

        Optional<Post> post1 = postRepository.findById(id);
        return postMapper.toPostResDtoOptional(post1);
    }

    //Create Form Attributes
    public PostsReqDto getFormAttributes() {

        return new PostsReqDto();
    }


    //Create Posts
    public PostsResDto savePosts(PostsReqDto postReq){

        Post post = postMapper.toPost(postReq);
        post.setCreated_at(LocalDateTime.now());
        post.setUpdated_at(LocalDateTime.now());
        Post post1= postRepository.save(post);

        return postMapper.toPostResDto(post1);
    }


    //Edit Form Attributes
    public PostsReqDto editFormAttributes(Long id) {
        Optional<Post> post = postRepository.findById(id);

        return postMapper.toPostReqDto(post.get());
    }


    //Update Posts
    public PostsResDto editPosts(Long id, PostsReqDto postsReqDto) {
        //find existing data with id
        Optional<Post> post = postRepository.findById(id);

        if (post.isPresent()) {
            post.get().setTitle(postsReqDto.getTitle());
            post.get().setContent(postsReqDto.getContent());
            post.get().setAuthor(postsReqDto.getAuthor());
            post.get().setExcerpt(postsReqDto.getExcerpt());
            post.get().setIs_published(postsReqDto.getIs_published());
            post.get().setPublished_at(postsReqDto.getPublished_at());

            post.get().setUpdated_at(LocalDateTime.now());

            Post updatedPost = postRepository.save(post.get());

            return postMapper.toPostResDto(updatedPost);
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Post not found with ID: " + id
        );
    }


    //delete a Post BY Id
    public void deletePost ( Long id){
        Optional<Post> post = postRepository.findById(id);

        if (post.isPresent()){
            postRepository.deleteById(id);
        }
    }



}
