package com.example.entity.vo.response;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.Date;

@Data
public class CommentVO {
    int id;
    int tid;
    //注意这里的quote和Comment类的quote不同,是引用的评论的内容
    String quote;
    String content;
    Date date;
    User user;
    @Data
    public static class User {
        Integer id;
        String username;
        String avatar;
        Integer sex;
    }
}
