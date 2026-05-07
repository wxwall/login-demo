import { createRouter, createWebHistory } from 'vue-router';

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    meta: { requiresAuth: true },
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
      },
      {
        path: 'system/user',
        name: 'UserList',
        component: () => import('@/views/UserList.vue'),
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/SystemRole.vue'),
      },
      {
        path: 'system/permission',
        name: 'SystemPermission',
        component: () => import('@/views/SystemPermission.vue'),
      },
      {
        path: 'system/login-log',
        name: 'LoginLog',
        component: () => import('@/views/LoginLog.vue'),
      },
    ],
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/Forbidden.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home',
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

function isPathInMenus(path, menus) {
  for (const menu of menus) {
    if (menu.path === path) return true;
    if (menu.children && menu.children.length > 0) {
      if (isPathInMenus(path, menu.children)) return true;
    }
  }
  return false;
}

router.beforeEach(async (to, from, next) => {
  if (to.meta.requiresAuth !== false) {
    const { useUserStore } = await import('@/stores/user');
    const { usePermissionStore } = await import('@/stores/permission');
    const userStore = useUserStore();
    const permissionStore = usePermissionStore();

    const isLoggedIn = userStore.isLoggedIn;
    if (isLoggedIn) {
      const menus = permissionStore.menus;
      if (!menus || menus.length === 0) {
        try {
          await permissionStore.loadPermissions();
        } catch {
          console.warn('加载权限失败');
        }
      }
      const loadedMenus = permissionStore.menus;
      const loadedCodes = permissionStore.permissionCodes;
      if (loadedMenus && loadedMenus.length > 0 && to.path !== '/home') {
        if (!isPathInMenus(to.path, loadedMenus)) {
          // 路径不在菜单树中，但可能是按钮级权限关联的路由
          // 如果用户已通过身份认证且有权限标识，允许导航（后端 API 已做安全校验）
          if (loadedCodes.length > 0) {
            next();
            return;
          }
          next('/403');
          return;
        }
      }
      next();
    } else {
      try {
        const user = await userStore.getCurrentUser();
        if (user) {
          try {
            await permissionStore.loadPermissions();
          } catch {
            console.warn('加载权限失败');
          }
          next();
        } else {
          next('/login');
        }
      } catch {
        next('/login');
      }
    }
  } else {
    next();
  }
});

export default router;
