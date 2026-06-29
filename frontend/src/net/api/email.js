/**
 * 邮件相关API接口
 * @module net/api/email
 */
import {get} from "@/net/index.js";

export const apiEmailRecordList = (success) => {
    get("api/admin/email/list", success)
}