package com.project.identity_service.ServiceImpl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.project.identity_service.DTO.AuthResponse;
import com.project.identity_service.DTO.UserDto;
import com.project.identity_service.Entity.User;
import com.project.identity_service.Repository.UserRepository;
import com.project.identity_service.Service.AuthService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Collections;
import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

  private final UserRepository userRepository;

  @Value("${spring.security.oauth2.client.registration.google.client-id}")
  private String googleClientId;

  @Value("${application.security.jwt.secret-key}")
  private String jwtSecret;

  @Override
  public AuthResponse verifyGoogleTokenAndGenerateJWT(String idTokenString) throws Exception {
    log.info("=== Google Token Verification ===");
    log.info("Token received (first 50 chars): {}",
        idTokenString != null && idTokenString.length() > 50
            ? idTokenString.substring(0, 50) + "..."
            : idTokenString);
    log.info("Token length: {}", idTokenString != null ? idTokenString.length() : "null");
    log.info("Token starts with 'eyJ': {}", idTokenString != null && idTokenString.startsWith("eyJ"));
    log.info("Using Google Client ID: {}", googleClientId);

    // Validate token format
    if (idTokenString == null || idTokenString.isEmpty()) {
      log.error("Token is null or empty!");
      throw new RuntimeException("Token is null or empty");
    }

    if (!idTokenString.startsWith("eyJ")) {
      log.error("Invalid token format! Token should start with 'eyJ' but starts with: {}",
          idTokenString.substring(0, Math.min(10, idTokenString.length())));
      throw new RuntimeException("Invalid token format - not a valid JWT");
    }

    try {
      GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
          new NetHttpTransport(), new GsonFactory())
          .setAudience(Collections.singletonList(googleClientId))
          .build();

      GoogleIdToken idToken = verifier.verify(idTokenString);

      if (idToken != null) {
        GoogleIdToken.Payload payload = idToken.getPayload();
        String email = payload.getEmail();
        log.info("Token verified successfully for email: {}", email);

        // 1. Sync user with local DB
        User user = userRepository.findByEmail(email)
            .orElseGet(() -> userRepository.save(User.builder()
                .email(email)
                .name((String) payload.get("name"))
                .pictureUrl((String) payload.get("picture"))
                .role("ROLE_USER")
                .build()));

        // 2. Generate Internal JWT (Matches Gateway Secret)
        String token = generateInternalToken(user);

        // 3. Build UserDto for response
        UserDto userDto = UserDto.builder()
            .id(user.getId())
            .email(user.getEmail())
            .name(user.getName())
            .pictureUrl(user.getPictureUrl())
            .role(user.getRole())
            .build();

        // 4. Return AuthResponse with token and user
        return AuthResponse.builder()
            .token(token)
            .user(userDto)
            .build();
      } else {
        log.error("Token verification returned null! Possible reasons:");
        log.error("1. Client ID mismatch (backend: {})", googleClientId);
        log.error("2. Token expired");
        log.error("3. Token was not issued by Google");
        throw new RuntimeException("Invalid Google Token - verification failed");
      }
    } catch (Exception e) {
      log.error("Token verification exception: {}", e.getMessage(), e);
      throw e;
    }
  }

  private String generateInternalToken(User user) {
    byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
    Key key = Keys.hmacShaKeyFor(keyBytes);

    return Jwts.builder()
        .setSubject(user.getEmail())
        .claim("role", user.getRole())
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 24 hours
        .signWith(key)
        .compact();
  }
}
