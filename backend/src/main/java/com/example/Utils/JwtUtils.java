package com.example.Utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;

@Component
public class JwtUtils {
//    !!! 不能是static !!!
    @Value("${spring.security.jwt.key}")
    private String Key;
    @Value("${spring.security.jwt.expire}")
    private int expire;

    public String createJwt(UserDetails userDetails, int id, String name) {
        Algorithm algorithm = Algorithm.HMAC256(getKey());
        return JWT.create()
                .withClaim("name", name)
                .withClaim("id", id)
                .withClaim("authorities", String.valueOf(userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()))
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
    public Date getExpiredDate(){
        return this.expiredDate();
    }
}
