package com.example.entity.vo.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Valid
@AllArgsConstructor
@Data
public class ConformResetVO {
    @Email
    @Length(min=5, max=100)
    String email;
    @Length(max = 5, min = 5)
    String code;
    @Length(min = 6, max = 20)
    String prePassword;
    //状态,0: 接收的是原密码, 1: 接收的验证码
    @Length(min = 1, max = 1)
    String state;

}
