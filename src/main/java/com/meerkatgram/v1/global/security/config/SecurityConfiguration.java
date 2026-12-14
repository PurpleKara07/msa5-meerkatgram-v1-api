package com.meerkatgram.v1.global.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration          // 스프링부트가 @Bean 메서드를 자동으로 관리하는 의존성 주입 지정하는 클래스레벨
@EnableWebSecurity      // 해당 클래스를 스프링 시큐리티로 등록해서 사용
@EnableMethodSecurity   // 메서드레벨 권한 제어 활성화
public class SecurityConfiguration {
    @Bean   // 메서드에 반환하는 객체를 스프링 부트가 Bean으로 등록해서 자동으로 관리
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity){
        return httpSecurity     // 시큐리티가 세션매니지먼트에 값을 넎어줌 세션 비활성화
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(AbstractHttpConfigurer::disable)     // 화면생성 기능 비활성화
            .formLogin(AbstractHttpConfigurer::disable)     // 폼로그인 기능 비활성화
            .logout(AbstractHttpConfigurer::disable)        // 기본 로그아웃 비활성화
            .csrf(AbstractHttpConfigurer::disable)          // CSRF 토큰인증 비활성화
            .authorizeHttpRequests(request -> request.anyRequest().permitAll())   // 어떤 리퀘스트든 통과 / 컨트롤러에서 제어
            .build();       // httpSecurity객체를 최종적으로 인스턴스 반환
    }
}

