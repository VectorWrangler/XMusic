package io.github.vector_wrangler.xmusic_server.service;

import io.github.vector_wrangler.xmusic_server.dto.LoginReqDTO;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;
import io.github.vector_wrangler.xmusic_server.vo.LoginVO;
import jakarta.validation.constraints.NotBlank;

public interface AuthService {
    void regWithMail(@NotBlank VerifyCodeDTO codeDTO);
    LoginVO login(LoginReqDTO loginDTO);
}
