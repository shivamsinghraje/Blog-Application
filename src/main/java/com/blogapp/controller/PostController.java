package com.blogapp.controller;

import com.blogapp.dto.PostsReqDto;
import com.blogapp.dto.PostsResDto;
import com.blogapp.entity.Post;
import com.blogapp.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.ResponseEntity.status;

@Controller
@ResponseBody
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }


    //List Posts
//    @GetMapping
//    public String listPosts(Model model) {
//
//        List<Post> posts = postService.getAllPosts();
//
//        model.addAttribute("posts", posts);
//
//        return "posts/list";
//    }

    @GetMapping
    public ResponseEntity<List<PostsResDto>> listPosts() {
        List<PostsResDto>  postsResDto = postService.getAllPosts();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postsResDto);
    }

//    @GetMapping
//    public ResponseEntity<List<PostsResDto>> listPosts() {
//
//        List<PostsResDto> postsResDto = postService.getAllPosts();
//
//        return ResponseEntity.ok(postsResDto);
//    }



    //View Post (Specific)
    @GetMapping("/{id}")
    public ResponseEntity<Optional<PostsResDto>> viewProject(@PathVariable Long id){
        Optional<PostsResDto> postsResDto = postService.getById(id);
        return ResponseEntity.ok(postsResDto) ;
    }



    //Show creation form
    @GetMapping("/create")
    public String creationForm(Model model){
        PostsReqDto postsReqDto = postService.getFormAttributes();
        model.addAttribute("formAttributes", postsReqDto );
        return "posts/create";
    }


    //save Posts
    @PostMapping
    public ResponseEntity<PostsResDto> savePost(@RequestBody PostsReqDto postReq){

        PostsResDto postsResDto = postService.savePosts(postReq);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postsResDto);
    }


    //Show edit form
    @GetMapping("/{id}/edit")
    public String editForm(Model model, @PathVariable Long id){
        PostsReqDto postsReqDto = postService.editFormAttributes(id);
        model.addAttribute("editFormAttributes", postsReqDto );
        return "posts/edit" ;
    }


    //Update post
    @PutMapping("/{id}")
    public ResponseEntity<PostsResDto> updatePost(@RequestBody PostsReqDto postsReqDto, @PathVariable Long id){
        PostsResDto postsResDto = postService.editPosts(id, postsReqDto);
        return ResponseEntity.ok(postsResDto);
    }

    //Delete post
    @DeleteMapping("{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id){
        postService.deletePost(id);
        return ResponseEntity.noContent().build() ;
    }



}

