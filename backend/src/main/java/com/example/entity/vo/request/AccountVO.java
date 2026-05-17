package com.example.entity.vo.request;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
//@Builder
public class AccountVO {
    String username;
    String email;
    String role;
    Date registerDate;
}
