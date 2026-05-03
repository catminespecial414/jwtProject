package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.vo.request.EmailRegisterVO;
import com.example.service.AccountService;
import com.sun.net.httpserver.HttpServer;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.function.Supplier;

@Validated  //添加校验
@RestController
@RequestMapping("/api/auth")
public class AuthorizeController {
    @Resource
    AccountService service;

    @GetMapping("ask-code")
    public RestBean<Void> askCode(@RequestParam("email") @Email String email,
                                  @RequestParam("type") @Pattern(regexp = "register|login|reset") String type,
                                  HttpServletRequest request){
        return messageHandle(() ->
                service.registerEmailVerifyCode(type, email, request.getRemoteAddr()));
    }
    @PostMapping("register")
    public RestBean<Void> register(@RequestBody @Valid EmailRegisterVO vo){
        return messageHandle(()->
                service.registerEmailAccount(vo));
    }

    private RestBean<Void> messageHandle(Supplier<String> action){
        String message = action.get();
        return message == null ? RestBean.success() : RestBean.failure(400, message);
    }
}
