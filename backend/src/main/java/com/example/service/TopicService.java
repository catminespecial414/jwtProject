package com.example.service;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.Interact;
import com.example.entity.dto.Topic;
import com.example.entity.dto.TopicType;
import com.example.entity.vo.request.AddCommentsVO;
import com.example.entity.vo.request.TopicCreateVO;
import com.example.entity.vo.request.TopicUpdateVO;
import com.example.entity.vo.response.CommentVO;
import com.example.entity.vo.response.TopicDetailsVO;
import com.example.entity.vo.response.TopicPreviewVO;
import com.example.entity.vo.response.TopicTopVO;

import java.util.List;

public interface TopicService extends IService<Topic> {
    List<TopicType> listType();
    String createTopic(int uid, TopicCreateVO topicCreateVO);

    List<TopicPreviewVO> listTopicPreviewByPage(int page, int type, String filter);

    JSONObject listAllTopicByPage(int page, int type, String keyWord);

    List<Topic> listTopicByUser(int id);

    List<TopicTopVO> listTopTopic();

    TopicDetailsVO getTopic(int tid, int id);

    void interact(Interact interact);

    List<TopicPreviewVO> getCollects(int id);

    String updateTopic(TopicUpdateVO topicUpdateVO, int uid);

    void addComments(int uid, AddCommentsVO addCommentsVO);

    List<CommentVO> getComments(int tid, int page);

    void deleteComment(int id, int cid);

    void deleteTopic(int id);

    boolean deleteTopic(int id, int uid);

    void topTopic(int id, boolean isTop);

    void lockTopic(int id, boolean isLock);

    void invisibleTopic(int id, boolean isInvisible);
}
