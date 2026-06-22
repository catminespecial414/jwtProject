package com.example.entity.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("db_topic_comments")
public class TopicComments {
    @TableId(type = IdType.AUTO)
    Integer id;
    Integer uid;
    Integer tid;
    Date date;
    Integer quote;
    String content;
    Integer likes;
}
