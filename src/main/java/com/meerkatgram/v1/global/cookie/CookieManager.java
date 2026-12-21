package com.meerkatgram.v1.global.cookie;

import com.meerkatgram.v1.global.cookie.config.CookieProperties;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CookieManager {
    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;

    /**
     * 리프레쉬 토큰 쿠키에 저장
     * @param refreshToken  저장할 리프레쉬 토큰
     */
    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken){
        this.addCookie(response, cookieProperties.refreshTokenName(), refreshToken,
            jwtProperties.refreshTokenExpiry() / 1000,  "/api/auth/reissue-token");
    }

    /**
     * Request Header에서 리프레시 토큰 쿠키의 값을 추철
     * @param request
     * @return 쿠키값(없으면 Optinal.empty)
     */
    public Optional<String> getRefreshToken(HttpServletRequest request){
        // 쿠키 존재 여부 체크
        if(request.getCookies() == null){
            return Optional.empty();
        }

        // 리플레시 토큰 추출
        return Arrays.stream(request.getCookies())
            // Cookie[] 스트팀에서 쿠키명이 리프래쉬 토큰 쿠키명과 일치한 쿠키 객체를 찾기
            .filter(cookie -> cookie.getName().equals(cookieProperties.refreshTokenName()))
            .findFirst().map(Cookie::getValue);     // 쿠키 값만 추출
    }

    /**
     * 리프래쉬 토큰 쿠키 제거(쿠키 생성할때 같은 쿠키명과 경로를 사용해야 제거가 가능)
     * 기존의 쿠키를 새로운 쿠키정보로 덮어쓰기(유효시간 0초)
     * @param response
     */
    public void removeRefreshToken(HttpServletResponse response){
        this.addCookie(response, cookieProperties.refreshTokenName(), null, 0, "/api/auth/reissue-token");
    }

    /**
     * 쿠키를 설정하고 response에 추가
     * @param response
     * @param name      쿠키명
     * @param value     쿠키값
     * @param maxAge    쿠키 유효시간
     * @param path      쿠키 전송하기 위한 path
     */
    private void addCookie(HttpServletResponse response, String name, String value, int maxAge, String path){
        Cookie cookie = new Cookie(name,value);     // 해당 이름과 값으로 쿠키 인스턴스 생성
        cookie.setPath(path);                       // 쿠키를 설정한 path에서만 보내도록 하는 설정
        cookie.setSecure(cookieProperties.secure());    // 시큐어 설정
        cookie.setHttpOnly(true);                   // http only(설정) : 자바스크립트에서 조작이 안됨
        cookie.setMaxAge(maxAge);                   // 쿠키 유효시간 설정(단위 : 초)
        response.addCookie(cookie);
    }
}
