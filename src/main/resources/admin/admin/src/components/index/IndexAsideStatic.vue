<template>
    <el-aside class="index-aside" width="200px">
        <div class="index-aside-inner">
            <div v-for="item in menuList" v-bind:key="item.roleName">
                <el-menu
                        :default-active="activeIndex"
                        v-if="role==item.roleName"
                >
                    <el-menu-item @click="menuHandler('home')" index="0">首页</el-menu-item>
                    <el-submenu
                            :index="1+''"
                    >
                        <template slot="title">
                            <span>个人中心</span>
                        </template>
                        <el-menu-item
                                @click="menuHandler('updatePassword')"
                                :index="1-1"
                        >修改密码
                        </el-menu-item>
                        <el-menu-item
                                @click="menuHandler('center')"
                                :index="1-2"
                        >个人信息
                        </el-menu-item>
                    </el-submenu>
                    <el-submenu
                            v-for=" (menu,index) in item.backMenu"
                            v-bind:key="menu.menu"
                            :index="index+2+''"
                    >
                        <template slot="title">
                            <span>{{menu.menu}}</span>
                        </template>
                        <el-menu-item
                                v-for=" (child,sort) in menu.child"
                                v-bind:key="sort"
                                @click="menuHandler(child.tableName)"
                                :index="(index+2)+'-'+sort"
                        >{{child.menu}}
                        </el-menu-item>
                    </el-submenu>
                </el-menu>
            </div>
        </div>
    </el-aside>
</template>
<script>
    import menu from "@/utils/menu";

    export default {
        data() {
            return {
                menuList: [],
                dynamicMenuRoutes: [],
                role: "",
                activeIndex: "0"
            };
        },
        mounted() {
            let menus = menu.list();
            this.menuList = menus;
            this.role = this.$storage.get("role");
            this.updateActiveIndex();
        },
        watch: {
            '$route'() {
                this.updateActiveIndex();
            }
        },
        methods: {
            menuHandler(name) {
                // 避免重复导航到当前页面
                if (this.$route.name !== name) {
                    this.$router.push({name: name});
                }
            },
            updateActiveIndex() {
                const currentRouteName = this.$route.name;
                
                // 首页 - 检查多种可能的路由名称和路径
                if (currentRouteName === 'home' || this.$route.path === '/' || this.$route.path === '/index/') {
                    this.activeIndex = "0";
                    // 强制更新菜单组件
                    this.$nextTick(() => {
                        this.$forceUpdate();
                    });
                    return;
                }
                
                // 个人中心相关
                if (currentRouteName === 'updatePassword') {
                    this.activeIndex = "1-1";
                    return;
                }
                if (currentRouteName === 'center') {
                    this.activeIndex = "1-2";
                    return;
                }
                
                // 查找对应的菜单项
                const roleMenu = this.menuList.find(item => item.roleName === this.role);
                if (roleMenu) {
                    for (let menuIndex = 0; menuIndex < roleMenu.backMenu.length; menuIndex++) {
                        const menu = roleMenu.backMenu[menuIndex];
                        for (let childIndex = 0; childIndex < menu.child.length; childIndex++) {
                            const child = menu.child[childIndex];
                            if (child.tableName === currentRouteName) {
                                this.activeIndex = `${menuIndex + 2}-${childIndex}`;
                                return;
                            }
                        }
                    }
                }
                
                // 默认高亮首页
                this.activeIndex = "0";
            }
        }
    };
</script>
<style lang="scss" scoped>
// 只添加高亮效果，保持原有样式
::v-deep .el-menu-item.is-active {
  background-color: #409eff !important;
  color: #fff !important;
}

::v-deep .el-submenu.is-active > .el-submenu__title {
  color: #409eff !important;
}
</style>

