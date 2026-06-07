package com.example.entity.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.entity.BaseData;
import lombok.Data;

@Data
@TableName("jwt_project.db_topic_type")
public class TopicType implements BaseData {
    private Integer id;
    private String label;
    private String value;
    private String color;
}
