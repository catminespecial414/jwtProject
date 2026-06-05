package com.example.Utils;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Component
public class FlowUtils {

    @Resource
    StringRedisTemplate template;

    private static final LimitAction defaultAction = overclock -> !overclock;

    /**
     * 针对同一段时间内的多次请求限制
     */
    public boolean limitPeriodCounterCheck(String counterKey, int frequency, int period){
        return this.internalCheck(counterKey, frequency, period);
    }

    /**
     * 内部使用请求限制主要逻辑,frequency指使用次数而不是百分比频率
     *
     * @param counterKey 标记的需要计算次数的key
     * @param frequency  使用次数
     * @param period     使用周期
     * @return 是否通过检查
     */
    private boolean internalCheck(String counterKey, int frequency, int period) {
        if(Boolean.TRUE.equals(template.hasKey(counterKey))){
            Long value = Optional.ofNullable(template.opsForValue().increment(counterKey)).orElse(0L);
            return FlowUtils.defaultAction.run(value > frequency);
        }else {
            template.opsForValue().set(counterKey, "1", period, TimeUnit.SECONDS);
            return true;
        }
    }

    //请求冷却
    public boolean limitOnceLimit(String key, int blockTime){
        if(Boolean.TRUE.equals(template.hasKey(key))){
            return false;
        }else{
            template.opsForValue().set(key, "", blockTime, TimeUnit.MINUTES);
            return true;
        }
    }

    /**
     * 内部使用，限制行为与策略
     */
    private interface LimitAction {
        boolean run(boolean overclock);
    }

}
