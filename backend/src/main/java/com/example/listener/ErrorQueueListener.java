package com.example.listener;

import com.example.Utils.Const;
import com.example.entity.dto.EmailRecord;
import com.example.mapper.EmailRecordMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RabbitListener(queues = Const.MQ_ERROR)
public class ErrorQueueListener {

    @Resource
    EmailRecordMapper mapper;

    @RabbitHandler
    public void sendErrorToDatabase(EmailRecord record) {
        log.error("发送错误信息到数据库: {}",  record);
        record.setStatus(2);
        mapper.updateById(record);
    }
}
