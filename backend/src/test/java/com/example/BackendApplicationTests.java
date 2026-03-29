package com.example;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.Utils.JwtUtils;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

@SpringBootTest
class DemoApplicationTests {

    @Resource
    StringRedisTemplate stringRedisTemplate;

    @Test
    void redisTest(){
        stringRedisTemplate.opsForValue().set("hello","world");
        System.out.println(stringRedisTemplate.opsForValue().get("hello"));
    }
}
