<template>
  <div class="app-wrapper">
    <!-- 左侧菜单导航 -->
    <aside class="app-sidebar" :class="{ collapsed: isCollapse }">
      <!-- 右侧中轴线上的收起/展开箭头 -->
      <div class="sidebar-arrow" @click="isCollapse = !isCollapse">
        <el-icon :size="18">
          <component :is="isCollapse ? CaretRight : CaretLeft" />
        </el-icon>
      </div>
      <div class="sidebar-toggle" @click="isCollapse = !isCollapse">
        <el-icon :size="16">
          <component :is="isCollapse ? Expand : Fold" />
        </el-icon>
        <span v-show="!isCollapse" class="sidebar-toggle-text">收起菜单</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#001529"
        text-color="rgba(255, 255, 255, 0.65)"
        active-text-color="#fff"
        @select="handleSelect"
      >
        <el-menu-item v-for="item in menus" :key="item.index" :index="item.index">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </aside>

    <div class="app-right">
      <header class="app-header">
        <div class="header-left">
          <div class="logo-icon">
            <svg viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect width="40" height="40" rx="10" fill="url(#logo-grad)" />
              <path d="M12 14h16v3H12zm0 5h12v3H12zm0 5h14v3H12z" fill="#fff" />
              <defs>
                <linearGradient id="logo-grad" x1="0" y1="0" x2="40" y2="40">
                  <stop stop-color="#409eff" />
                  <stop offset="1" stop-color="#6366f1" />
                </linearGradient>
              </defs>
            </svg>
          </div>
          <span class="logo-title">Project Helper</span>
        </div>
      </header>
      <main class="app-main">
        <component :is="currentView" />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, markRaw, ref } from 'vue';
import { CaretLeft, CaretRight, Expand, Fold, HomeFilled, Switch, EditPen } from '@element-plus/icons-vue';
import dashboard from './views/dashboard.vue';
import fileConvert from './views/file-convert.vue';
import markdownEditor from './views/markdown-editor.vue';

// 菜单栏收起/展开
const isCollapse = ref(false);

// 菜单配置:新增页面时在此追加即可
const menus = ref([
  { index: 'dashboard', title: '首页', icon: markRaw(HomeFilled), component: markRaw(dashboard) },
  { index: 'file-convert', title: '文件转换', icon: markRaw(Switch), component: markRaw(fileConvert) },
  { index: 'markdown-editor', title: 'Markdown编辑器', icon: markRaw(EditPen), component: markRaw(markdownEditor) },
]);

// 默认选中首页(dashboard)
const activeMenu = ref('dashboard');
const currentView = computed(() => {
  const item = menus.value.find(m => m.index === activeMenu.value);
  return item ? item.component : dashboard;
});

const handleSelect = (index: string) => {
  activeMenu.value = index;
};
</script>

<style>
.app-wrapper {
  display: flex;
  height: 100vh;
  background-color: #f0f2f5;
  overflow: hidden;
}

/* ========== 左侧菜单 ========== */
.app-sidebar {
  position: relative;
  width: 200px;
  flex-shrink: 0;
  background: #001529;
  transition: width 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
}

/* 中轴线上的收起/展开箭头 */
.sidebar-arrow {
  position: absolute;
  top: 50%;
  right: -14px;
  transform: translateY(-50%);
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #fff;
  color: #409eff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  cursor: pointer;
  transition: transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.25s, color 0.25s;
}

.sidebar-arrow:hover {
  color: #6366f1;
  box-shadow: 0 2px 14px rgba(64, 158, 255, 0.5);
  transform: translateY(-50%) scale(1.2);
}

.sidebar-arrow:active {
  transform: translateY(-50%) scale(0.9);
}

.app-sidebar.collapsed {
  width: 64px;
}

.sidebar-toggle {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 48px;
  padding: 0 16px;
  margin: 8px 8px 4px;
  border-radius: 8px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.65);
  white-space: nowrap;
  overflow: hidden;
  flex-shrink: 0;
  transition: color 0.2s, background-color 0.2s, padding 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.app-sidebar.collapsed .sidebar-toggle {
  padding: 0;
  justify-content: center;
}

.sidebar-toggle:hover {
  color: #fff;
  background-color: rgba(255, 255, 255, 0.08);
}

.sidebar-toggle-text {
  font-size: 13px;
}

.sidebar-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 200px;
}

.sidebar-menu .el-menu-item {
  height: 48px;
  white-space: nowrap;
  overflow: hidden;
  transition: padding 0.35s cubic-bezier(0.4, 0, 0.2, 1), background-color 0.25s, color 0.25s;
  line-height: 48px;
}

.sidebar-menu .el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.08) !important;
}

.sidebar-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #409eff 0%, #6366f1 100%) !important;
}

/* ========== 右侧区域 ========== */
.app-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  padding: 0 20px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon svg {
  display: block;
  width: 28px;
  height: 28px;
}

.logo-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
  letter-spacing: 0.5px;
  user-select: none;
}

.app-main {
  flex: 1;
  padding: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
</style>
