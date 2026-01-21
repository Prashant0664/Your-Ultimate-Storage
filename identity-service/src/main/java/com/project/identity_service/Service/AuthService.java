package com.project.identity_service.Service;

import com.project.identity_service.DTO.AuthResponse;

public interface AuthService {
  AuthResponse verifyGoogleTokenAndGenerateJWT(String idTokenString) throws Exception;
}
