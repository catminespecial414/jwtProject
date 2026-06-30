package com.example.controller;

import com.example.Utils.Const;
import com.example.Utils.ControllerUtils;
import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.dto.Interact;
import com.example.entity.dto.Topic;
import com.example.entity.vo.request.AddCommentsVO;
import com.example.entity.vo.request.TopicCreateVO;
import com.example.entity.vo.request.TopicUpdateVO;
import com.example.entity.vo.response.*;
import com.example.service.AccountService;
import com.example.service.TopicService;
import com.example.service.WeatherService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/forum")
public class ForumController {

    @Resource
    private WeatherService weatherService;

    @Resource
    private TopicService topicService;

    @Resource
    ControllerUtils controllerUtils;
    @Resource
    private AccountService accountService;

    //应该用GET?
    @PostMapping("/weather")
    public RestBean<WeatherVO> weather(double longitude, double latitude) {
        WeatherVO weatherVO = weatherService.fetchWeather(longitude, latitude);
        return weatherVO == null ? RestBean.failure(400, "天气请求参数或内部错误!") : RestBean.success(weatherVO);
    }

    //应该用GET?
    @PostMapping("/type")
    public RestBean<List<TopicTypeVO>> listType() {
        return RestBean.success(topicService.listType().stream().map(type -> type.asViewObject(TopicTypeVO.class)).toList());
    }

    @PostMapping("/create-topic")
    public RestBean<Void> createTopic(@Valid @RequestBody TopicCreateVO vo, @RequestAttribute(Const.ATTR_USER_ID) int id) {
        Account account = accountService.findUserDetailsByUserId(id);
        if (account.getMute()) {
            return RestBean.forbidden("用户被禁言!");
        }
        return controllerUtils.messageHandle(() -> topicService.createTopic(id, vo));
    }

    @GetMapping("/list-topic")
    public RestBean<List<TopicPreviewVO>> listTopic(@RequestParam @Min(0) @Max(2000) int page, @RequestParam @Min(0) int type, String filter) {
        return RestBean.success(topicService.listTopicPreviewByPage(page, type, filter));
    }

    @GetMapping("/top-list-topic")
    public RestBean<List<TopicTopVO>> listTopTopic() {
        return RestBean.success(topicService.listTopTopic());
    }

    @GetMapping("/topic")
    public RestBean<TopicDetailsVO> topic(@RequestAttribute(Const.ATTR_USER_ID) int id, @RequestParam int tid) {
        TopicDetailsVO topic = topicService.getTopic(tid, id);
        if (topic != null)
            return RestBean.success(topic);
        return RestBean.failure(404, "帖子不存在或被屏蔽!");
    }

    @GetMapping("/interact")
    public RestBean<Void> interact(@RequestParam int tid, @RequestParam @Pattern(regexp = "(like|collect)") String type, @RequestParam Boolean state, @RequestAttribute(Const.ATTR_USER_ID) int id) {
        topicService.interact(Interact.builder().uid(id).tid(tid).time(new Date()).type(type).state(state).build());
        return RestBean.success();
    }

    @GetMapping("/collects")
    public RestBean<List<TopicPreviewVO>> collects(@RequestAttribute(Const.ATTR_USER_ID) int id) {
        return RestBean.success(topicService.getCollects(id));
    }

    @PostMapping("/update-topic")
    public RestBean<Void> updateTopic(@RequestBody TopicUpdateVO vo, @RequestAttribute(Const.ATTR_USER_ID) int id) {
        System.out.println("vo的参数为: " + vo);
        System.out.println(topicService.updateTopic(vo, id));
        return RestBean.success();
    }

    @PostMapping("/add-comment")
    public RestBean<Void> addComments(@RequestAttribute(Const.ATTR_USER_ID) int id,
                                      @Valid @RequestBody AddCommentsVO addCommentsVO) {
        Account account = accountService.findUserDetailsByUserId(id);
        if (account.getMute()) {
            return RestBean.forbidden("用户被禁言!");
        }
        topicService.addComments(id, addCommentsVO);
        return RestBean.success();
    }

    @GetMapping("comments")
    public RestBean<List<CommentVO>> comment(@RequestParam int tid, @RequestParam @Min(0) int page) {
        return RestBean.success(topicService.getComments(tid, page));
    }

    @GetMapping("delete-comment")
    public RestBean<Void> deleteComment(@RequestAttribute(Const.ATTR_USER_ID) int id,
                                        @RequestParam int cid) {
        topicService.deleteComment(id, cid);
        return RestBean.success();
    }

    @GetMapping("user-topic")
    public RestBean<List<Topic>> listUserTopic(@RequestAttribute(Const.ATTR_USER_ID) int id){
        return RestBean.success(topicService.listTopicByUser(id));
    }

    @GetMapping("delete-topic")
    public RestBean<Void> deleteTopic(@RequestParam int tid, @RequestAttribute(Const.ATTR_USER_ID)int uid){
        return topicService.deleteTopic(tid, uid) ? RestBean.success() : RestBean.failure(400, "删除失败");
    }
}
