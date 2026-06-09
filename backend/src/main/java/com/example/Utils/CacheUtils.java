package com.example.Utils;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class CacheUtils {
    @Resource
    StringRedisTemplate stringRedisTemplate;

    public <T> void saveToCache(String key,T value, long expire){
        stringRedisTemplate.opsForValue().set(key, JSONObject.from(value).toJSONString(), expire, TimeUnit.SECONDS);
    }

    public <T> void saveToCache(String key, List<T> value, long expire){
        stringRedisTemplate.opsForValue().set(key, JSONArray.from(value).toJSONString(), expire, TimeUnit.SECONDS);
    }

    public <T> T takeCache(String key, Class<T> valueType){
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key))
                .map(v -> JSONObject.parseObject(v).to(valueType))
                .orElse(null);
    }
    public <T> List<T> takeCacheList(String key, Class<T> valueType){
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key))
                .map(v -> JSONArray.parseArray(v, valueType))
                .orElse(Collections.emptyList());
    }

    /**
     *
     * @param key redis缓存中的key
     * @param expire 存在时间,默认为0时删除所有
     */
    public void delCache(String key, long expire){
        //删除掉所有缓存时间大于expire的缓存
        if (stringRedisTemplate.hasKey(key)){
            if (stringRedisTemplate.getExpire(key, TimeUnit.SECONDS) > expire) {
                 stringRedisTemplate.delete(key);
            }
        }
    }

}
