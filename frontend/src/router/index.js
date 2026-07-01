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
        {
            path: '/admin',
            name: 'admin',
            component: () => import("@/views/AdminView.vue")
        }
    ]
});

router.beforeEach((to, from) => {
    const isAuthenticated = isUnauthorized(), admin = isRoleAdmin()
    if (to.name.startsWith('welcome') && !isAuthenticated) {
        return '/index'
    } else if (to.fullPath.startsWith('/admin') && !admin) {
        return '/index'
    } else if(to.fullPath.startsWith('/index') && isAuthenticated){
        return '/'
    }
})
export default router;