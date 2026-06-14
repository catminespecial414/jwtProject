import {defineStore} from 'pinia'
import axios from "axios";
import limao from '@/assets/limao.png'

export const useStore = defineStore('general', {
    state: () => ({
        user: {
            id: -1,
            username: '',
            email: '',
            role: '',
            avatar: null,
            registerDate: null,
            defaultAvatar: limao,
        },
        forum: {
            types: []
        },
        articles: {
            title: '',
            content: '',
            user: {},
            type: 0,
            time: ''
        }
    }),

    actions: {
        setUser(user) {
            this.user.id = user.id;
            this.user.username = user.username
            this.user.email = user.email
            this.user.role = user.role
            this.user.registerDate = user.registerDate
            this.user.avatar = user.avatar
        },
        clearUser(user) {
            this.user = {
                id: -1,
                username: '',
                email: '',
                role: '',
                registerTime: null
            }
        },
        parseIdToType(id) {
            return this.forum.types.find(item => item.id === id)?.label ?? '默认'
        },
        parseIdToTypeColor(id) {
            return this.forum.types.find(item => item.id === id)?.color ?? 'green'
        },
        avatarUserUrl(avatar) {
            return avatar ? `${axios.defaults.baseURL}/image${avatar}` : limao
        }
    },
    getters: {
        avatarUrl() {
            return this.user.avatar
                ? `${axios.defaults.baseURL}/image${this.user.avatar}`
                : limao
        }
    }
})