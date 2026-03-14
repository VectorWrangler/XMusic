package io.github.vector_wrangler.xmusic_server.service.impl;

import io.github.vector_wrangler.xmusic_server.common.AppConstants;
import io.github.vector_wrangler.xmusic_server.common.exception.MailAlreadyExistsException;
import io.github.vector_wrangler.xmusic_server.common.util.NicknameGenerator;
import io.github.vector_wrangler.xmusic_server.common.util.UsernameGenerator;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;
import io.github.vector_wrangler.xmusic_server.entity.User;
import io.github.vector_wrangler.xmusic_server.service.AuthService;
import io.github.vector_wrangler.xmusic_server.service.MailService;
import io.github.vector_wrangler.xmusic_server.service.UserService;
import io.github.vector_wrangler.xmusic_server.service.VerificationCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final MailService mailService;
    private final UserService userService;
    private final UsernameGenerator usernameGenerator;
    private final NicknameGenerator nicknameGenerator;
    private final VerificationCodeService verificationCodeService;

    @Override
    public void sendVerificationCode(String email, String subject) {
        verificationCodeService.checkRequestFrequency(email);
        String code = verificationCodeService.generateVerificationCode();
        Date expiration = new Date(System.currentTimeMillis() + AppConstants.FIVE_MINUTES);
        verificationCodeService.saveVerificationCode(email, code, expiration);
        log.info("邮箱{}的验证码为：{}", email, code);
        // 构造模板变量（验证码）
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("code", code);
        mailService.sendHtmlMail(email, subject, "verification-code", templateVariables);
    }

    @Override
    public void regWithMail(VerifyCodeDTO codeDTO) {
        if (userService.isEmailExists(codeDTO.email())){
            throw new MailAlreadyExistsException();
        }

        verificationCodeService.verifyCode(codeDTO);
        User user = new User();
        user.setUsername(usernameGenerator.generate());
        user.setNickname(nicknameGenerator.generate());
        user.setEmail(codeDTO.email());
        userService.save(user);
    }
}
