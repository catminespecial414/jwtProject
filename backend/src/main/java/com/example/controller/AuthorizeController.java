package com.example.controller;

import com.example.entity.RestBean;
import com.example.service.AccountService;
import com.sun.net.httpserver.HttpServer;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthorizeController {
    @Resource
    AccountService service;

    @GetMapping("ask-code")
    public RestBean<Void> askCode(@RequestParam("email") String email,
                                  @RequestParam("type") String type,
                                  HttpServletRequest request){
        String message = service.registerEmailVerifyCode(type, email, request.getRemoteAddr());
        if(message == null){
            return RestBean.success();
        }
        else return RestBean.failure(400, message);
    }

}
