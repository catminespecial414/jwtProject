package com.example.Utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class JwtUtils {
//    !!! 不能是static !!!
    @Value("${spring.security.jwt.key}")
    private String Key;
    @Value("${spring.security.jwt.expire}")
    private int expire;

    @Resource
    StringRedisTemplate stringRedisTemplate;

    public boolean invalidateJwt(String headerToken) {
        String token = convertToken(headerToken);
        if(token==null) {
            log.info("token is null");
            return false;
        }
        Algorithm algorithm = Algorithm.HMAC256(getKey());
        JWTVerifier verification = JWT.require(algorithm).build();
        try{
            DecodedJWT jwt = verification.verify(token);
            return deleteToken(jwt.getId(), jwt.getExpiresAt());
        }catch (JWTVerificationException e){
            return false;
        }
    }
    private boolean deleteToken(String UUID, Date time) {
        if(isInvalidateToken(UUID))return false;
        Date date = new Date();
        long expire = Math.max(time.getTime() - date.getTime(), 0);
        //将该token加入黑名单
        stringRedisTemplate.opsForValue().set(Const.JWT_BLACK_LIST + UUID, "", expire, TimeUnit.MILLISECONDS);
        return true;
    }

    public boolean isInvalidateToken(String jId) {
        return stringRedisTemplate.hasKey(Const.JWT_BLACK_LIST + jId);
    }

    public DecodedJWT resolveToken(String headerToken) {
        String token = convertToken(headerToken);
        if(token==null) return null;
        Algorithm algorithm = Algorithm.HMAC256(getKey());
        JWTVerifier verification = JWT.require(algorithm).build();
        try {
            DecodedJWT verify = verification.verify(token);
            if(isInvalidateToken(verify.getId()))return null;
            Date expiresAt = verify.getExpiresAt();
            if (expiresAt != null && new Date().after(expiresAt)) {
                return null;
            }
            return verify;
        } catch (JWTVerificationException e) {
            return null;
        }
    }

    //验证token是否合法
    private String convertToken(String token) {
        if (token == null || token.isEmpty()) return null;
        if (token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return token; // 直接返回
    }
    public String createJwt(UserDetails userDetails, int id, String name) {
        Algorithm algorithm = Algorithm.HMAC256(getKey());
        return JWT.create()
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("name", name)
                .withClaim("id", id)
                .withArrayClaim("authorities", userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toArray(String[]::new))
                .withExpiresAt(expiredDate())
                .withIssuedAt(new Date())
                .sign(algorithm);
    }



    private String getKey(){
        return Key;
    }

    private Date expiredDate(){
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.HOUR,expire);
        return calendar.getTime();
    }

    public UserDetails toUserDetails(DecodedJWT decodedJWT){
        Map<String, Claim> claims = decodedJWT.getClaims();
        return User.withUsername(claims.get("name").asString())
                .authorities(claims.get("authorities").asArray(String.class))
                .build();
    }

    public int toId(DecodedJWT decodedJWT){
        Map<String, Claim> claims = decodedJWT.getClaims();
        return claims.get("id").asInt();
    }
    public Date getExpiredDate(){
        return this.expiredDate();
    }
}
