package com.blog.controller;

import com.blog.model.User;
import com.blog.repository.UserRepository;
import com.blog.security.JwtUtil;
import com.blog.util.Mapper;
import com.blog.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private JwtUtil jwtUtil;

  private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  @PostMapping("/register")
  public Object register(@Valid @RequestBody Map<String, String> body) {
    String username = body.get("username");
    String email = body.get("email");
    String password = body.get("password");
    if (userRepository.findByUsername(username).isPresent()) {
      return Map.of("error", "username_exists");
    }
    User u = new User(username, email, encoder.encode(password));
    userRepository.save(u);
    String token = jwtUtil.generateToken(username);
    UserDTO dto = Mapper.toUserDTO(u);
    return Map.of("token", token, "user", dto);
  }

  @PostMapping("/login")
  public Object login(@RequestBody Map<String, String> body) {
    String username = body.get("username");
    String password = body.get("password");
    Optional<User> ou = userRepository.findByUsername(username);
    if (ou.isEmpty()) return Map.of("error", "invalid_credentials");
    User u = ou.get();
    if (!encoder.matches(password, u.getPassword())) return Map.of("error", "invalid_credentials");
    return Map.of("token", jwtUtil.generateToken(username), "user", Mapper.toUserDTO(u));
  }
}
