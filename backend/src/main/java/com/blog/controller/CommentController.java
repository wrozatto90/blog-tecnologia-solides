package com.blog.controller;

import com.blog.dto.CommentCreateDTO;
import com.blog.model.Comment;
import com.blog.model.Post;
import com.blog.model.User;
import com.blog.repository.CommentRepository;
import com.blog.repository.PostRepository;
import com.blog.repository.UserRepository;
import com.blog.security.JwtUtil;
import com.blog.util.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
  @Autowired CommentRepository commentRepository;
  @Autowired PostRepository postRepository;
  @Autowired UserRepository userRepository;
  @Autowired JwtUtil jwtUtil;

  @GetMapping("/post/{postId}")
  public List<Map<String,Object>> listByPost(@PathVariable Long postId){
    return commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
      .stream().map(c -> Map.of(
        "id", c.getId(),
        "text", c.getText(),
        "createdAt", c.getCreatedAt(),
        "creator", Mapper.toUserDTO(c.getCreator())
      )).collect(Collectors.toList());
  }

  @PostMapping("/post/{postId}")
  public Object add(@RequestHeader(value="Authorization", required=false) String auth, @PathVariable Long postId, @Valid @RequestBody CommentCreateDTO body){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    String username = jwtUtil.getUsernameFromJwt(token);
    Optional<User> u = userRepository.findByUsername(username);
    Optional<Post> p = postRepository.findById(postId);
    if (u.isEmpty() || p.isEmpty()) return Map.of("error","not_found");
    Comment c = new Comment();
    c.setText(body.getText());
    c.setCreator(u.get());
    c.setPost(p.get());
    commentRepository.save(c);
    return Map.of("id", c.getId());
  }

  @DeleteMapping("/{id}")
  public Object delete(@RequestHeader(value="Authorization", required=false) String auth, @PathVariable Long id){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    String username = jwtUtil.getUsernameFromJwt(token);
    Optional<Comment> oc = commentRepository.findById(id);
    if (oc.isEmpty()) return Map.of("error","not_found");
    Comment c = oc.get();
    if (!c.getCreator().getUsername().equals(username)) return Map.of("error","forbidden");
    commentRepository.delete(c);
    return Map.of("ok", true);
  }
}
