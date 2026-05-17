import {defineStore} from 'pinia'

export const useStore = defineStore('general', {
    state: () => ({
        user: {
            username: '',
            email: '',
            role: '',
            registerTime: null
        }
    }),

    actions: {
        setUser(user) {
            this.user.username = user.username
            this.user.email = user.email
        },

        clearUser(user) {
            this.user = {
                username: '',
                email: '',
                role: '',
                registerTime: null
            }
        }
    }
})