package com.example;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.Utils.JwtUtils;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

@SpringBootTest
class DemoApplicationTests {

    @Resource
    JwtUtils jwtUtils;

    @Test
    void contextLoads() {

        // 构造一个测试用户
        UserDetails user = new User(
                "tato",              // username
                "123456",            // password
                List.of(() -> "ROLE_user", () -> "ROLE_admin") // 权限
        );

        // 创建JWT
        String token = jwtUtils.createJwt(user, 17, "tato");
        System.out.println("token = " + token);

        // 解析JWT
        DecodedJWT decodedJWT = jwtUtils.resolveToken(token);

        System.out.println("id = " + decodedJWT.getClaim("id").asInt());
        System.out.println("name = " + decodedJWT.getClaim("name").asString());

        String[] authorities = decodedJWT.getClaim("authorities").asArray(String.class);
        System.out.println("authorities = " + String.join(",", authorities));
    }
}
