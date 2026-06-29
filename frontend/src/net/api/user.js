/**
 * 用户相关API接口
 * @module net/api/user
 */
import {get, post} from "@/net/index.js";
import {useStore} from "@/store/index.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

// ========== 用户信息相关 ==========

/**
 * 获取当前用户信息
 * @param {Ref<boolean>} loadingRef - 加载状态引用
 * @example
 * const loading = ref(true)
 * apiUserInfo(loading)
 */
export const apiUserInfo = (loadingRef) => {
    loadingRef.value = true
    const store = useStore()
    get('api/user/info', (data) => {
        loadingRef.value = false
        store.setUser?.(data)
    })
}

// ========== 认证相关 ==========

/**
 * 用户注册
 * @param {Object} data - 注册数据 { username, email, password, code }
 * @example
 * apiAuthRegister({ username: 'test', email: 'test@example.com', password: 'xxx', code: '1234' })
 */
export const apiAuthRegister = (data) => {
    post('/api/auth/register', {...data})
}

/**
 * 请求验证码
 * @param {Object} form - 表单数据 { email }
 * @param {Ref<number>} coldTime - 冷却时间引用
 * @param {string} [type='register'] - 验证码类型 register|reset
 * @example
 * const coldTime = ref(0)
 * apiAuthAskCode({ email: 'test@example.com' }, coldTime, 'register')
 */
export const apiAuthAskCode = (form, coldTime, type = 'register') => {
    coldTime.value = 30
    const coldTimeInterval = setInterval(() => {
        coldTime.value -= 1
        if (coldTime.value === 0) {
            clearInterval(coldTimeInterval)
        }
    }, 1000)
    get(
        `/api/auth/ask-code?email=${form.email}&type=${type}`,
        () => {
            ElMessage.success("验证码已发送，请查收！")
        },
        (msg) => {
            ElMessage.error("发送验证码失败，请稍后再试！" + msg)
            coldTime.value = 0
            clearInterval(coldTimeInterval)
        }
    )
}

/**
 * 重置密码确认
 * @param {Object} data - 确认数据 { email, code }
 * @param {Ref<number>} activeRef - 激活状态引用
 */
export const apiAuthResetConfirm = (data, activeRef) => {
    post('/api/auth/reset-confirm', data, () => activeRef.value++)
}

/**
 * 重置密码
 * @param {Object} data - 密码数据 { email, password, code }
 */
export const apiAuthResetPassword = (data) => {
    post('/api/auth/reset-password', data)
    router.push("/").then()
}

// ========== 隐私设置相关 ==========

/**
 * 获取隐私设置
 * @param {Function} success - 成功回调
 */
export const apiAuthUserPrivacy = (success) => {
    get("api/user/privacy", success)
}

/**
 * 保存隐私设置
 * @param {Object} data - 隐私数据
 * @param {Ref<boolean>} loadingRef - 加载状态引用
 */
export const apiAuthUerPrivacySave = (data, loadingRef) => {
    loadingRef.value = true
    post('api/user/save-privacy', data, () => {
        ElMessage.success("修改成功")
        loadingRef.value = false
    })
}

// ========== 用户详情相关 ==========

/**
 * 修改密码
 * @param {Object} form - 密码表单 { oldPassword, newPassword }
 * @param {Function} success - 成功回调
 */
export const apiUserChangePassword = (form, success) => {
    post('api/user/change-password', form, success)
}

/**
 * 获取用户详情
 * @param {Function} success - 成功回调
 */
export const apiUserDetails = (success) => {
    get('api/user/get-details', success)
}

/**
 * 保存用户详情
 * @param {Object} data - 详情数据
 * @param {Function} success - 成功回调
 * @param {Function} [failure] - 失败回调
 */
export const apiUserDetailsSave = (data, success, failure) => {
    post("api/user/save-details", data, success, failure)
}

/**
 * 修改邮箱
 * @param {Object} data - 邮箱数据 { email, code }
 * @param {Function} success - 成功回调
 */
export const apiUserEmailChange = (data, success) => {
    post("api/user/modify-email", data, success)
}

// ========== 管理后台相关 ==========

/**
 * 获取用户列表 (管理员)
 * @param {number} page - 页码
 * @param {number} size - 每页数量
 * @param {Function} success - 成功回调
 */
export const apiUserList = (page, size, keyword = null ,success) => {
    get(`api/admin/user-list?page=${page}&size=${size}&keyWord=${keyword}`, success)
}

/**
 * 获取用户详细信息 (管理员)
 * @param {number} id - 用户ID
 * @param {Function} success - 成功回调
 */
export const apiUserDetailTotal = (id, success) => {
    get(`/api/admin/detail?id=${id}`, success)
}

/**
 * 保存用户信息 (管理员)
 * @param {Object} data - 用户数据
 * @param {Function} success - 成功回调
 */
export const apiUserDataSave = (data, success) => {
    post('/api/admin/save-user', data, success)
}

export const apiUserModifyPassword = (data, success) => {
    post('/api/admin/change-password', data, success)
}
