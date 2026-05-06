package com.example.entity.vo.request;

import jakarta.validation.constraints.Email;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class EmailResetVO {
    @Email
    @Length(min=5, max=100)
    String email;
    @Length(max = 5, min = 5)
    String code;
    @Length(min = 6, max = 20)
    String password;
}
