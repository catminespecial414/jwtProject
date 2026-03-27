package com.example.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.Utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class JwtAuthorizeFilter extends OncePerRequestFilter {
    @Resource
    JwtUtils jwtUtils;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        DecodedJWT decodedJWT = jwtUtils.resolveToken(authorization);
        //解析token来获取用户信息
        if(decodedJWT != null){
            UserDetails userDetails = jwtUtils.toUserDetails(decodedJWT);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//            logger.info("验证信息" + authorization);
            SecurityContextHolder.getContext().setAuthentication(authentication);
//            logger.info("添加了吗? " + SecurityContextHolder.getContext().getAuthentication());
            request.setAttribute("id", jwtUtils.toId(decodedJWT));
        }
        //继续过滤
        filterChain.doFilter(request, response);

    }
}
