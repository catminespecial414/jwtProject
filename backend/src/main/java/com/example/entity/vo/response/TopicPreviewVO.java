package com.example.entity.vo.response;

import lombok.Data;

import java.util.List;

@Data
public class TopicPreviewVO {
    int id;
    int type;
    String topicName;
    String topicDescription;
    List<String> images;
    int uid;
    String userName;
    String avatar;
}
