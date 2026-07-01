package com.example.controller.admin;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.example.Utils.ProhibitedUtils;
import com.example.entity.PageRestBean;
import com.example.entity.RestBean;
import com.example.entity.vo.response.TopicPreviewVO;
import com.example.service.TopicService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/forum")
public class ForumAdminController {

    @Resource
    TopicService topicService;

    @Resource
    ProhibitedUtils prohibitedUtils;

    @GetMapping("/list")
    public PageRestBean<TopicPreviewVO> listForum(@RequestParam int page,
                                                  @RequestParam int size,
                                                  @RequestParam(required = false) String keyWord){
        JSONObject result = topicService.listAllTopicByPage(page, size, keyWord);
        return PageRestBean.success(result.getJSONArray("list").toList(TopicPreviewVO.class),
                result.getIntValue("total"),
                page);
    }

    @GetMapping("/delete")
    public RestBean<Void> deleteForum(@RequestParam int id){
        topicService.deleteTopic(id);
        return RestBean.success();
    }

    @PostMapping("/top")
    public RestBean<Void> topForum(@RequestBody JSONObject object){
        topicService.topTopic(object.getIntValue("id"), object.getBooleanValue("isTop"));
        return RestBean.success();
    }

    @PostMapping("/lock")
    public RestBean<Void> lockForum(@RequestBody JSONObject object){
        topicService.lockTopic(object.getIntValue("id"), object.getBooleanValue("isLock"));
        return RestBean.success();
    }

    @PostMapping("/invisible")
    public RestBean<Void> invisibleForum(@RequestBody JSONObject object){
        topicService.invisibleTopic(object.getIntValue("id"), object.getBooleanValue("isInvisible"));
        return RestBean.success();
    }

    @GetMapping("prohibited-list")
    public RestBean<List<String>> getProhibitedWords(){
        return RestBean.success(prohibitedUtils.getProhibitedWords());
    }

    @PostMapping("save-prohibited")
    public RestBean<Void> saveProhibitedWords(@RequestBody JSONArray array){
        prohibitedUtils.setProhibitedWord(array.toJavaList(String.class));
        return RestBean.success();
    }
}
