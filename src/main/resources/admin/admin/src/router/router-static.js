import Vue from 'vue';
//配置路由
import VueRouter from 'vue-router'
import storage from '@/utils/storage'

Vue.use(VueRouter);
//1.创建组件
import Index from '@/views/index'
import Home from '@/views/home'
import Login from '@/views/login'
import NotFound from '@/views/404'
import UpdatePassword from '@/views/update-password'
import pay from '@/views/pay'
import register from '@/views/register'
import center from '@/views/center'
import applicationHistory from '@/views/application-history'
import userInterviews from '@/views/user-interviews'
import adminexam from '@/views/modules/shijuanliebiao/exam'
import news from '@/views/modules/news/list'
import zhaopinxinxi from '@/views/modules/zhaopinxinxi/list'
import qiyexinxi from '@/views/modules/qiyexinxi/list'
import qiuzhizhexinxi from '@/views/modules/qiuzhizhexinxi/list'
import yonghu from '@/views/modules/yonghu/list'
import peizhiguanli from '@/views/modules/peizhiguanli/list'
import gangweifenlei from '@/views/modules/gangweifenlei/list'
import youqinglianjie from '@/views/modules/youqinglianjie/list'
import storeup from '@/views/modules/storeup/list'
import xuelixinxi from '@/views/modules/xuelixinxi/list'
import yingpinxinxi from '@/views/modules/yingpinxinxi/list'
import users from '@/views/modules/users/list'
import jobintention from '@/views/modules/jobintention/list'
import interviewschedule from '@/views/modules/interviewschedule/list'

//2.配置路由   注意：名字
const routes = [
    {
        path: '/index', name: 'index', component: Index, children: [{
            // 这里不设置值，是把main作为默认页面
            path: '/',
            name: 'home',
            component: Home
        }, {
            path: '/updatePassword',
            name: 'updatePassword',
            component: UpdatePassword
        }, {
            path: '/pay',
            name: 'pay',
            component: pay
        }, {
            path: '/center',
            name: 'center',
            component: center
        }, {
            path: '/application-history',
            name: 'application-history',
            component: applicationHistory
        }, {
            path: '/user-interviews',
            name: 'user-interviews',
            component: userInterviews
        }
            , {
                path: '/news',
                name: 'news',
                component: news
            }
            , {
                path: '/job_postings',
                name: 'job_postings',
                component: zhaopinxinxi
            }
            , {
                path: '/companies',
                name: 'companies',
                component: qiyexinxi
            }
            , {
                path: '/job_seekers',
                name: 'job_seekers',
                component: qiuzhizhexinxi
            }
            , {
                path: '/yonghu',
                name: 'yonghu',
                component: yonghu
            }
            , {
                path: '/peizhiguanli',
                name: 'peizhiguanli',
                component: peizhiguanli
            }
            , {
                path: '/job_categories',
                name: 'job_categories',
                component: gangweifenlei
            }
            , {
                path: '/friendly_links',
                name: 'friendly_links',
                component: youqinglianjie
            }
            , {
                path: '/storeup',
                name: 'storeup',
                component: storeup
            }
            , {
                path: '/education_info',
                name: 'education_info',
                component: xuelixinxi
            }
            , {
                path: '/applications',
                name: 'applications',
                component: yingpinxinxi
            }
            , {
                path: '/users',
                name: 'users',
                component: users
            }
            , {
                path: '/job_intentions',
                name: 'job_intentions',
                component: jobintention
            }
            , {
                path: '/interview_schedules',
                name: 'interview_schedules',
                component: interviewschedule
            }
        ]
    },
    {path: '/adminexam', name: 'adminexam', component: adminexam},
    {path: '/login', name: 'login', component: Login},
    {path: '/register', name: 'register', component: register},
    {path: '/', redirect: '/index/'},      /*默认跳转路由*/
    {path: '*', component: NotFound}
]
//3.实例化VueRouter  注意：名字
const router = new VueRouter({
    mode: 'hash',   /*hash模式改为history*/
    routes // （缩写）相当于 routes: routes
})

// 路由守卫 - 自动登录检测
router.beforeEach((to, from, next) => {
    // 兼容前台和后台登录：前台使用原生localStorage，后台使用storage（会JSON.stringify）
    // 先尝试用storage.get读取，如果失败则用原生localStorage读取
    let token = storage.get('Token') || localStorage.getItem('Token');
    let role = storage.get('role') || localStorage.getItem('role');
    let sessionTable = storage.get('sessionTable') || localStorage.getItem('sessionTable');
    let adminName = storage.get('adminName') || localStorage.getItem('adminName');
    
    // 详细调试信息
    console.log('路由守卫 - 读取登录信息:', {
        to: to.path,
        token: token ? '存在' : '不存在',
        tokenValue: token,
        tokenType: typeof token,
        tokenLength: token ? token.length : 0,
        role,
        sessionTable,
        adminName
    });
    
    // 如果要去登录页
    if (to.path === '/login') {
        // 如果已经登录，阻止访问登录页，跳转到首页
        if (token && sessionTable && adminName) {
            console.log('已登录，跳转到首页');
            next({ path: '/index/' });
            return;
        }
        // 未登录，允许访问登录页
        console.log('未登录，允许访问登录页');
        next();
        return;
    }
    
    // 如果要去注册页，直接放行
    if (to.path === '/register') {
        next();
        return;
    }
    
    // 如果要去其他需要登录的页面，检查是否有Token
    if (!token) {
        // 没有Token，且当前不在登录页，才跳转到登录页（防止无限循环）
        console.log('无Token，跳转到登录页');
        if (to.path !== '/login') {
            next({ path: '/login' });
            return;
        }
    }
    
    // 有Token，或者已经在登录页，允许访问
    console.log('有Token，允许访问');
    next();
});

export default router;

