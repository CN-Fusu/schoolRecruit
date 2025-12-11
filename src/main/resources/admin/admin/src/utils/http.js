import axios from 'axios'
import router from '@/router/router-static'
import storage from '@/utils/storage'

const http = axios.create({
    timeout: 1000 * 86400,
    withCredentials: true,
    baseURL: '/springbootjlvpC',
    headers: {
        'Content-Type': 'application/json; charset=utf-8'
    }
})
// 请求拦截
http.interceptors.request.use(config => {
    config.headers['Token'] = storage.get('Token') // 请求头带上token
    return config
}, error => {
    return Promise.reject(error)
})
// 响应拦截
http.interceptors.response.use(response => {
    if (response.data && response.data.code === 401) { // 401, token失效
        router.push({ name: 'login' })
    }
    return response
}, error => {
    // 处理HTTP状态码401
    if (error.response && error.response.status === 401) {
        // 清除可能存在的无效token
        storage.remove('Token')
        storage.remove('role')
        storage.remove('sessionTable')
        storage.remove('adminName')
        // 跳转到登录页面
        router.push({ name: 'login' })
        // 不要继续抛出错误，避免显示JSON错误信息
        return Promise.resolve({ data: { code: 401, msg: '请先登录' } })
    }
    return Promise.reject(error)
})
export default http