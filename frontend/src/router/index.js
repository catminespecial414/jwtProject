import {createRouter, createWebHistory} from "vue-router"
import {unauthorized} from "@/net/index.js";

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            name: 'welcome',
            component: () => import('@/views/WelcomeView.vue'),
            children: [
                {
                    path: '',
                    name: 'welcome-login',
                    component: () => import('@/views/welcome/login.vue')
                }
            ]
        },
        {
            path: '/index',
            name: 'index',
            component: () => import('@/views/welcome/IndexView.vue')
        },
    ]
});

router.beforeEach((to, from, next) => {
    const isAuthenticated = unauthorized()
    if(to.name.startsWith('welcome') && !isAuthenticated){
        next('/index')
    }else if(to.fullPath.startsWith('/index') && isAuthenticated){
        next('/')
    }else {
        next()
    }
})

export default router;