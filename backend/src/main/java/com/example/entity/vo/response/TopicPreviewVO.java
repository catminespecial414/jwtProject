package com.example.entity.vo.response;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TopicPreviewVO {
    int id;
    int type;
    String title;
    String topicDescription;
    List<String> images;
    int uid;
    String username;
    String avatar;
    Date time;
    int like;
    int collect;
    int top;
    Integer locked;
    Integer invisible;
}
