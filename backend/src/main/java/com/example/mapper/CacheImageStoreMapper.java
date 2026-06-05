package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.dto.CacheImage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CacheImageStoreMapper extends BaseMapper<CacheImage> {
}
