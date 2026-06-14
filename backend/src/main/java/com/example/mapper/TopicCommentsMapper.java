package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.dto.TopicComments;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TopicCommentsMapper extends BaseMapper<TopicComments> {
}
