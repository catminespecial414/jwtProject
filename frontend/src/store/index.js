/**
 * 全局状态管理 (Pinia Store)
 * @module store
 */
import {defineStore} from 'pinia'
import axios from "axios"
import limao from '@/assets/limao.png'

/**
 * 全局 Store - 管理用户、论坛等全局状态
 */
export const useStore = defineStore('general', {
    // ========== 状态定义 ==========
    state: () => ({
        // 用户信息
        user: {
            id: -1,
            username: '',
            email: '',
            role: '',
            avatar: null,
            registerDate: null,
            defaultAvatar: limao,
        },
        // 论坛相关
        forum: {
            types: []  // 论坛话题类型列表
        },
        // 文章/话题相关
        articles: {
            title: '',
            content: '',
            user: {},
            type: 0,
            time: ''
        }
    }),

    // ========== 操作方法 ==========
    actions: {
        /**
         * 设置用户信息
         * @param {Object} user - 用户数据对象
         */
        setUser(user) {
            this.user.id = user.id
            this.user.username = user.username
            this.user.email = user.email
            this.user.role = user.role
            this.user.registerDate = user.registerDate
            this.user.avatar = user.avatar
        },

        /**
         * 清除用户信息
         */
        clearUser() {
            this.user = {
                id: -1,
                username: '',
                email: '',
                role: '',
                registerTime: null
            }
        },

        /**
         * 根据类型ID获取类型标签
         * @param {number} id - 类型ID
         * @returns {string} 类型标签，未找到返回'默认'
         */
        parseIdToType(id) {
            return this.forum.types.find(item => item.id === id)?.label ?? '默认'
        },

        /**
         * 根据类型ID获取类型颜色
         * @param {number} id - 类型ID
         * @returns {string} 类型颜色，未找到返回'green'
         */
        parseIdToTypeColor(id) {
            return this.forum.types.find(item => item.id === id)?.color ?? 'green'
        },

        /**
         * 获取用户头像完整URL
         * @param {string|null} avatar - 头像路径
         * @returns {string} 完整头像URL
         */
        avatarUserUrl(avatar) {
            return avatar ? `${axios.defaults.baseURL}/image${avatar}` : limao
        }
    },

    // ========== 计算属性 ==========
    getters: {
        /**
         * 获取当前用户头像完整URL
         * @returns {string} 头像URL
         */
        avatarUrl() {
            return this.user.avatar
                ? `${axios.defaults.baseURL}/image${this.user.avatar}`
                : limao
        }
    }
})
