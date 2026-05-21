import {defineStore} from 'pinia'

export const useStore = defineStore('general', {
    state: () => ({
        user: {
            username: '',
            email: '',
            role: '',
            registerDate: null
        }
    }),

    actions: {
        setUser(user) {
            this.user.username = user.username
            this.user.email = user.email
            this.user.role = user.role
            this.user.registerDate = user.registerDate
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