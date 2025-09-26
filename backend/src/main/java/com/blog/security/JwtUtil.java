package com.blog.security;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import java.util.Date;

@Component
public class JwtUtil {

  @Value("${jwt.expirationMs:86400000}")
  private int jwtExpirationMs;

  private String jwtSecret;

  @Value("${jwt.secret:}")
  private String jwtSecretFromProperty;

  @PostConstruct
  public void init() {
    String env = System.getenv("JWT_SECRET");
    if (env != null && !env.isBlank()) {
      jwtSecret = env;
    } else if (jwtSecretFromProperty != null && !jwtSecretFromProperty.isBlank()) {
      jwtSecret = jwtSecretFromProperty;
    } else {
      jwtSecret = "ReplaceThisSecretForDevOnly";
    }
  }

  public String generateToken(String username) {
    return Jwts.builder()
        .setSubject(username)
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
        .signWith(SignatureAlgorithm.HS512, jwtSecret)
        .compact();
  }

  public String getUsernameFromJwt(String token) {
    return Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token).getBody().getSubject();
  }

  public boolean validateJwtToken(String authToken) {
    try {
      Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(authToken);
      return true;
    } catch (JwtException e) {
      return false;
    }
  }
}
