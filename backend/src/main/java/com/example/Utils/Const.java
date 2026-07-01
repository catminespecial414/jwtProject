package com.example.Utils;
//存放一些统一的属性
public class Const {
    public static final String JWT_BLACK_LIST = "jwt:blacklist:";
    public static final int ORDER_CORS = -102;
    public static final int ORDER_LIMIT = - 101;

    public static final String FLOW_LIMIT_BLOCK = "flow:limit:";

    //用户相关
    public static final String ROLE_DEFAULT = "user";
    public static final String ROLE_ADMIN = "admin";
    public static final String BANNED_BLOCK = "banned:block:";

    //邮件相关
    public static final String VERIFY_EMAIL_LIMIT = "verify:email:limit:";
    public static final String VERIFY_EMAIL_DATA = "verify:email:data:";
    public final static String MQ_MAIL = "mail";
//    public final static String MQ_MAIL = "emailVerifyQueue";
    public final static String MQ_ERROR = "error";

    public static final String FLOW_LIMIT_COUNTER =  "flow:limit:counter:";

    public static final String ATTR_USER_ID = "userId";

    //论坛相关
    public static final String FORUM_IMAGE = "forum:image:";
    public static final String WEATHER_CACHE = "weather:cache:";
    public static final int TOPIC_CONTENT_MAX_LENGTH = 30000;
    public static final String FORUM_TOPIC_CREATE_COUNTER  = "forum:topic:";
    public static final String FORUM_TOPIC_PREVIEW_CACHE = "forum:preview:cache:";

    public static final String FORUM_TOPIC_COMMENT_COUNTER = "forum:comment:counter:";

    //图片相关
    public static final int PICTURE_MAX_LENGTH = 1024*1024*20;
}
