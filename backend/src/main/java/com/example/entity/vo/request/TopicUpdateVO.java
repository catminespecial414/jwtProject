package com.example.entity.vo.request;

import com.alibaba.fastjson2.JSONObject;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TopicUpdateVO {
    @Min(0)
    int id;
    @Min(0)@Max(10)
    int type;
    @Size(min = 1, max = 255)
    String title;
    JSONObject content;
}
