package com.example.entity.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@TableName("db_topic_image_cache")
@AllArgsConstructor
public class CacheImage {
    private Integer id;
    private Integer level;
    private String username;
    private String imageName;
    private Date date;
    private Integer size;
}
