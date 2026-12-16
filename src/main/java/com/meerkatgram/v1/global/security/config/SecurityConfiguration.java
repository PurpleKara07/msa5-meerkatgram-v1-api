package com.meerkatgram.v1.global.security.config;

import com.meerkatgram.v1.global.security.filter.JwtAuthenticationFilter;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Configuration          // 스프링부트가 @Bean 메서드를 자동으로 관리하는 의존성 주입 지정하는 클래스레벨
@EnableWebSecurity      // 해당 클래스를 스프링 시큐리티로 등록해서 사용
@EnableMethodSecurity   // 메서드레벨 권한 제어 활성화
public class SecurityConfiguration {
    @Bean   // 메서드에 반환하는 객체를 스프링 부트가 Bean으로 등록해서 자동으로 관리
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity, JwtProvider jwtProvider, JwtProperties jwtProperties, ObjectMapper objectMapper){
        // 1 서버가 올라가면 자동으로 셋팅해줌
        return httpSecurity     // 시큐리티가 세션매니지먼트에 값을 넎어줌 세션 비활성화
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(AbstractHttpConfigurer::disable)     // 화면생성 기능 비활성화
            .formLogin(AbstractHttpConfigurer::disable)     // 폼로그인 기능 비활성화
            .logout(AbstractHttpConfigurer::disable)        // 기본 로그아웃 비활성화
            .csrf(AbstractHttpConfigurer::disable)          // CSRF 토큰인증 비활성화
            .cors(Customizer.withDefaults())                // `corsConfigurationSource()` Bean을 적용시킴
            // 컨트롤러에 도착하기 전에 Access Token 확인 필터를 실행
            .addFilterBefore(new JwtAuthenticationFilter(jwtProvider, jwtProperties, objectMapper),     // 실행할 필터 인스턴스
                UsernamePasswordAuthenticationFilter.class) // 해당 필터에서 생성한 인증 정보 객체의 리터럴
            // 3 이과정을 거친후 지금 모든 리퀘스트 통과상태라 컨트롤러로 넘어감
            .authorizeHttpRequests(request -> request.anyRequest().permitAll())   // 어떤 리퀘스트든 통과 / 컨트롤러에서 제어
            .build();       // httpSecurity객체를 최종적으로 인스턴스 반환
    }

    /**
     * CORS 설정
     * - Cross Origin에서 브라우저와 서버가 통신을 할때, 브라우저에서 발생시키는 에러
     * - 허용할 화면의 주소는 Application.yaml에 cors.allowed-origin에 설정하고 있음
     */
    // 메서드 / 반환형 모두 고정되어 있음
    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties){
        CorsConfiguration configuration = new CorsConfiguration();
        // Corss Origin 요청을 허용할 도메인(Origin) 목록을 설정
        configuration.setAllowedOrigins(corsProperties.allowedOrigins());
        // 허용할 Http Method 목록 설정("OPTIONS"는 Preflight요청을 위해 추가 필수)
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        // 허용할 Http Header 목록 설정
        configuration.setAllowedHeaders(List.of("*"));
        // Credential 정보(Cookie, Authorization 헤더 등) 허용 설정
        configuration.setAllowCredentials(true);

        // URL패턴별로 CORS 설정을 맵핑할 Source 객체 생성
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 어플리케이션의 모든 경로에 대해서 CORS정책을 적용
        source.registerCorsConfiguration("/**",  configuration);

        return source;
    }
}

