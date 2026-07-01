package com.example.controller.admin;

import com.example.entity.RestBean;
import com.example.entity.dto.EmailRecord;
import com.example.service.EmailService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.entity.PageRestBean;

import java.util.List;

@RestController
@RequestMapping("/api/admin/email")
public class EmailAdminController {

    @Resource
    EmailService service;

    @GetMapping("/list")
    public PageRestBean<EmailRecord> listEmailRecords(@RequestParam int page, @RequestParam int size){
        return PageRestBean.success(service.listEmailRecords(page, size));
    }

    @GetMapping("/resend")
    public RestBean<Void> resendEmailRecords(@RequestParam int id){

        return service.resendEmail(id) ? RestBean.success() :RestBean.failure(500, "邮件发送失败");
    }


}
