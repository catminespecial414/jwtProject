package com.example.Utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.Verification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.Deque;
import java.util.Map;

@Component
public class JwtUtils {
//    !!! 不能是static !!!
    @Value("${spring.security.jwt.key}")
    private String Key;
    @Value("${spring.security.jwt.expire}")
    private int expire;

    public DecodedJWT resolveToken(String headerToken) {
        String token = convertToken(headerToken);
        if(token==null) return null;
        Algorithm algorithm = Algorithm.HMAC256(getKey());
        JWTVerifier verification = JWT.require(algorithm).build();
        try {
            DecodedJWT verify = verification.verify(token);
            Date expiresAt = verify.getExpiresAt();
            if (expiresAt != null && new Date().after(expiresAt)) {
                System.out.println("JWT expired");
                return null;
            }
            return verify;
        } catch (JWTVerificationException e) {
            System.out.println("JWT invalid: " + e.getMessage());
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
