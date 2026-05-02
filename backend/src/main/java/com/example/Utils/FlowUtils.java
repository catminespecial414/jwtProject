package com.example.Utils;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class FlowUtils {
    @Resource
    StringRedisTemplate template;
    //请求冷却
    public boolean limitOnceLimit(String key, int blockTime){
        if(Boolean.TRUE.equals(template.hasKey(key))){
            return false;
        }else{
            template.opsForValue().set(key, "", blockTime, TimeUnit.MINUTES);
            return true;
        }

    }

}
