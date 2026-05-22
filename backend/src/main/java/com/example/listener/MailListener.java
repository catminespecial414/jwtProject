package com.example.listener;

import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RabbitListener
public class MailListener {

    @Resource
    JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String username;

    @RabbitListener(queues = "emailVerifyQueue")
    public void sendMailMessage(Map<String, Object> data){
        System.out.println("收到MQ消息：" + data);
        String email = (String) data.get("email");
        // 处理 code 字段为 Integer 类型
        Integer code = (Integer) data.get("code");
        String type = (String) data.get("type");

        // 将 code 转换为字符串
        SimpleMailMessage message = switch (type) {
            case "register" -> createSimpleMailMessage("欢迎来注册网站", "您的验证码为" + code.toString(), email);
            case "login" -> createSimpleMailMessage("登录", "您的登录验证码为: " + code.toString(), email);
            case "reset" -> createSimpleMailMessage("重置密码", "您的重置密码验证码为: " + code.toString(), email);
            case "modify" -> createSimpleMailMessage("修改邮箱", "您的更换邮箱验证吗为: " + code.toString() + ", 已发送到您的新邮箱内, 如非本人操作,请无视", email);
            default -> throw new IllegalStateException("Unexpected value: " + type);
        };
        mailSender.send(message);
    }

    private SimpleMailMessage createSimpleMailMessage(String title, String content, String email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setSubject(title);
        message.setText(content);
        message.setTo(email);
        message.setFrom(username);
        return message;
    }
}
