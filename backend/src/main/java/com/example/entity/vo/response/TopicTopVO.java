package com.example.entity.vo.response;

import lombok.Data;

import java.util.Date;

@Data
public class TopicTopVO {
    int id;
    int type;
    String title;
    Date time;
}
