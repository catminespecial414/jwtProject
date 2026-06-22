package com.example.controller;

import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.entity.vo.response.NotificationVO;
import com.example.service.NotificationService;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {
    @Resource
    NotificationService service;

    @GetMapping("/list")
    public RestBean<List<NotificationVO>> listNotification(@RequestAttribute(Const.ATTR_USER_ID) int id) {
        return RestBean.success(service.findUserNotification(id));
    }

    @GetMapping("/delete")
    public RestBean<String> deleteNotification(@RequestAttribute(Const.ATTR_USER_ID) @Min(0) int uid, @RequestParam int id) {
        service.deleteUserNotification(uid, id);
        return RestBean.success("删除成功");
    }

    @GetMapping("/delete-all")
    public RestBean<String> deleteAllNotification(@RequestAttribute(Const.ATTR_USER_ID) @Min(0) int uid) {
        service.deleteUserAllNotification(uid);
        return RestBean.success("删除成功");
    }
}
