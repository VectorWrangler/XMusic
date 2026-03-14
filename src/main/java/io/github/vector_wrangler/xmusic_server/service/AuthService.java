package io.github.vector_wrangler.xmusic_server.service;

import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;
import jakarta.validation.constraints.NotBlank;

public interface AuthService {
    void sendVerificationCode(String email, String subject);
    void regWithMail(@NotBlank VerifyCodeDTO codeDTO);
}
