// src/plugins/axios.js
import axios from 'axios';
import store from '@/store';
import router from '@/router';
import { ElMessage } from 'element-plus';

// 不需要触发 401 自动登出的接口路径（这些接口自己处理错误提示）
const EXCLUDE_PATHS = ['/login', '/register', '/sendVerificationCode'];

const isExcluded = (url) => {
    if (!url) return false;
    return EXCLUDE_PATHS.some(path => url.includes(path));
};

// 请求拦截器

/**
在每个请求发送前，检查 Vuex store 中是否存在认证 token
如果 token 存在，自动将其添加到请求头的 Authorization 字段中，使用 "Bearer" 方案
这样用户登录后，所有的 API 请求都会自动携带 JWT token，不需要在每个请求中手动添加
**/
axios.interceptors.request.use(
    config => {
        const token = store.state.auth.token;
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 响应拦截器

/**
 监听所有响应错误
 特别检查 401（未授权）错误，这通常表示 token 已过期或无效
 使用 _retry 标记确保错误处理逻辑只执行一次，避免循环
 当遇到 401 错误时（排除登录/注册等接口）：
 - 弹出提醒告知用户会话已过期
 - 调用 store 中的 logout 方法清除用户会话信息
 - 将用户重定向到登录页面，并携带 expired 参数用于登录页展示提示
 **/
axios.interceptors.response.use(
    response => response,
    error => {
        const originalRequest = error.config;
        const status = error.response?.status;
        const message = error.response?.data?.message || '';

        // 只处理一次，避免无限循环
        if (!originalRequest._retry) {
            // 401 未授权（排除登录/注册等接口，这些接口自己处理错误提示）
            if (status === 401 && !isExcluded(originalRequest.url)) {
                originalRequest._retry = true;
                ElMessage.warning(message || 'Session expired, please login again.');
                store.dispatch('logout').then(() => {
                    router.push({
                        name: 'Login',
                        query: {
                            expired: '1',
                            redirect: router.currentRoute.value.fullPath
                        }
                    });
                });
            }
            // 400 且提示“用户不存在”时，认为是会话失效，登出跳转
            else if (status === 400 && message.includes('User not found')) {
                originalRequest._retry = true;
                ElMessage.warning('Session invalid, please login again.');
                store.dispatch('logout').then(() => {
                    router.push({
                        name: 'Login',
                        query: {
                            expired: '1',
                            redirect: router.currentRoute.value.fullPath
                        }
                    });
                });
            }
        }

        return Promise.reject(error);
    }
);

export default axios;

