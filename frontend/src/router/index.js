/**
 * 路由配置文件
 * @module router/index
 */
import {createRouter, createWebHistory} from "vue-router"
import {isRoleAdmin, isUnauthorized} from "@/net/index.js";

// 创建路由实例，配置HTML5 History模式
const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        // ========== 欢迎页路由 (未登录用户) ==========
        {
            path: '/',
            name: 'welcome',
            component: () => import('@/views/WelcomeView.vue'),
            children: [
                {
                    path: '',
                    name: 'welcome-login',
                    component: () => import('@/views/welcome/LoginPage.vue'),
                    meta: { title: '登录' }
                },
                {
                    path: 'register',
                    name: 'welcome-register',
                    component: () => import('@/views/welcome/RegisterPage.vue'),
                    meta: { title: '注册' }
                },
                {
                    path: 'reset-password',
                    name: 'welcome-reset-password',
                    component: () => import('@/views/welcome/ResetPage.vue'),
                    meta: { title: '重置密码' }
                }
            ]
        },

        // ========== 主页面路由 (已登录用户) ==========
        {
            path: '/index',
            name: 'index',
            component: () => import('@/views/IndexViewPage.vue'),
            children: [
                {
                    path: '',
                    name: 'topic',
                    redirect: { name: 'topic-list' },
                    component: () => import('@/views/forum/Forum.vue'),
                    children: [
                        {
                            path: '',
                            name: 'topic-list',
                            component: () => import('@/views/forum/TopicList.vue'),
                            meta: { title: '话题列表', keepAlive: true }
                        },
                        {
                            path: 'topic-detail/:tid',
                            name: 'topic-detail',
                            component: () => import('@/views/forum/TopicDetails.vue'),
                            meta: { title: '话题详情' }
                        },
                    ]
                },
                {
                    path: 'user-settings',
                    name: 'user-settings',
                    component: () => import('@/views/settings/UserSetting.vue'),
                    meta: { title: '用户设置', requiresAuth: true }
                },
                {
                    path: 'privacy-settings',
                    name: 'privacy-settings',
                    component: () => import('@/views/settings/privacySetting.vue'),
                    meta: { title: '隐私设置', requiresAuth: true }
                },
                {
                    path: 'forum-settings',
                    name: 'forum-settings',
                    component: () => import('@/views/settings/ForumSetting.vue'),
                    meta: { title: '论坛设置', requiresAuth: true }

                },
                {
                    path: 'bt-manage',
                    name: 'bt-manage',
                    component: () => import('@/views/download/BTManage.vue'),
                    meta: { title: 'BT管理', requiresAuth: true }
                },

                // ===== 仪表盘 =====
                {
                    path: 'dashboard',
                    name: 'dashboard',
                    component: () => import('@/views/dashboard/Dashboard.vue')
                },

                // ===== 下载中心 =====
                {
                    path: 'magnet',
                    name: 'magnet',
                    component: () => import('@/views/download/MagnetPage.vue')
                },
                {
                    path: 'history',
                    name: 'history',
                    component: () => import('@/views/download/DownloadHistory.vue')
                },
                {
                    path: 'seed',
                    name: 'seed',
                    component: () => import('@/views/download/SeedTask.vue')
                },
                {
                    path: 'upload',
                    name: 'upload',
                    component: () => import('@/views/download/FileUpload.vue')
                },
                {
                    path: 'localsend',
                    name: 'localsend',
                    component: () => import('@/views/download/LocalSend.vue')
                },

                // ===== 媒体中心 =====
                {
                    path: 'video',
                    name: 'video',
                    component: () => import('@/views/media/VideoOnline.vue')
                },
                {
                    path: 'video-local',
                    name: 'video-local',
                    component: () => import('@/views/media/VideoLocal.vue')
                },
                {
                    path: 'music',
                    name: 'music',
                    component: () => import('@/views/media/MusicPlayer.vue')
                },
                {
                    path: 'playlist',
                    name: 'playlist',
                    component: () => import('@/views/media/Playlist.vue')
                },
                {
                    path: 'history-music',
                    name: 'history-music',
                    component: () => import('@/views/media/HistoryMusic.vue')
                },

                // ===== 图片中心 =====
                {
                    path: 'image-local',
                    name: 'image-local',
                    component: () => import('@/views/image/ImageLocal.vue')
                },
                {
                    path: 'image-online',
                    name: 'image-online',
                    component: () => import('@/views/image/ImageOnline.vue')
                },
                {
                    path: 'album',
                    name: 'album',
                    component: () => import('@/views/image/Album.vue')
                },
                {
                    path: 'favorite-image',
                    name: 'favorite-image',
                    component: () => import('@/views/image/FavoriteImage.vue')
                },

                // ===== 文件管理 =====
                {
                    path: 'local-file',
                    name: 'local-file',
                    component: () => import('@/views/file/LocalFile.vue')
                },
                {
                    path: 'online-file',
                    name: 'online-file',
                    component: () => import('@/views/file/OnlineFile.vue')
                },
                {
                    path: 'webdav',
                    name: 'webdav',
                    component: () => import('@/views/file/WebDAV.vue')
                },
                {
                    path: 'ftp',
                    name: 'ftp',
                    component: () => import('@/views/file/FTP.vue')
                },
                {
                    path: 'trash',
                    name: 'trash',
                    component: () => import('@/views/file/Trash.vue')
                },

                // ===== Markdown笔记 =====
                {
                    path: 'note-all',
                    name: 'note-all',
                    component: () => import('@/views/note/NoteAll.vue')
                },
                {
                    path: 'note-recent',
                    name: 'note-recent',
                    component: () => import('@/views/note/NoteRecent.vue')
                },
                {
                    path: 'template',
                    name: 'template',
                    component: () => import('@/views/note/Template.vue')
                },
                {
                    path: 'knowledge',
                    name: 'knowledge',
                    component: () => import('@/views/note/Knowledge.vue')
                },
                {
                    path: 'tag',
                    name: 'tag',
                    component: () => import('@/views/note/Tag.vue')
                },

                // ===== 设置 =====
                {
                    path: 'download-setting',
                    name: 'download-setting',
                    component: () => import('@/views/settings/DownloadSetting.vue')
                },
                {
                    path: 'storage',
                    name: 'storage',
                    component: () => import('@/views/settings/StorageSetting.vue')
                },
                {
                    path: 'system',
                    name: 'system',
                    component: () => import('@/views/settings/SystemSetting.vue')
                }
            ]
        },

        // ========== 管理后台路由 (仅管理员) ==========
        {
            path: '/admin',
            name: 'admin',
            component: () => import("@/views/AdminView.vue"),
            meta: { requiresAuth: true, requiresAdmin: true },
            children: [
                {
                    path: '',
                    name: 'admin-welcome',
                    component: () => import('@/views/admin/WelcomeAdmin.vue'),
                    meta: { title: '管理后台' }
                },
                {
                    path: 'forum',
                    name: 'admin-forum',
                    component: () => import('@/views/admin/ForumAdmin.vue'),
                    meta: { title: '论坛管理' }
                },
                {
                    path: 'user',
                    name: 'admin-user',
                    component: () => import('@/views/admin/UserAdmin.vue'),
                    meta: { title: '用户管理' }
                },
                {
                    path: 'email',
                    name: 'admin-email',
                    meta: { title: '邮件管理' },
                    component: () => import('@/views/admin/EmailAdmin.vue')
                },
            ]
        }
    ]
})

/**
 * 路由守卫 - 权限控制
 * - 未登录用户只能访问欢迎页（登录、注册、重置密码）
 * - 已登录用户访问欢迎页时重定向到首页
 * - 未登录用户访问需要登录的页面时重定向到登录页
 * - 非管理员访问管理后台时重定向到主页面
 */
router.beforeEach((to, from) => {
    // isAuthenticated: true 表示已登录，false 表示未登录
    const isAuthenticated = !isUnauthorized()
    const isAdmin = isRoleAdmin()

    // 已登录用户访问欢迎页（登录/注册/重置密码） -> 重定向到首页
    if (to.name?.startsWith('welcome') && isAuthenticated) {
        return '/index'
    }

    // 未登录用户访问需要登录的页面 -> 重定向到登录页
    if (!isAuthenticated && (to.meta.requiresAuth || to.fullPath.startsWith('/index'))) {
        return '/'
    }

    // 访问管理后台但非管理员 -> 重定向到主页面
    if (to.fullPath.startsWith('/admin') && !isAdmin) {
        return '/index'
    }

    // 其他情况允许访问
    return true
})

export default router
