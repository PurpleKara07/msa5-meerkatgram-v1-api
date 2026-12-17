package com.meerkatgram.v1.global.cookie.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 'application.yaml'의 cookie 설정값
 * @param secure   https에서만 쿠키를 전송할지 여부
 * @param refreshTokenName 리플레쉬 토큰 쿠키의 이름
 */
@ConfigurationProperties(prefix = "cookie")
public record CookieProperties(
    boolean secure,
    String refreshTokenName
) {
}
