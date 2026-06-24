import {createRouter, createWebHistory} from "vue-router"
import {isRoleAdmin, isUnauthorized} from "@/net/index.js";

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
                    component: () => import('@/views/welcome/LoginPage.vue')
                },
                {
                    path: 'register',
                    name: 'welcome-register',
                    component: () => import('@/views/welcome/RegisterPage.vue')
                },
                {
                    path: 'reset-password',
                    name: 'welcome-reset-password',
                    component: () => import('@/views/welcome/ResetPage.vue')
                }
            ]
        },
        {
            path: '/index',
            name: 'index',
            component: () => import('@/views/IndexViewPage.vue'),
            children: [
                {
                    path: '',
                    name: 'topic',
                    component: () => import('@/views/forum/Forum.vue'),
                    children: [
                        {
                            path: '',
                            name: 'topic-list',
                            component: () => import('@/views/forum/TopicList.vue')
                        },
                        {
                            path: 'topic-detail/:tid',
                            name: 'topic-detail',
                            component: () => import('@/views/forum/TopicDetails.vue')
                        },
                    ]
                },
                {
                    path: 'user-settings',
                    name: 'user-settings',
                    component: () => import('@/views/settings/UserSetting.vue')
                },
                {
                    path: 'privacy-settings',
                    name: 'privacy-settings',
                    component: () => import('@/views/settings/privacySetting.vue')
                },
                {
                    path: 'bt-manage',
                    name: 'bt-manage',
                    component: () => import('@/views/download/BTManage.vue')
                }
            ]
        },
        {
            path: '/admin',
            name: 'admin',
            component: () => import("@/views/AdminView.vue"),
            children: [
                {
                    path: '',
                    name: 'admin-welcome',
                    component: () => import('@/views/admin/WelcomeAdmin.vue')
                },
                {
                    path: 'forum',
                    name: 'admin-forum',
                    component: () => import('@/views/admin/ForumAdmin.vue')
                },
                {
                    path: 'user',
                    name: 'admin-user',
                    component: () => import('@/views/admin/UserAdmin.vue')
                },
            ]
        }
    ]
});

router.beforeEach((to, from, next) => {
    const isAuthenticated = isUnauthorized(), admin = isRoleAdmin()
    if (to.name.startsWith('welcome') && !isAuthenticated) {
        next('/index')
    } else if (to.fullPath.startsWith('/admin') && !admin) {
        next('/index')
    } else if(to.fullPath.startsWith('/index') && isAuthenticated){
        next('/')
    }else {
        next()
    }
})
export default router;