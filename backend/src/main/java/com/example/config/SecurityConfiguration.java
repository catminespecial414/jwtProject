package com.example.config;

import com.example.Utils.Const;
import com.example.Utils.JwtUtils;
import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.vo.response.AuthorizeVO;
import com.example.filter.JwtAuthorizeFilter;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import okhttp3.Dispatcher;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.DispatcherTypeRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;

import java.io.IOException;
import java.io.PrintWriter;

@Configuration
public class SecurityConfiguration {
    @Resource
    JwtUtils jwtUtils;
    @Resource
    JwtAuthorizeFilter jwtAuthorizeFilter;

    @Resource
    AccountService accountService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) {
        return httpSecurity
                .authorizeHttpRequests(conf -> {
                    conf
                            .requestMatchers("/api/auth/**", "/error").permitAll()
                            .requestMatchers("/api/admin/**").hasRole(Const.ROLE_ADMIN)
                            .requestMatchers("/image/**").permitAll()
                            .anyRequest().hasAnyRole(Const.ROLE_DEFAULT, Const.ROLE_ADMIN);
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
                .securityMatcher(new DispatcherTypeRequestMatcher(DispatcherType.REQUEST))
                .securityMatcher(new NegatedRequestMatcher(new DispatcherTypeRequestMatcher(DispatcherType.ASYNC)))
                .exceptionHandling(conf -> {
                    conf.authenticationEntryPoint(this::onUnauthorized);
                    conf.accessDeniedHandler(this::onAccessDenied);
                })
                .csrf(AbstractHttpConfigurer::disable)
                //将Session改为无状态
                .sessionManagement(conf -> {
                    conf.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                })
                .addFilterBefore(jwtAuthorizeFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    public void onUnauthorized(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        setCharacterEncoding(request, response);
        response.getWriter().write(RestBean.unauthorized(authException.getMessage()).asJsonString());
    }

    public void onAccessDenied(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        setCharacterEncoding(request, response);
        response.getWriter().write(RestBean.forbidden(accessDeniedException.getMessage()).asJsonString());
    }

    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        PrintWriter writer = response.getWriter();
        setCharacterEncoding(request, response);
        User user = (User) authentication.getPrincipal();
        Account account = accountService.findAccountByUsernameOrEmail(user.getUsername());
        if(account.getBanned()){
            writer.write(RestBean.forbidden("Banned! 用户被封禁,请联系管理员").asJsonString());
            return;
        }
        String token = null;
        AuthorizeVO vo = null;
        token = jwtUtils.createJwt(user, account.getId(), account.getUsername());
        if (token == null) {
            writer.write(RestBean.forbidden("服务器拒绝,请稍后重试!").asJsonString());
        } else {
            vo = AuthorizeVO.builder()
                    .role(account.getRole())
                    .token(token)
                    .username(account.getUsername())
                    .expire(jwtUtils.getExpiredDate())
                    .build();
            response.getWriter().write(RestBean.success(vo).asJsonString());
        }
    }

    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        setCharacterEncoding(request, response);
        response.getWriter().write(RestBean.failure(401, exception.getMessage()).asJsonString());
    }

    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, @Nullable Authentication authentication) throws IOException, ServletException {
        setCharacterEncoding(request, response);
        PrintWriter writer = response.getWriter();
        String authorization = request.getHeader("Authorization");
        if (jwtUtils.invalidateJwt(authorization)) {
            RestBean<String> restBean = RestBean.success();
            writer.write(restBean.asJsonString());
        } else {
            writer.write(RestBean.failure(400, "退出登录失败").asJsonString());
        }
    }

    private void setCharacterEncoding(HttpServletRequest request, HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}
