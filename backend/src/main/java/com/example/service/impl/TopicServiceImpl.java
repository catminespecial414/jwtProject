package com.example.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.Utils.Const;
import com.example.Utils.FlowUtils;
import com.example.entity.dto.Topic;
import com.example.entity.dto.TopicType;
import com.example.entity.vo.request.TopicCreateVO;
import com.example.mapper.TopicMapper;
import com.example.mapper.TopicTypeMapper;
import com.example.service.TopicService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TopicServiceImpl extends ServiceImpl<TopicMapper, Topic> implements TopicService {

    @Resource
    private TopicTypeMapper topicTypeMapper;

    private Set<Integer> types = null;
    @Resource
    private FlowUtils flowUtils;

    @PostConstruct
    private void initTypes() {
        types = listType().stream().map(TopicType::getId).collect(Collectors.toSet());
    }

    @Override
    public List<TopicType> listType() {
        return topicTypeMapper.selectList(null);
    }

    @Override
    public String createTopic(int uid, TopicCreateVO topicCreateVO) {
        if(textLimitCheck(topicCreateVO.getContent())){
            return "文章字数超出限制!";
        }
        if(!types.contains(topicCreateVO.getType())){
            return "不包含该主题,换个主题呗";
        }
        if(!flowUtils.limitPeriodCounterCheck(Const.FORUM_TOPIC_CREATE_COUNTER + uid, 5, 3600)){
            return "发的太多啦,慢点发";
        }
        Topic topic = new Topic();
        BeanUtils.copyProperties(topicCreateVO, topic);
        topic.setContent(topicCreateVO.getContent().toJSONString());
        topic.setType(topicCreateVO.getType());
        topic.setUid(uid);
        topic.setTime(new Date());
        if(this.save(topic)){
            return null;
        }
        else return "Topic服务内部错误,请联系管理员";
    }

    private boolean textLimitCheck(JSONObject jsonObject) {
        if(jsonObject == null)return false;
        long length = 0;
        for(Object op : jsonObject.getJSONArray("ops")) {
            length += JSONObject.from(op).getString("insert").length();
        }
        return length > Const.TOPIC_CONTENT_MAX_LENGTH;
    }
}
