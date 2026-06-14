package com.example.entity.vo.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class AddCommentsVO {
    @Min(1)
    int tid;
    @Min(-1)
    int quote;
    String content;
}
