package com.sbeam.gameserver.config;

import com.sbeam.gameserver.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                //令服务器不存任何 Session 记录
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) -> {
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"message\":\"请重新登录\"}");
                        })
                        .accessDeniedHandler((request, response, exception) -> {
                            response.setStatus(403);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"message\":\"无权执行此操作\"}");
                        }))
                .authorizeHttpRequests(auth -> auth
                        //白名单
                        .requestMatchers(
                                "/api/players/login",
                                "/api/players/register",
                                "/api/players/register/verification-code",
                                "/api/players/verification-code",
                                "/api/players/refresh-token",
                                "/api/players/qrcode-login",
                                "/api/players/qrcode-login/poll",
                                "/error",
                                // --- Swagger/OpenAPI 专属放行路径 ---
                                "/v3/api-docs/**",         // 接口文档的 JSON 数据
                                "/swagger-ui/**",          // Swagger UI 的静态资源 (JS/CSS)
                                "/swagger-ui.html",        // Swagger UI 的入口 HTML
                                "/webjars/**"              // Swagger 依赖的一些网页资源



                        ).permitAll()
                        //除开白名单所有接口必须经过authenticated()验证
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
