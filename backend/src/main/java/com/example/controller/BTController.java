package com.example.controller;

import com.example.Utils.ControllerUtils;
import com.example.entity.RestBean;
import com.example.entity.vo.response.TorrentInfoVO;
import com.example.service.BTService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/bt")
public class BTController {

    @Resource
    ControllerUtils utils;

    @Resource
    BTService btService;

    @PostMapping("/auth/login")
    public RestBean<Void> loginBTServer(){
        return utils.messageHandle(() -> btService.login());
    }

    @GetMapping("list")
    public RestBean<List<TorrentInfoVO>> downloadList(){
        return RestBean.success(btService.getList());
    }
}
