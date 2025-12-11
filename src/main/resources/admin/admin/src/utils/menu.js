const menu = {
    list() {
        return [{
            "backMenu": [{
                "child": [
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "用户列表", "tableName": "yonghu"},
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "企业信息列表", "tableName": "companies"}
                ],
                "menu": "用户管理"
            }, {
                "child": [
                    {"buttons": ["查看", "修改", "删除"], "menu": "招聘信息列表", "tableName": "job_postings"},
                    {"buttons": ["查看", "删除"], "menu": "应聘信息列表", "tableName": "applications"},
                    {"buttons": ["查看", "修改", "删除"], "menu": "求职者信息列表", "tableName": "job_seekers"},
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "求职意向列表", "tableName": "job_intentions"},
                    {"buttons": ["查看", "修改", "删除"], "menu": "面试安排列表", "tableName": "interview_schedules"}
                ],
                "menu": "招聘管理"
            }, {
                "child": [
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "岗位分类列表", "tableName": "job_categories"},
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "学历信息列表", "tableName": "education_info"}
                ],
                "menu": "基础数据管理"
            }, {
                "child": [
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "配置管理", "tableName": "peizhiguanli"},
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "新闻资讯列表", "tableName": "news"},
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "友情链接列表", "tableName": "friendly_links"}
                ],
                "menu": "系统管理"
            }],
            "frontMenu": [{
                "child": [{
                    "buttons": ["新增", "查看", "修改", "删除", "应聘"],
                    "menu": "招聘信息列表",
                    "tableName": "job_postings"
                }], "menu": "招聘信息模块"
            }, {
                "child": [{"buttons": ["新增", "查看", "修改", "删除"], "menu": "求职者信息列表", "tableName": "job_seekers"}],
                "menu": "求职者信息模块"
            }, {
                "child": [{"buttons": ["新增", "查看", "修改", "删除"], "menu": "友情链接列表", "tableName": "friendly_links"}],
                "menu": "友情链接模块"
            }],
            "roleName": "管理员",
            "tableName": "users"
        }, {
            "backMenu": [{
                "child": [{
                    "buttons": ["新增", "查看", "修改", "删除"],
                    "menu": "求职者信息列表",
                    "tableName": "job_seekers"
                }], "menu": "求职者信息管理"
            }, {
                "child": [
                    {"buttons": ["查看"], "menu": "应聘信息列表", "tableName": "applications"},
                    {"buttons": ["查看"], "menu": "面试安排列表", "tableName": "interview_schedules"}
                ], 
                "menu": "应聘信息管理"
            }, {
                "child": [{"buttons": ["查看", "删除"], "menu": "收藏列表", "tableName": "storeup"}],
                "menu": "我的收藏"
            }],
            "frontMenu": [{
                "child": [{
                    "buttons": ["新增", "查看", "修改", "删除", "应聘"],
                    "menu": "招聘信息列表",
                    "tableName": "job_postings"
                }], "menu": "招聘信息模块"
            }, {
                "child": [{"buttons": ["新增", "查看", "修改", "删除"], "menu": "求职者信息列表", "tableName": "job_seekers"}],
                "menu": "求职者信息模块"
            }, {
                "child": [{"buttons": ["新增", "查看", "修改", "删除"], "menu": "友情链接列表", "tableName": "friendly_links"}],
                "menu": "友情链接模块"
            }],
            "roleName": "用户",
            "tableName": "yonghu"
        }, {
            "backMenu": [{
                "child": [{
                    "buttons": ["新增", "查看", "修改", "删除"],
                    "menu": "招聘信息列表",
                    "tableName": "job_postings"
                }], "menu": "招聘信息管理"
            }, {
                "child": [
                    {"buttons": ["查看", "删除", "审核"], "menu": "应聘信息列表", "tableName": "applications"},
                    {"buttons": ["新增", "查看", "修改", "删除"], "menu": "面试安排列表", "tableName": "interview_schedules"}
                ],
                "menu": "应聘信息管理"
            }, {
                "child": [{"buttons": ["查看", "删除"], "menu": "收藏列表", "tableName": "storeup"}],
                "menu": "我的收藏"
            }],
            "frontMenu": [{
                "child": [{
                    "buttons": ["新增", "查看", "修改", "删除", "应聘"],
                    "menu": "招聘信息列表",
                    "tableName": "job_postings"
                }], "menu": "招聘信息模块"
            }, {
                "child": [{"buttons": ["新增", "查看", "修改", "删除"], "menu": "求职者信息列表", "tableName": "job_seekers"}],
                "menu": "求职者信息模块"
            }, {
                "child": [{"buttons": ["新增", "查看", "修改", "删除"], "menu": "友情链接列表", "tableName": "friendly_links"}],
                "menu": "友情链接模块"
            }],
            "roleName": "企业",
            "tableName": "qiyexinxi"
        }]
    }
}
export default menu;
