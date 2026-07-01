/**
 * BT下载管理相关API接口
 * @module net/api/bt
 */
import { get, post } from "@/net/index.js";
import { ElMessage } from "element-plus";

/**
 * 获取BT种子列表
 * @param {Function} success - 成功回调函数，参数为种子列表数据
 * @param {Function} [failure] - 失败回调函数
 * @param {Function} [error] - 错误回调函数
 * @returns {void}
 * @example
 * apiBtList((data) => {
 *   console.log('种子列表:', data);
 * });
 */
export const apiBtList = (success, failure, error) => {
  get("/api/bt/list", success, failure, error);
};

/**
 * 添加BT种子
 * @param {Object} data - 种子数据
 * @param {string} data.name - 种子名称
 * @param {string} data.magnetUri - 磁力链接
 * @param {Function} success - 成功回调函数
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtAdd({ name: '电影', magnetUri: 'magnet:?xt=...' }, () => {
 *   ElMessage.success('添加成功');
 * });
 */
export const apiBtAdd = (data, success, failure) => {
  post("/api/bt/add", data, success, failure);
};

/**
 * 删除BT种子
 * @param {string} hash - 种子的唯一哈希值
 * @param {Function} success - 成功回调函数
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtDelete('abc123', () => {
 *   ElMessage.success('删除成功');
 * });
 */
export const apiBtDelete = (hash, success, failure) => {
  post(`/api/bt/delete/${hash}`, {}, success, failure);
};

/**
 * 暂停BT种子下载
 * @param {string} hash - 种子的唯一哈希值
 * @param {Function} success - 成功回调函数
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtPause('abc123', () => {
 *   ElMessage.success('已暂停');
 * });
 */
export const apiBtPause = (hash, success, failure) => {
  post(`/api/bt/pause/${hash}`, {}, success, failure);
};

/**
 * 恢复BT种子下载
 * @param {string} hash - 种子的唯一哈希值
 * @param {Function} success - 成功回调函数
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtResume('abc123', () => {
 *   ElMessage.success('已恢复');
 * });
 */
export const apiBtResume = (hash, success, failure) => {
  post(`/api/bt/resume/${hash}`, {}, success, failure);
};

/**
 * 搜索BT种子
 * @param {string} keyword - 搜索关键词
 * @param {Function} success - 成功回调函数，参数为搜索结果
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtSearch('电影', (data) => {
 *   console.log('搜索结果:', data);
 * });
 */
export const apiBtSearch = (keyword, success, failure) => {
  get(`/api/bt/search?keyword=${encodeURIComponent(keyword)}`, success, failure);
};

/**
 * 批量删除BT种子
 * @param {string[]} hashes - 种子哈希值数组
 * @param {Function} success - 成功回调函数
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtBatchDelete(['abc123', 'def456'], () => {
 *   ElMessage.success('批量删除成功');
 * });
 */
export const apiBtBatchDelete = (hashes, success, failure) => {
  post("/api/bt/batch-delete", { hashes }, success, failure);
};

/**
 * 批量暂停BT种子
 * @param {string[]} hashes - 种子哈希值数组
 * @param {Function} success - 成功回调函数
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtBatchPause(['abc123', 'def456'], () => {
 *   ElMessage.success('批量暂停成功');
 * });
 */
export const apiBtBatchPause = (hashes, success, failure) => {
  post("/api/bt/batch-pause", { hashes }, success, failure);
};

/**
 * 批量恢复BT种子
 * @param {string[]} hashes - 种子哈希值数组
 * @param {Function} success - 成功回调函数
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtBatchResume(['abc123', 'def456'], () => {
 *   ElMessage.success('批量恢复成功');
 * });
 */
export const apiBtBatchResume = (hashes, success, failure) => {
  post("/api/bt/batch-resume", { hashes }, success, failure);
};

/**
 * 检查BT服务器连接状态
 * @param {Function} success - 成功回调函数，参数为连接状态(boolean)
 * @param {Function} [failure] - 失败回调函数
 * @returns {void}
 * @example
 * apiBtStatus((connected) => {
 *   console.log('BT服务器连接状态:', connected ? '已连接' : '未连接');
 * });
 */
export const apiBtStatus = (success, failure) => {
  get("/api/bt/status", success, failure);
};
