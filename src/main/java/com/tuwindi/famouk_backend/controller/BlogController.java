package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.request.BlogRequest;
import com.tuwindi.famouk_backend.dto.response.BlogResponse;
import com.tuwindi.famouk_backend.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/blogs")
public class BlogController {
    private final BlogService blogService;
    private final ObjectMapper objectMapper;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<BlogResponse> creerBlog (
            @RequestPart("blog") String blogRequest,
            @RequestPart(value = "images", required = true) MultipartFile[] images
            )throws IOException {
        BlogRequest blog = objectMapper.readValue(blogRequest, BlogRequest.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(blogService.ajouterUnBlog(blog, images));
    }

    @PutMapping(value = "/{id}",consumes = {"multipart/form-data"})
    public ResponseEntity<BlogResponse> modifierBlog (
            @PathVariable String id,
            @RequestPart("blog") String blogRequest,
            @RequestPart(value = "images", required = true) MultipartFile[] images
            )throws IOException {
        BlogRequest blog = objectMapper.readValue(blogRequest, BlogRequest.class);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(blogService.modifierUnBlog(id, blog, images));
    }

    @GetMapping
    public ResponseEntity<List<BlogResponse>> afficherTousLesBlogs(){
        return ResponseEntity.ok(blogService.getAllBlog());
    }
    @GetMapping("active")
    public ResponseEntity<List<BlogResponse>> afficherTousLesBlogsActive(){
        return ResponseEntity.ok(blogService.getBlogActive());
    }

    @GetMapping("{id}")
    public ResponseEntity<BlogResponse> afficherUnBlog (@PathVariable String id) {
        return ResponseEntity.ok(blogService.getBlogById(id));
    }

    @PostMapping("/active/{id}")
    public ResponseEntity<Void> activeBlog(@PathVariable String id){
        blogService.activate(id);
        return null;
    }

    @PostMapping("/desactive/{id}")
    public ResponseEntity<Void> deactiveBlog(@PathVariable String id){
        blogService.deactivate(id);
        return null;
    }

    @DeleteMapping("{id}")
    public boolean supprimerBlog(@PathVariable String id){
        return blogService.deleteBlog(id);
    }
}
