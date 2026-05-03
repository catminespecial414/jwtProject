package com.example.entity.vo.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class EmailRegisterVO {
    @Email
    @Length(min=5, max=100)
    String email;
    @Length(max = 5, min = 5)
    String code;
    @Pattern(regexp= "^[a-zA-Z\\u4e00-\\u9fa5]+$")
    @Length(min= 3, max = 15)
    String username;
    @Length(min = 6, max = 20)
    String password;
}
