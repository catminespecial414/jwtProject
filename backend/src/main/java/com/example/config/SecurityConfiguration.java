package com.example.config;

import com.example.Utils.JwtUtils;
import com.example.entity.RestBean;
import com.example.entity.vo.response.AuthorizeVO;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

@Configuration
public class SecurityConfiguration {
    @Resource
    JwtUtils jwtUtils;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) {
        return httpSecurity
                .authorizeHttpRequests(conf -> {
                    conf
                            .requestMatchers("/api/auth/**").permitAll()
                            .anyRequest().authenticated();
                })
                .formLogin(conf -> {
                    conf
                            .loginProcessingUrl("/api/auth/login")
                            .successHandler(this::onAuthenticationSuccess)
                            .failureHandler(this::onAuthenticationFailure)
                            .permitAll()
                            .usernameParameter("username")
                            .passwordParameter("password");
                })
                .logout(conf -> {
                    conf.logoutUrl("/api/auth/logout")
                            .logoutSuccessHandler(this::onLogoutSuccess);
                })
                .csrf(AbstractHttpConfigurer::disable)
                //将Session改为无状态
                .sessionManagement(conf -> {
                    conf.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                })
                .build();
    }

    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        setCharacterEncoding(request, response);
        User user = (User) authentication.getPrincipal();
        String token = null;
        AuthorizeVO vo = null;
        if (user != null) {
            token = jwtUtils.createJwt(user, 17, "tato");
            vo = AuthorizeVO.builder()
                    .role("MiMi")
                    .token(token)
                    .username(user.getUsername())
                    .nickname("tato")
                    .expire(jwtUtils.getExpiredDate())
                    .build();
        }
        response.getWriter().write(RestBean.success(vo).asJsonString());
    }

    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        setCharacterEncoding(request, response);
        response.getWriter().write(RestBean.failure(401, exception.getMessage()).asJsonString());
    }

    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, @Nullable Authentication authentication) throws IOException, ServletException {

    }

    private void setCharacterEncoding(HttpServletRequest request, HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}
