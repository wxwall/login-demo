<template>
  <el-sub-menu v-if="hasVisibleChildren(item)" :index="item.path">
    <template #title>
      <el-icon><component :is="getIcon(item.icon)" /></el-icon>
      <span>{{ item.name }}</span>
    </template>
    <template v-for="child in item.children">
      <sidebar-menu-item
        v-if="child.children && child.children.length > 0"
        :key="child.path"
        :item="child"
      />
      <el-menu-item v-else :key="child.path" :index="child.path">
        <el-icon><component :is="getIcon(child.icon)" /></el-icon>
        <template #title>{{ child.name }}</template>
      </el-menu-item>
    </template>
  </el-sub-menu>
</template>

<script>
import * as ElementPlusIconsVue from '@element-plus/icons-vue';

export default {
  name: 'SidebarMenuItem',
  props: {
    item: {
      type: Object,
      required: true,
    },
  },
  methods: {
    getIcon(iconName) {
      return ElementPlusIconsVue[iconName];
    },
    hasVisibleChildren(menu) {
      return menu.children && menu.children.length > 0;
    },
  },
};
</script>
