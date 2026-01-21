package com.project.identity_service.Controller;

import com.project.identity_service.DTO.AuthResponse;
import com.project.identity_service.Service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/google")
    public ResponseEntity<?> authenticate(@RequestBody Map<String, String> request) {
        log.info("=== Auth Request Received ===");
        log.info("Request keys: {}", request.keySet());
        log.info("Has 'idToken' key: {}", request.containsKey("idToken"));

        String idToken = request.get("idToken");
        if (idToken == null || idToken.isEmpty()) {
            log.error("No 'idToken' provided in request body!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap("error", "Missing 'idToken' in request body"));
        }

        try {
            AuthResponse authResponse = authService.verifyGoogleTokenAndGenerateJWT(idToken);
            return ResponseEntity.ok(authResponse);
        } catch (Exception e) {
            log.error("Authentication failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }
}