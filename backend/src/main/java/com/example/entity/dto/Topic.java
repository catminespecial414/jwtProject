package com.example.entity.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("db_topic")
public class Topic {
    @TableId
    Integer id;
    String title;
    String content;
    Integer uid;
    Integer type;
    Date time;
    Integer top;
    Integer locked;
    Integer invisible;
}
