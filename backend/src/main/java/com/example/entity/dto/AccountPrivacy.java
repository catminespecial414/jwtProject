package com.example.entity.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.entity.BaseData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@TableName("db_account_privacy_status")
public class AccountPrivacy implements BaseData {
    @TableId(type = IdType.AUTO)
    private final Integer id;
    private Integer phone = 0;
    private Integer email = 0;
    private Integer wx = 0;
    private Integer qq = 0;
    private Integer sex = 0;
}