package com.example.entity.vo.response;

import lombok.Builder;
import lombok.Data;

import java.util.Date;
@Data
@Builder
public class AuthorizeVO {
//    String nickname;
    String username;
    String role;
    String token;
    Date expire;
}
