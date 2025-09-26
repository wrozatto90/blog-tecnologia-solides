package com.blog.controller;

import com.blog.dto.AlbumCreateDTO;
import com.blog.model.Album;
import com.blog.model.Photo;
import com.blog.model.User;
import com.blog.repository.AlbumRepository;
import com.blog.repository.PhotoRepository;
import com.blog.repository.UserRepository;
import com.blog.security.JwtUtil;
import com.blog.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/albums")
public class AlbumController {
  @Autowired AlbumRepository albumRepository;
  @Autowired PhotoRepository photoRepository;
  @Autowired UserRepository userRepository;
  @Autowired JwtUtil jwtUtil;
  @Autowired FileStorageService fileStorageService;

  @GetMapping
  public List<Map<String,Object>> list(){ 
    return albumRepository.findAll().stream().map(a -> Map.of(
      "id", a.getId(),
      "title", a.getTitle(),
      "owner", (a.getOwner()!=null? Map.of("id", a.getOwner().getId(), "username", a.getOwner().getUsername()): null)
    )).collect(Collectors.toList());
  }

  @PostMapping
  public Object create(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody AlbumCreateDTO body){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    String username = jwtUtil.getUsernameFromJwt(token);
    Optional<User> u = userRepository.findByUsername(username);
    if (u.isEmpty()) return Map.of("error","not_found");
    Album a = new Album();
    a.setTitle(body.getTitle());
    a.setOwner(u.get());
    albumRepository.save(a);
    return Map.of("id", a.getId());
  }

  @PostMapping("/{albumId}/photos")
  public Object addPhoto(@RequestHeader(value="Authorization", required=false) String auth, @PathVariable Long albumId, @RequestBody Map<String,String> body){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    Optional<Album> oa = albumRepository.findById(albumId);
    if (oa.isEmpty()) return Map.of("error","album_not_found");
    String username = jwtUtil.getUsernameFromJwt(token);
    if (!oa.get().getOwner().getUsername().equals(username)) return Map.of("error","forbidden");
    Photo p = new Photo();
    p.setUrl(body.get("url"));
    p.setAlbum(oa.get());
    photoRepository.save(p);
    return Map.of("id", p.getId());
  }

  // Upload photo file (multipart) - stores file locally and creates Photo record with URL
  @PostMapping(path="/{albumId}/photos/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Object uploadPhoto(@RequestHeader(value="Authorization", required=false) String auth, @PathVariable Long albumId, @RequestPart("file") MultipartFile file){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    Optional<Album> oa = albumRepository.findById(albumId);
    if (oa.isEmpty()) return Map.of("error","album_not_found");
    String username = jwtUtil.getUsernameFromJwt(token);
    if (!oa.get().getOwner().getUsername().equals(username)) return Map.of("error","forbidden");
    String filename = fileStorageService.storeFile(file);
    Photo p = new Photo();
    p.setUrl("/api/albums/photos/file/" + filename);
    p.setAlbum(oa.get());
    photoRepository.save(p);
    return Map.of("id", p.getId(), "url", p.getUrl());
  }

  // Serve uploaded file
  @GetMapping("/photos/file/{filename:.+}")
  public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
    try {
      Path p = fileStorageService.load(filename);
      Resource resource = new UrlResource(p.toUri());
      if (!resource.exists()) return ResponseEntity.notFound().build();
      return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
        .body(resource);
    } catch (MalformedURLException e) {
      return ResponseEntity.notFound().build();
    }
  }

  @DeleteMapping("/{id}")
  public Object deleteAlbum(@RequestHeader(value="Authorization", required=false) String auth, @PathVariable Long id){
    if (auth == null || !auth.startsWith("Bearer ")) return Map.of("error","unauthorized");
    String token = auth.replace("Bearer ","");
    if (!jwtUtil.validateJwtToken(token)) return Map.of("error","unauthorized");
    Optional<Album> oa = albumRepository.findById(id);
    if (oa.isEmpty()) return Map.of("error","not_found");
    String username = jwtUtil.getUsernameFromJwt(token);
    if (!oa.get().getOwner().getUsername().equals(username)) return Map.of("error","forbidden");
    albumRepository.delete(oa.get());
    return Map.of("ok", true);
  }
}
