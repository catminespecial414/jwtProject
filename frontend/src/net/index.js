/**
 * HTTP 请求封装模块
 * @module net/index
 * @description 统一处理 axios 请求、Token 管理、登录/登出等基础网络功能
 */
import axios from "axios"
import {ElMessage} from 'element-plus'

// ========== 常量定义 ==========
const AUTH_ITEM_NAME = 'access_token'  // localStorage/sessionStorage 中存储 Token 的键名

// ========== 默认回调函数 ==========
const defaultFailure = (message, code, url) => {
    ElMessage.warning(message)
}
const defaultError = (err) => {
    ElMessage.warning('网络请求发生错误！')
}

// ========== Token 管理 ==========

/**
 * 从存储中获取 Access Token
 * @returns {Object|null} Token 对象，包含 token、expire、role；无 Token 或已过期返回 null
 */
function takeAccessToken() {
    const tokenStr = localStorage.getItem(AUTH_ITEM_NAME) || sessionStorage.getItem(AUTH_ITEM_NAME)
    if (!tokenStr) {
        return null
    }
    const authObj = JSON.parse(tokenStr)
    // 检查 Token 是否过期
    if (authObj.expire <= new Date().getTime()) {
        deleteAccessToken()
        ElMessage.info('登录已过期，请重新登录！')
        return null
    }
    return authObj
}

/**
 * 生成 Authorization 请求头
 * @returns {Object} 包含 Bearer Token 的请求头
 */
export function accessHeader() {
    const token = takeAccessToken()?.token
    return token ? {'Authorization': `Bearer ${token}`} : {}
}

/**
 * 检查用户是否未登录（无有效 Token）
 * @returns {boolean} true 表示未登录
 */
export function isUnauthorized() {
    return !takeAccessToken()?.token
}

/**
 * 删除本地存储的 Token
 */
function deleteAccessToken() {
    localStorage.removeItem(AUTH_ITEM_NAME)
    sessionStorage.removeItem(AUTH_ITEM_NAME)
}

/**
 * 存储 Access Token
 * @param {string} token - JWT Token
 * @param {boolean} remember - 是否记住登录（影响存储位置）
 * @param {number} expire - 过期时间戳
 * @param {string} role - 用户角色
 */
function storeAccessToken(token, remember, expire, role) {
    const authObj = {token, expire, role}
    const tokenStr = JSON.stringify(authObj)
    if (remember) {
        // 记住登录：同时存储到 localStorage 和 sessionStorage
        localStorage.setItem(AUTH_ITEM_NAME, tokenStr)
    }
    sessionStorage.setItem(AUTH_ITEM_NAME, tokenStr)
}

// ========== HTTP 请求方法 ==========

/**
 * POST 请求
 * @param {string} url - 请求 URL
 * @param {Object} header - 请求头
 * @param {Object} data - 请求数据
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @param {Function} [error] - 错误回调
 */
function internalPost(url, header, data, success, failure = defaultFailure, error) {
    axios.post(url, data, {headers: header}).then(({data}) => {
        if (data.code === 200) {
            success(data.data)
        } else if (data.code === 401){
            failure((data.message ? data.message : '登录已过期，请重新登录！'))
            deleteAccessToken()
        }
        else {
            ElMessage.warning(data.message)
            failure(data.message, data.code, url)
        }
    }).catch(err => {
        ElMessage.warning('网络错误: ' + err.message)
        if (error) error(err)
    })
}

/**
 * GET 请求
 * @param {string} url - 请求 URL
 * @param {Object} header - 请求头
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @param {Function} [error] - 错误回调
 */
function internalGet(url, header, success, failure, error) {
    axios.get(url, {headers: header})
        .then(({data}) => {
            if (data.code === 200) {
                success(data.data)
            } else {
                failure(data.message, data.code, url)
            }
        })
        .catch(err => {
            error && error(err)
        })
}

// ========== 导出公开方法 ==========

/**
 * GET 请求（自动携带 Token）
 * @param {string} url - 请求 URL
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 * @param {Function} [error] - 错误回调
 */
export function get(url, success, failure, error) {
    internalGet(url, accessHeader(), success, failure = defaultFailure, error)
}

/**
 * POST 请求（自动携带 Token）
 * @param {string} url - 请求 URL
 * @param {Object} data - 请求数据
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 */
export function post(url, data, success, failure = defaultFailure) {
    internalPost(url, accessHeader(), data, success, failure)
}

export function fetchPost(url, data) {
    return fetch(axios.defaults.baseURL + url, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${takeAccessToken()?.token}`
        },
        body: JSON.stringify(data),
    })
}

/**
 * 用户登录
 * @param {string} username - 用户名
 * @param {string} password - 密码
 * @param {boolean} remember - 是否记住登录
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 */
export function login(username, password, remember, success, failure = defaultFailure) {
    internalPost('/api/auth/login',
        {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        {
            username,
            password,
        }, (data) => {
            storeAccessToken(data.token, remember, data.expire, data.role)
            ElMessage.success('登录成功！')
            success(data)
        }, failure)
}

/**
 * 用户登出
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 */
export function logout(success, failure = defaultFailure) {
    get('/api/auth/logout', () => {
        deleteAccessToken()
        ElMessage.success('已退出登录！')
        success()
    }, failure)
}

/**
 * 检查是否为管理员角色
 * @returns {boolean} true 表示是管理员
 */
export function isRoleAdmin() {
    return takeAccessToken()?.role === 'admin'
}
