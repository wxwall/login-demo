// 菜单配置数据 — icon 字段存储 Element Plus 图标组件名
// 在 Sidebar 组件中通过 <el-icon><component :is="iconName" /></el-icon> 渲染
const menuData = [
  {
    id: 1,
    name: '首页/工作台',
    icon: 'HomeFilled',
    path: '/home',
    component: 'Home',
    children: [],
  },
  {
    id: 2,
    name: '系统管理',
    icon: 'Setting',
    path: '/system',
    component: null,
    children: [
      {
        id: 21,
        name: '用户管理',
        icon: 'User',
        path: '/users',
        component: 'UserList',
        children: [],
      },
      {
        id: 22,
        name: '角色管理',
        icon: 'UserFilled',
        path: '/system/role',
        component: 'SystemRole',
        children: [],
      },
      {
        id: 23,
        name: '权限管理',
        icon: 'Lock',
        path: '/system/permission',
        component: 'SystemPermission',
        children: [],
      },
      {
        id: 24,
        name: '登录日志',
        icon: 'Document',
        path: '/system/login-log',
        component: 'LoginLog',
        children: [],
      },
    ],
  },
];

export default menuData;
