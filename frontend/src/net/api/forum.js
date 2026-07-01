/**
 * 论坛相关API接口
 * @module net/api/forum
 */
import {get, post} from "@/net/index.js";

// ========== 论坛类型相关 ==========

/**
 * 获取论坛话题类型列表
 * @param {Function} success - 成功回调，接收类型数组
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumType((data) => {
 *   console.log('论坛类型:', data);
 * });
 */
export const apiForumType = (success, failure) => {
    post("api/forum/type", {}, success, failure);
};

// ========== 话题列表相关 ==========

/**
 * 获取话题列表
 * @param {number} page - 页码
 * @param {number} type - 类型ID (0表示全部)
 * @param {string} filter - 筛选条件 (time-时间, heat-热度)
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumListTopic(1, 0, 'time', (data) => {
 *   console.log('话题列表:', data);
 * });
 */
export const apiForumListTopic = (page, type, filter, success, failure) => {
    get(`api/forum/list-topic?page=${page}&type=${type}&filter=${filter}`, success, failure);
};

/**
 * 获取置顶话题列表
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumTopListTopic((data) => {
 *   console.log('置顶话题:', data);
 * });
 */
export const apiForumTopListTopic = (success, failure) => {
    get("api/forum/top-list-topic", success, failure);
};

// ========== 话题详情相关 ==========

/**
 * 获取话题详情
 * @param {number} tid - 话题ID
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumTopic(123, (data) => {
 *   console.log('话题详情:', data);
 * });
 */
export const apiForumTopic = (tid, success, failure) => {
    get(`api/forum/topic?tid=${tid}`, success, failure);
};

/**
 * 创建话题
 * @param {Object} data - 话题数据
 * @param {number} data.type - 类型ID
 * @param {string} data.title - 话题标题
 * @param {string} data.content - 话题内容 (Delta格式JSON字符串)
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumCreateTopic({
 *   type: 1,
 *   title: '新话题',
 *   content: '{"ops":[{"insert":"内容"}]}'
 * }, () => {
 *   ElMessage.success('发表成功');
 * });
 */
export const apiForumCreateTopic = (data, success, failure) => {
    post("api/forum/create-topic", {
        type: data.type,
        title: data.title,
        content: data.content,
    }, success, failure);
};

/**
 * 更新话题
 * @param {Object} data - 话题数据
 * @param {number} data.id - 话题ID
 * @param {string} data.title - 话题标题
 * @param {string} data.content - 话题内容 (Delta格式JSON字符串)
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumUpdateTopic({
 *   id: 123,
 *   title: '更新后的标题',
 *   content: '{"ops":[{"insert":"新内容"}]}'
 * }, () => {
 *   ElMessage.success('更新成功');
 * });
 */
export const apiForumUpdateTopic = (data, success, failure) => {
    post("api/forum/update-topic", {
        id: data.id,
        title: data.title,
        content: data.content,
        type: data.type
    }, success, failure);
};

// ========== 评论相关 ==========

/**
 * 获取话题评论列表
 * @param {number} tid - 话题ID
 * @param {number} page - 页码
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumComments(123, 1, (data) => {
 *   console.log('评论列表:', data);
 * });
 */
export const apiForumComments = (tid, page, success, failure) => {
    get(`api/forum/comments?tid=${tid}&page=${page}`, success, failure);
};

/**
 * 添加评论
 * @param {Object} data - 评论数据
 * @param {number} data.tid - 话题ID
 * @param {number} data.quote - 引用的评论ID (-1表示无引用)
 * @param {string} data.content - 评论内容
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumAddComment({
 *   tid: 123,
 *   quote: -1,
 *   content: '这是我的评论'
 * }, () => {
 *   ElMessage.success('评论发表成功');
 * });
 */
export const apiForumAddComment = (data, success, failure) => {
    post("api/forum/add-comment", {
        tid: data.tid,
        quote: data.quote !== undefined ? data.quote : -1,
        content: data.content,
    }, success, failure);
};

/**
 * 删除评论
 * @param {number} cid - 评论ID
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumDeleteComment(456, () => {
 *   ElMessage.success('评论已删除');
 * });
 */
export const apiForumDeleteComment = (cid, success, failure) => {
    get(`api/forum/delete-comment?cid=${cid}`, success, failure);
};

// ========== 收藏相关 ==========

/**
 * 获取收藏列表
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumCollects((data) => {
 *   console.log('收藏列表:', data);
 * });
 */
export const apiForumCollects = (success, failure) => {
    get('api/forum/collects', success, failure);
};

/**
 * 收藏/取消收藏话题
 * @param {number} tid - 话题ID
 * @param {boolean} state - 收藏状态 (true-收藏, false-取消)
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumInteract(123, false, () => {
 *   ElMessage.success('已取消收藏');
 * });
 */
export const apiForumInteract = (tid, state, success, failure) => {
    get(`api/forum/interact?tid=${tid}&type=collect&state=${state}`, success, failure);
};

// ========== 天气相关 ==========

/**
 * 获取天气信息
 * @param {number} latitude - 纬度
 * @param {number} longitude - 经度
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiForumWeather(39.9042, 116.4074, (data) => {
 *   console.log('天气信息:', data);
 * });
 */
export const apiForumWeather = (latitude, longitude, success, failure) => {
    post(`/api/forum/weather?latitude=${latitude}&longitude=${longitude}`, {}, success, failure);
};

// ========== 通知相关 ==========

/**
 * 获取通知列表
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiNotificationList((data) => {
 *   console.log('通知列表:', data);
 * });
 */
export const apiNotificationList = (success, failure) => {
    get('api/notification/list', success, failure);
};

/**
 * 删除单个通知
 * @param {number} id - 通知ID
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiNotificationDelete(123, () => {
 *   ElMessage.success('通知已删除');
 * });
 */
export const apiNotificationDelete = (id, success, failure) => {
    get(`api/notification/delete?id=${id}`, success, failure);
};

/**
 * 删除所有通知
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @example
 * apiNotificationDeleteAll(() => {
 *   ElMessage.success('所有通知已清空');
 * });
 */
export const apiNotificationDeleteAll = (success, failure) => {
    get('api/notification/delete-all', success, failure);
};

// ========== 后台相关 ==========

export const apiForumTopicAllList = (page, size, keyWords = null, success) => {
    get(`api/admin/forum/list?page=${page}&size=${size}&keyWord=${keyWords}`, success)
}

export const apiForumTopicDelete = (tid, success) => {
    get(`api/admin/forum/delete?id=${tid}`, success)
}

export const apiForumTopTopic = (data, success) => {
    post(`api/admin/forum/top`, data, success)
}

export const apiForumLockTopic = (data, success) => {
    post(`api/admin/forum/lock`, data, success)
}

export const apiForumInvisible = (data, success) => {
    post(`api/admin/forum/invisible`, data, success)
}

export const apiForumProhibitedList = (success) =>{
    get('api/admin/forum/prohibited-list', success)
}

export const apiForumProhibitedListSave = (data, success) => {
    post('api/admin/forum/save-prohibited', data, success)
}

export const apiForumUserTopicList = (success) => {
    get('api/forum/user-topic', success)
}

export const apiForumUserTopicDelete = (tid, success) => {
    get(`api/forum/delete-topic?tid=${tid}`,  success)
}