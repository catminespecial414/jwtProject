package com.example.entity.vo.request;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class ChangePasswordVO {
    @Length(min=6, max = 20)
    private String prepass;
    @Length(min=6, max = 20)
    private String pass;
    @Length(min=5, max=5)
    private String code;

}
