import {defineStore} from 'pinia'
import axios from "axios";
import limao from '@/assets/limao.png'

export const useStore = defineStore('general', {
    state: () => ({
        user: {
            username: '',
            email: '',
            role: '',
            avatar: null,
            registerDate: null,
            defaultAvatar: limao
        }
    }),

    actions: {
        setUser(user) {
            this.user.username = user.username
            this.user.email = user.email
            this.user.role = user.role
            this.user.registerDate = user.registerDate
            this.user.avatar = user.avatar
        },
        clearUser(user) {
            this.user = {
                username: '',
                email: '',
                role: '',
                registerTime: null
            }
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