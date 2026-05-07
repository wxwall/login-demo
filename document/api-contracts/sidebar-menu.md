# 侧边栏导航菜单 - 数据结构规范

## 概述

为系统提供侧边栏导航菜单的数据结构规范。采用方案A（静态配置），菜单数据硬编码在前端，无需后端接口。

前端根据本规范定义菜单树数据结构，渲染为可折叠/展开的侧边栏导航组件。

## 数据结构定义

### MenuItem（菜单项）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Integer | 是 | 菜单项唯一标识，用于路由高亮和权限匹配 |
| name | String | 是 | 菜单显示名称 |
| icon | String | 是 | Element UI 图标类名，如 `el-icon-s-home`、`el-icon-setting` |
| path | String | 是 | 菜单对应前端路由路径，用于 `<router-link>` 导航 |
| component | String | 否 | 视图组件名称（叶子节点必填，父节点可为 null） |
| children | MenuItem[] | 否 | 子菜单项数组，无子菜单时为空数组 `[]` |

### 代码形式（建议）

前端在 `src/config/menu.js` 或类似位置以 JS 数组形式静态声明：

```javascript
// 菜单配置数据（静态硬编码）
const menuData = [
  {
    id: 1,
    name: '首页/工作台',
    icon: 'el-icon-s-home',
    path: '/home',
    component: 'Home',
    children: []
  },
  {
    id: 2,
    name: '系统管理',
    icon: 'el-icon-setting',
    path: '/system',
    component: null,          // 父节点，无对应组件
    children: [
      {
        id: 21,
        name: '用户管理',
        icon: 'el-icon-user',
        path: '/system/user',
        component: 'SystemUser',
        children: []
      },
      {
        id: 22,
        name: '角色管理',
        icon: 'el-icon-s-custom',
        path: '/system/role',
        component: 'SystemRole',
        children: []
      },
      {
        id: 23,
        name: '权限管理',
        icon: 'el-icon-lock',
        path: '/system/permission',
        component: 'SystemPermission',
        children: []
      }
    ]
  }
]
```

## 菜单层级结构

```
一级菜单                   二级菜单
┌──────────────────────┐
│  [首页/工作台]        │  ← 点击跳转 /home
├──────────────────────┤
│  [系统管理]           │  ← 点击展开/折叠
│  ├ 用户管理           │  ← 点击跳转 /system/user
│  ├ 角色管理           │  ← 点击跳转 /system/role
│  └ 权限管理           │  ← 点击跳转 /system/permission
└──────────────────────┘
```

### 交互规则

1. **一级菜单展开/折叠**：有子菜单的一级菜单（如"系统管理"）点击时展开/折叠子菜单列表，不进行路由跳转
2. **叶子菜单点击**：没有子菜单的菜单项（如"首页/工作台"及所有二级菜单）点击时执行路由跳转
3. **路由高亮**：当前路由匹配某个菜单项的 `path` 时，该菜单项高亮显示，并自动展开其父级菜单
4. **菜单图标**：每个菜单项均显示图标，父级菜单图标在折叠态时仍可见

## 菜单入口设计

由于本功能属于新增业务模块（侧边栏导航），需要在前端应用中设计菜单入口：

| 项目 | 说明 |
|------|------|
| 菜单位置 | 应用主布局外侧，位于页面左侧垂直方向 |
| 菜单名称 | 无固定名称（菜单本身是导航框架，顶部不设标题） |
| 路由路径 | 菜单不占用独立路由，由各子菜单项的路由分别导航 |
| 对应组件 | 无独立组件（菜单为布局组件 `Layout.vue` 或 `Sidebar.vue` 的一部分） |
| 展示逻辑 | 用户登录后全局可见，位于左侧边栏区域 |
