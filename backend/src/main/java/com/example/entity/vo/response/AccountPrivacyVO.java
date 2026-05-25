package com.example.entity.vo.response;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class AccountPrivacyVO {
    private Integer id;
    private Integer phone = 0;
    private Integer email = 0;
    private Integer wx = 0;
    private Integer qq = 0;
    private Integer sex = 0;
}
