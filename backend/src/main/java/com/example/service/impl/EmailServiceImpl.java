package com.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.Utils.Const;
import com.example.entity.dto.EmailRecord;
import com.example.mapper.EmailRecordMapper;
import com.example.service.EmailService;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmailServiceImpl implements EmailService {

    @Resource
    AmqpTemplate rabbitMqTemplate;

    @Resource
    EmailRecordMapper emailRecordMapper;

    @Override
    public void sendVerifyEmail(String type, String email, Integer code) {
        EmailRecord emailRecord = switch (type){
            case "register" -> new EmailRecord(email, "欢迎来注册网站", "您的验证码为"  + code.toString());
            case "login" -> new EmailRecord(email, "登录", "您的登录验证码为: " + code.toString());
            case "reset" -> new EmailRecord(email, "重置密码", "您的重置密码验证码为: " + code.toString());
            case "modify" -> new EmailRecord(email, "修改邮箱", "您的更换邮箱验证吗为: " + code.toString() + ", 已发送到您新的邮箱内, 如非本人操作,请无视");
            default -> throw new IllegalStateException("Unexpected value: " + type);
        };
        emailRecordMapper.insert(emailRecord);
        rabbitMqTemplate.convertAndSend(Const.MQ_MAIL, emailRecord);

    }

    @Override
    public Page<EmailRecord> listEmailRecords(int page, int size) {
        return emailRecordMapper.selectPage(Page.of(page, size,  true), Wrappers.emptyWrapper());
    }

    @Override
    public boolean resendEmail(int id) {
        EmailRecord emailRecord = emailRecordMapper.selectById(id);
        if(emailRecord ==  null)return false;
        emailRecord.setStatus(0);
        rabbitMqTemplate.convertAndSend(Const.MQ_MAIL, emailRecord);
        return emailRecordMapper.updateById(emailRecord) > 0;

    }
}
