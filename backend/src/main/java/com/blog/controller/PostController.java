package com.blog.controller;

import com.blog.dto.PostCreateDTO;
import com.blog.model.Post;
import com.blog.model.User;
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
@RequestMapping("/api/posts")
public class PostController {
  @Autowired PostRepository postRepository;
  @Autowired UserRepository userRepository;
  @Autowired JwtUtil jwtUtil;

  @GetMapping
  public List<Map<String,Object>> list() {
    return postRepository.findAllByOrderByCreatedAtDesc()
      .stream()
      .map(p -> Map.of(
         "id", p.getId(),
         "title", p.getTitle(),
         "content", p.getContent(),
         "links", p.getLinks(),
         "createdAt", p.getCreatedAt(),
         "creator", Mapper.toUserDTO(p.getCreator())
      )).collect(Collectors.toList());
  }

  @PostMapping
  public Object create(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody PostCreateDTO body){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    String username = jwtUtil.getUsernameFromJwt(token);
    Optional<User> u = userRepository.findByUsername(username);
    if (u.isEmpty()) return Map.of("error","user_not_found");
    Post p = new Post();
    p.setTitle(body.getTitle());
    p.setContent(body.getContent());
    p.setLinks(body.getLinks());
    p.setCreator(u.get());
    postRepository.save(p);
    return Map.of("id", p.getId());
  }

  @DeleteMapping("/{id}")
  public Object delete(@RequestHeader(value="Authorization", required=false) String auth, @PathVariable Long id){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    String username = jwtUtil.getUsernameFromJwt(token);
    Optional<Post> op = postRepository.findById(id);
    if (op.isEmpty()) return Map.of("error","not_found");
    Post p = op.get();
    if (!p.getCreator().getUsername().equals(username)) return Map.of("error","forbidden");
    postRepository.delete(p);
    return Map.of("ok", true);
  }
}
