package com.example.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.Utils.CacheUtils;
import com.example.Utils.Const;
import com.example.Utils.FlowUtils;
import com.example.Utils.ProhibitedUtils;
import com.example.entity.dto.*;
import com.example.entity.vo.request.AddCommentsVO;
import com.example.entity.vo.request.TopicCreateVO;
import com.example.entity.vo.request.TopicUpdateVO;
import com.example.entity.vo.response.CommentVO;
import com.example.entity.vo.response.TopicDetailsVO;
import com.example.entity.vo.response.TopicPreviewVO;
import com.example.entity.vo.response.TopicTopVO;
import com.example.mapper.*;
import com.example.service.NotificationService;
import com.example.service.TopicService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
public class TopicServiceImpl extends ServiceImpl<TopicMapper, Topic> implements TopicService {

    @Resource
    private TopicTypeMapper topicTypeMapper;

    private Set<Integer> types = null;
    @Resource
    private FlowUtils flowUtils;

    @Resource
    private CacheUtils cacheUtils;

    @Resource
    AccountMapper accountMapper;

    @Resource
    TopicCommentsMapper topicCommentsMapper;

    @Resource
    AccountPrivacyMapper accountPrivacyMapper;

    @Resource
    AccountDetailsMapper accountDetailsMapper;

    @Resource
    StringRedisTemplate template;

    @Resource
    NotificationService notificationService;

