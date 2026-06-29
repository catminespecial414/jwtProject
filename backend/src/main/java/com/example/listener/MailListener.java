package com.example.listener;

import com.example.Utils.Const;
import com.example.entity.dto.EmailRecord;
import com.example.mapper.EmailRecordMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RabbitListener
@Slf4j
public class MailListener {

    @Resource
    JavaMailSender mailSender;

    @Resource
    EmailRecordMapper emailRecordMapper;

    @Value("${spring.mail.username}")
    private String username;

    @RabbitListener(queues = Const.MQ_MAIL)
    public void sendMailMessage(EmailRecord emailRecord){
        try {
            log.info("开始发送邮件{}", emailRecord);
            mailSender.send(createSimpleMailMessage(emailRecord));
            emailRecord.setStatus(1);
            emailRecordMapper.updateById(emailRecord);
            log.info("发送成功{}", emailRecord);
        } catch (MailException e) {
            log.info("发送失败{}", emailRecord);
            throw new RuntimeException(e);
        }
    }

    private SimpleMailMessage createSimpleMailMessage(EmailRecord email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setSubject(email.getTitle());
        message.setText(email.getContent());
        message.setTo(email.getEmail());
        message.setFrom(username);
        return message;
    }
}
