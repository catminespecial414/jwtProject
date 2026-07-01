package com.example.controller;

import com.example.Utils.ControllerUtils;
import com.example.entity.RestBean;
import com.example.entity.vo.response.TorrentInfoVO;
import com.example.service.BTService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/bt")
public class BTController {

    @Resource
    ControllerUtils utils;

    @Resource
    BTService btService;

    @PostMapping("/auth/login")
    public RestBean<Void> loginBTServer() {
        return utils.messageHandle(() -> btService.login());
    }

    @GetMapping("list")
    public RestBean<List<TorrentInfoVO>> downloadList() {
        return RestBean.success(btService.getList());
    }

    @PostMapping("add")
    public RestBean<Void> addTorrent(@RequestBody Map<String, String> body) {
        String magnetUri = body.get("magnetUri");
        return utils.messageHandle(() -> btService.add(magnetUri));
    }

    @PostMapping("delete/{hash}")
    public RestBean<Void> deleteTorrent(@PathVariable String hash) {
        return utils.messageHandle(() -> btService.delete(hash));
    }

    @PostMapping("pause/{hash}")
    public RestBean<Void> pauseTorrent(@PathVariable String hash) {
        return utils.messageHandle(() -> btService.pause(hash));
    }

    @PostMapping("resume/{hash}")
    public RestBean<Void> resumeTorrent(@PathVariable String hash) {
        return utils.messageHandle(() -> btService.resume(hash));
    }

    @PostMapping("batch-delete")
    public RestBean<Void> batchDeleteTorrent(@RequestBody Map<String, List<String>> body) {
        List<String> hashes = body.get("hashes");
        return utils.messageHandle(() -> btService.batchDelete(hashes));
    }

    @PostMapping("batch-pause")
    public RestBean<Void> batchPauseTorrent(@RequestBody Map<String, List<String>> body) {
        List<String> hashes = body.get("hashes");
        return utils.messageHandle(() -> btService.batchPause(hashes));
    }

    @PostMapping("batch-resume")
    public RestBean<Void> batchResumeTorrent(@RequestBody Map<String, List<String>> body) {
        List<String> hashes = body.get("hashes");
        return utils.messageHandle(() -> btService.batchResume(hashes));
    }

    @GetMapping("status")
    public RestBean<Boolean> checkStatus() {
        return RestBean.success(btService.checkConnection());
    }
}