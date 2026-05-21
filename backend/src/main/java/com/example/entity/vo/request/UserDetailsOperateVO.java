package com.example.entity.vo.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UserDetailsOperateVO {
    @Pattern(regexp= "^[a-zA-Z\\u4e00-\\u9fa5]+$")
    @Length(min= 3, max = 15)
    String name;
    @Length(min = 11, max= 11)
    @Pattern(regexp = "^[0-9]")
    int telephone;
    @Length(max = 20)
    int wx;
    @Length(max = 13)
    int qq;
    @Length(max = 1000)
    String description;
    @Max(1) @Min(0)
    int sex;
}