    @Resource
    ProhibitedUtils prohibitedUtils;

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
        if (textLimitCheck(topicCreateVO.getContent(), 30000)) {
            return "文章字数超出限制!";
        }
        if (!types.contains(topicCreateVO.getType())) {
            return "不包含该主题,换个主题呗";
        }
        if (prohibitedUtils.containsProhibitedWord(topicCreateVO.getContent())) {
            return "包含违禁词";
        }
        if (!flowUtils.limitPeriodCounterCheck(Const.FORUM_TOPIC_CREATE_COUNTER + uid, 5, 3600)) {
            return "发的太多啦,慢点发";
        }
        //清空cache
        cacheUtils.delCache(Const.FORUM_TOPIC_PREVIEW_CACHE + "*", 0);
        Topic topic = new Topic();
        BeanUtils.copyProperties(topicCreateVO, topic);
        topic.setContent(topicCreateVO.getContent().toJSONString());
        topic.setType(topicCreateVO.getType());
        topic.setUid(uid);
        topic.setTime(new Date());
        topic.createIntro();
        if (this.save(topic)) {
            return null;
        } else return "Topic服务内部错误,请联系管理员";
    }

    @Override
    public String updateTopic(TopicUpdateVO vo, int uid) {
        if (textLimitCheck(vo.getContent(), 30000)) {
            return "文章字数超出限制!";
        }
        if (prohibitedUtils.containsProhibitedWord(vo.getContent())) {
            return "包含违禁词";
        }
        if (!types.contains(vo.getType())) {
            return "不包含该主题,换个主题呗";
        }
        int update = baseMapper.update(null, Wrappers.<Topic>update()
                .eq("id", vo.getId())
                .eq("uid", uid)
                .eq("locked", 0)
                .set("title", vo.getTitle())
                .set("content", vo.getContent().toJSONString())
                .set("type", vo.getType())
                .set("intro", Topic.recreateIntro(vo.getContent())));
        if (update > 0) {
            return null;
        }
        return "更新错误";
    }

    @Override
    public void addComments(int uid, AddCommentsVO vo) {
        String key = Const.FORUM_TOPIC_COMMENT_COUNTER + uid;
        //一分钟内发5条
        if (!flowUtils.limitPeriodCounterCheck(key, 5, 60)) {
            return;
        }
        if (prohibitedUtils.containsProhibitedWord(vo.getContent())) {
            return;
        }
        TopicComments topicComments = new TopicComments();
        topicComments.setUid(uid);
        BeanUtils.copyProperties(vo, topicComments);
        topicComments.setDate(new Date());
        topicCommentsMapper.insert(topicComments);

        Topic topic = baseMapper.selectById(vo.getTid());
        Account account = accountMapper.selectById(uid);
        if (vo.getQuote() > 0) {
            TopicComments comments = topicCommentsMapper.selectById(vo.getQuote());
            if (!Objects.equals(comments.getUid(), account.getId())) {
                notificationService.addNotification(Notification.builder()
                        .time(new Date())
                        .title("评论回复")
                        .content("用户" + account.getUsername() + "回复了你的评论")
                        .uid(comments.getUid())
                        .type("success")
                        .url(comments.getTid().toString())
                        .build());
            }
        } else if (!Objects.equals(account.getId(), topic.getUid())) {
            notificationService.addNotification(Notification.builder()
                    .time(new Date())
                    .title("帖子回复")
                    .content("用户" + account.getUsername() + "回复了你的帖子")
                    .uid(topic.getUid())
                    .type("success")
                    .url("index/topic-detail" + topic.getId())
                    .build());
        }

    }

    /**
     *
     * @param tid   title of the topic
     * @param page, default 0
     * @return List<CommentVO>
     */
    @Override
    public List<CommentVO> getComments(int tid, int page) {
        Page<TopicComments> comments = Page.of(page + 1, 10);
        topicCommentsMapper.selectPage(comments, Wrappers.<TopicComments>query().eq("tid", tid));

        List<CommentVO> list = comments.getRecords().stream().map(tp -> {
            CommentVO commentVO = new CommentVO();
            BeanUtils.copyProperties(tp, commentVO);
            if (tp.getQuote() > 0) {
                TopicComments quotedComment = topicCommentsMapper.selectOne(Wrappers.<TopicComments>query().eq("id", tp.getQuote()).orderByDesc("date"));
                if (quotedComment != null) {
                    commentVO.setQuote(accountMapper.selectById(quotedComment.getUid()).getUsername() + " " + quotedComment.getContent());
                } else {
                    commentVO.setQuote("原帖已删除");
                }
                commentVO.setContent(tp.getContent());
            }
            CommentVO.User user = fillUserDetailsByPrivacy(new CommentVO.User(), tp.getUid());
            commentVO.setUser(user);
            return commentVO;
        }).toList();
        return list;
    }

    @Override
    public void deleteComment(int id, int cid) {
        topicCommentsMapper.delete(Wrappers.<TopicComments>query().eq("id", cid).eq("uid", id));
    }

    @Override
    public void deleteTopic(int id) {
        baseMapper.deleteById(id);
        baseMapper.deleteCollect(id);
        cacheUtils.delCache(Const.FORUM_TOPIC_PREVIEW_CACHE + id, 0);
    }

    @Override
    public boolean deleteTopic(int tid, int uid) {
        Topic topic = baseMapper.selectById(tid);
        if (topic.getUid().equals(uid)) {
            cacheUtils.delCache(Const.FORUM_TOPIC_PREVIEW_CACHE + "*", 0);
            baseMapper.deleteCollect(tid);
            deleteTopic(tid);
            return true;
        }
        return false;
    }

    @Override
    public void topTopic(int id, boolean isTop) {
        baseMapper.update(null, Wrappers.<Topic>update().eq("id", id).set("top", isTop));
    }

    @Override
    public void lockTopic(int id, boolean isLock) {
        baseMapper.update(null, Wrappers.<Topic>update().eq("id", id).set("locked", isLock));
        cacheUtils.delCache(Const.FORUM_TOPIC_PREVIEW_CACHE + "*", 0);
    }

    @Override
    public void invisibleTopic(int id, boolean isInvisible) {
        baseMapper.update(null, Wrappers.<Topic>update().eq("id", id).set("invisible", isInvisible));
    }

    private void shortContent(JSONArray ops, StringBuilder previewText, Consumer<Object> imageHandler) {
        for (Object o : ops) {
            Object insert = JSONObject.from(o).get("insert");
            if (insert instanceof String text) {
                if (previewText.length() > 300) continue;
                previewText.append(text);
            } else if (insert instanceof Map<?, ?> map) {
                Optional.ofNullable(map.get("image")).ifPresent(imageHandler);
            }
        }
    }

    @Override
    public List<TopicPreviewVO> listTopicPreviewByPage(int pageNumber, int type, String filter) {
        String key = Const.FORUM_TOPIC_PREVIEW_CACHE + type;
        List<TopicPreviewVO> topicCreateVOS = cacheUtils.takeCacheList(key, TopicPreviewVO.class);
        if (!List.of("time", "likes", "comment").contains(filter)) {
            filter = "time";
        }
        if (!topicCreateVOS.equals(Collections.emptyList()))
            return topicCreateVOS;
        Page<Topic> page = Page.of(pageNumber, 10);
        if (type == 0) {
            baseMapper.selectPage(page, Wrappers.<Topic>query()
                    .eq("invisible", 0).orderByDesc(filter));
        } else
            baseMapper.selectPage(page, Wrappers.<Topic>query().eq("type", type)
                    .eq("invisible", 0).orderByDesc(filter));
        List<Topic> topics = page.getRecords();
        List<TopicPreviewVO> collect = Optional.ofNullable(topics)
                .orElse(Collections.emptyList())
                .stream()
                .map(this::resolveTopicPreview)
                .collect(Collectors.toList());
        cacheUtils.saveToCache(key, collect, 50);
        return collect;
    }

    @Override
    public JSONObject listAllTopicByPage(int page, int size, String keyWords) {
        Page<Topic> topicPage = baseMapper.selectPage(Page.of(page, size),
                Wrappers.<Topic>query()
                        .select("id", "title", "type", "time", "uid", "top", "locked", "invisible")
                        .like(keyWords != null, "title", "%" + keyWords + "%")
                        .orderByDesc("time"));
        List<TopicPreviewVO> collect = topicPage.getRecords().stream().map(this::resolveTopicPreview).toList();
        return JSONObject.of("list", collect, "total", topicPage.getTotal());
    }

    @Override
    public List<Topic> listTopicByUser(int id) {
        return baseMapper.selectList(Wrappers.<Topic>query().eq("uid", id));
    }

    @Override
    public List<TopicTopVO> listTopTopic() {
        List<Topic> topics = baseMapper.selectList(Wrappers.<Topic>query()
                .select("type", "title", "time", "id")
                .eq("top", 1)
                .eq("invisible", 0));
        return topics.stream().map(t -> {
            TopicTopVO topicTopVO = new TopicTopVO();
            BeanUtils.copyProperties(t, topicTopVO);
            return topicTopVO;
        }).toList();
    }

    @Override
    public TopicDetailsVO getTopic(int tid, int uid) {
        TopicDetailsVO topicDetailsVO = new TopicDetailsVO();
        Topic topic = baseMapper.selectById(tid);
        if (topic.getInvisible() == 1 && uid != topic.getUid()) return null;
        BeanUtils.copyProperties(topic, topicDetailsVO);
        TopicDetailsVO.User user = new TopicDetailsVO.User();
        topicDetailsVO.setUser(fillUserDetailsByPrivacy(user, topic.getUid()));
        TopicDetailsVO.Interact interact = new TopicDetailsVO.Interact(
                hasInteract(tid, uid, "like"),
                hasInteract(tid, uid, "collect")
        );
        topicDetailsVO.setInteract(interact);
        topicDetailsVO.setComments(topicCommentsMapper.selectCount(Wrappers.<TopicComments>query().eq("tid", tid)));
        return topicDetailsVO;
    }

    @Override
    public void interact(Interact interact) {
        String type = interact.getType();
        Boolean state = interact.getState();
        synchronized (type.intern()) {
            template.opsForHash().put(type, interact.toKey(), state.toString());
            saveInteractSchedule(type);
        }
    }

    @Override
    public List<TopicPreviewVO> getCollects(int id) {
        return baseMapper.getCollects(id).stream()
                .map(topic -> {
                    TopicPreviewVO topicPreviewVO = new TopicPreviewVO();
                    BeanUtils.copyProperties(topic, topicPreviewVO);
                    return topicPreviewVO;
                }).toList();
    }

    private final Map<String, Boolean> state = new HashMap<>();
    ScheduledExecutorService service = Executors.newScheduledThreadPool(2);

    //3秒存一次
    private void saveInteractSchedule(String type) {
        if (!state.getOrDefault(type, false)) {
            state.put(type, true);
            service.schedule(() -> {
                this.saveInteract(type);
                state.put(type, false);
            }, 3, TimeUnit.SECONDS);
        }
    }

    private void saveInteract(String type) {

        synchronized (type.intern()) {
            List<Interact> check = new ArrayList<>();
            List<Interact> uncheck = new ArrayList<>();
            template.opsForHash().entries(type).forEach((key, value) -> {
                boolean checked = Boolean.parseBoolean(value.toString());
                if (checked) {
                    check.add(
                            Interact.parseRedisToInteract(
                                    key.toString(), type, true));
                } else {
                    uncheck.add(
                            Interact.parseRedisToInteract(
                                    key.toString(), type, false));
                }
            });
            if (!check.isEmpty()) {
                baseMapper.addInteract(check);
            }
            if (!uncheck.isEmpty()) {
                baseMapper.deleteInteract(uncheck);
            }
            template.delete(type);
        }
    }

    private boolean hasInteract(int tid, int uid, String type) {
        String key = uid + ":" + tid;
        if (template.hasKey(key)) {
            return Boolean.parseBoolean(template.opsForHash().entries(type).get(key).toString());
        }
        return baseMapper.userInteractCount(tid, uid) != 0;
    }

    private <T> T fillUserDetailsByPrivacy(T target, int uid) {
        AccountDetails accountDetails = accountDetailsMapper.selectById(uid);
        AccountPrivacy accountPrivacy = accountPrivacyMapper.selectById(uid);
        Account account = accountMapper.selectById(uid);
        String[] ignores;
        if (accountPrivacy != null) {
            ignores = accountPrivacy.hiddenFields();
        } else ignores = new String[0];
        BeanUtils.copyProperties(account, target, ignores);
        BeanUtils.copyProperties(accountDetails, target, ignores);
        return target;
    }

    private TopicPreviewVO resolveTopicPreview(Topic topic) {
        TopicPreviewVO topicPreviewVO = new TopicPreviewVO();
        BeanUtils.copyProperties(accountMapper.selectById(topic.getUid()), topicPreviewVO);
        BeanUtils.copyProperties(topic, topicPreviewVO);
        List<String> images = new ArrayList<>();
        StringBuilder previewText = new StringBuilder();
        topicPreviewVO.setLike(baseMapper.interactCount(topic.getId(), "like"));
        topicPreviewVO.setCollect(baseMapper.interactCount(topic.getId(), "collect"));
        if (topic.getContent() != null) {
            JSONArray ops = JSON.parseObject(topic.getContent()).getJSONArray("ops");
            shortContent(ops, previewText, (obj) -> images.add(obj.toString()));
        }
        topicPreviewVO.setImages(images);
        topicPreviewVO.setTopicDescription(previewText.toString());
        return topicPreviewVO;
    }

    private boolean textLimitCheck(JSONObject jsonObject, int max) {
        if (jsonObject == null) return false;
        long length = 0;
        for (Object op : jsonObject.getJSONArray("ops")) {
            length += JSONObject.from(op).getString("insert").length();
        }
        return length > Const.TOPIC_CONTENT_MAX_LENGTH;
    }
}
