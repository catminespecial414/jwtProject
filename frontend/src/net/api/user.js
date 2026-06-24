import {get, post} from "@/net/index.js";
import {useStore} from "@/store/index.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

export const apiUserInfo = (loadingRef ) => {
    loadingRef.value = true
    const store = useStore()
    get('api/user/info', (data) => {
        loadingRef.value = false
        store.setUser?.(data)
    })
}

export const apiAuthRegister = (data) =>{
    post('/api/auth/register', {...data})
}

export const apiAuthAskCode = (form, coldTime, type='register') => {
    coldTime.value = 30
    const coldTimeInterval = setInterval(() => {
        coldTime.value -= 1; // 每秒递减
        if (coldTime.value === 0) {
            clearInterval(coldTimeInterval); // 倒计时结束，清除定时器
        }
    }, 1000);
    get(
        '/api/auth/ask-code?email=' + form.email + '&type=' + type,
        () => {
            ElMessage.success("验证码已发送,请查收!");
        },
        (msg) => {
            ElMessage.error("发送验证码失败，请稍后再试！" + msg);
            coldTime.value = 0; // 失败时重置倒计时
            clearInterval(coldTimeInterval);
        }
    );
}

export const apiAuthResetConfirm = (data, activeRef) => {
    post('/api/auth/reset-confirm', data, () => activeRef.value++)
}

export const apiAuthResetPassword = (data) => {
    post('/api/auth/reset-password', data)
    router.push("/").then()
}

export const apiAuthUserPrivacy = (success) => {
    get("api/user/privacy", success)
}

export const apiAuthUerPrivacySave = (data, loadingRef) => {
    loadingRef.value = true
    post('api/user/save-privacy', data, () =>{
        ElMessage.success("修改成功")
        loadingRef.value = false
    })
}

export const apiUserChangePassword = (form, success) => {
    post('api/user/change-password', data, success)
}

export const apiUserDetails = (success) => {
    get('api/user/get-details', success)
}

export const apiUserDetailsSave = (data, success, failure) => {
    post("api/user/save-details", data, success,  failure)
}

export const apiUserEmailChange = (data, success) => {
    post("api/user/modify-email", data, success)
}

export const apiUserList = (page, size, success) => {
    get(`api/admin/user-list?page=${page}&size=${size}`, success)
}

export const apiUserDetailTotal = (id, success) => {
    get(`/api/admin/detail?id=${id}`, success)
}

export const apiUserDataSave = (data, success) => {
    post('/api/admin/save-user', data, success)
}
