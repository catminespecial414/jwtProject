package com.example.entity.vo.request;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PrivacySettingVO {
    @Pattern(regexp = "phone|wx|qq|email|sex")
    String type;
    int status;

}
