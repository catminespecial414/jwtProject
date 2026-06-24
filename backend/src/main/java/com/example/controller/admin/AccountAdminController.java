package com.example.controller.admin;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.RestBean;
import com.example.entity.vo.response.AccountVO;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/admin")
public class AccountAdminController {

    @Resource
    AccountService accountService;
    @GetMapping("/user-list")
    public RestBean<JSONObject> userList(int page, int size) {
        JSONObject jsonObject = new JSONObject();
        List<AccountVO> list = accountService.page(Page.of(page, size))
                .getRecords()
                .stream()
                .map(a -> a.asViewObject(AccountVO.class))
                .toList();
        jsonObject.put("list", list);
        jsonObject.put("total", accountService.count());
        return RestBean.success(jsonObject);
    }
}
