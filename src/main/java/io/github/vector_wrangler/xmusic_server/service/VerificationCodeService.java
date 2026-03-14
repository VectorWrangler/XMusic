package io.github.vector_wrangler.xmusic_server.service;

import io.github.vector_wrangler.xmusic_server.common.exception.TooFrequentRequestException;
import io.github.vector_wrangler.xmusic_server.dto.VerifyCodeDTO;

import java.util.Date;

public interface VerificationCodeService {
    void checkRequestFrequency(String email) throws TooFrequentRequestException;
    void saveVerificationCode(String email, String code, Date expiration);
    void verifyCode(VerifyCodeDTO verifyCodeDTO);
    String generateVerificationCode();
}
