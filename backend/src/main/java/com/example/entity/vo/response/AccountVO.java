package com.example.entity.vo.response;

import lombok.Data;

import java.util.Date;

@Data
//@Builder
public class AccountVO {
    String username;
    String email;
    String role;
    String avatar;
    Date registerDate;
}
