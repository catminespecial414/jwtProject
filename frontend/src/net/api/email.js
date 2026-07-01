/**
 * 邮件相关API接口
 * @module net/api/email
 */
import {get} from "@/net/index.js";

export const apiEmailRecordList = (page, size, success) => {
    get(`api/admin/email/list?page=${page}&size=${size}`, success)
}

export const apiEmailResend = (id, success, failure) => {
    get(`api/admin/email/resend?id=${id}`, success, failure)
}