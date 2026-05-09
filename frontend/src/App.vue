<!-- 根组件：配置Naive UI全局设置和主题 -->
<script setup lang="ts">
import { NConfigProvider, NMessageProvider, NDialogProvider, zhCN, dateZhCN, useMessage, darkTheme } from 'naive-ui'
import type { GlobalThemeOverrides } from 'naive-ui'

// 全局消息实例声明
declare global {
  interface Window {
    $message: ReturnType<typeof useMessage>
  }
}

// 消息组件初始化
const MessageSetup = {
  setup() {
    window.$message = useMessage()
    return () => null
  }
}

// 自定义主题配置 - 使用主题色 #007AFF
const themeOverrides: GlobalThemeOverrides = {
  common: {
    // 主色调
    primaryColor: '#007AFF',
    primaryColorHover: '#3395FF',
    primaryColorPressed: '#0062CC',
    primaryColorSuppl: '#007AFF',
    // 信息色
    infoColor: '#06B6D4',
    infoColorHover: '#22D3EE',
    // 成功色（使用主题蓝）
    successColor: '#007AFF',
    successColorHover: '#3395FF',
    // 警告色
    warningColor: '#F59E0B',
    warningColorHover: '#FBBF24',
    // 错误色
    errorColor: '#EF4444',
    errorColorHover: '#F87171',
    // 文字颜色
    textColorBase: '#F8FAFC',
    textColor1: '#F8FAFC',
    textColor2: '#CBD5E1',
    textColor3: '#94A3B8',
    // 背景色
    bodyColor: '#0F172A',
    cardColor: '#1E293B',
    modalColor: '#1E293B',
    popoverColor: '#1E293B',
    tableColor: '#1E293B',
    // 边框
    borderColor: '#47556980',
    dividerColor: '#4755694D',
    // 输入框背景
    inputColor: '#0F172A',
    inputColorDisabled: '#1E293B',
    // 悬停背景
    hoverColor: '#007AFF1A',
    // 圆角
    borderRadius: '8px',
    borderRadiusSmall: '6px'
  },
  // 弹窗样式
  Dialog: {
    color: '#1E293B',
    textColor: '#F8FAFC',
    titleTextColor: '#F8FAFC',
    borderRadius: '12px',
    padding: '24px',
    iconMargin: '0 8px 0 0'
  },
  // 模态框样式
  Modal: {
    color: '#1E293B',
    textColor: '#F8FAFC',
    borderRadius: '12px'
  },
  // 输入框样式
  Input: {
    color: '#0F172A',
    colorFocus: '#0F172A',
    colorDisabled: '#1E293B',
    textColor: '#F8FAFC',
    placeholderColor: '#64748B',
    border: '1px solid #47556980',
    borderHover: '1px solid #007AFF',
    borderFocus: '1px solid #007AFF',
    boxShadowFocus: '0 0 0 2px #007AFF33',
    borderRadius: '8px',
    caretColor: '#007AFF'
  },
  // 选择器样式
  Select: {
    peers: {
      InternalSelection: {
        color: '#0F172A',
        colorActive: '#0F172A',
        colorDisabled: '#1E293B',
        textColor: '#F8FAFC',
        placeholderColor: '#64748B',
        border: '1px solid #47556980',
        borderHover: '1px solid #007AFF',
        borderFocus: '1px solid #007AFF',
        borderActive: '1px solid #007AFF',
        boxShadowFocus: '0 0 0 2px #007AFF33',
        boxShadowActive: '0 0 0 2px #007AFF33',
        borderRadius: '8px',
        caretColor: '#007AFF'
      },
      InternalSelectMenu: {
        color: '#1E293B',
        optionTextColor: '#F8FAFC',
        optionTextColorActive: '#007AFF',
        optionColorPending: '#007AFF26',
        optionColorActive: '#007AFF1A',
        optionCheckColor: '#007AFF',
        borderRadius: '8px'
      }
    }
  },
  // 按钮样式
  Button: {
    textColorPrimary: '#FFFFFF',
    colorPrimary: '#007AFF',
    colorHoverPrimary: '#3395FF',
    colorPressedPrimary: '#0062CC',
    colorFocusPrimary: '#007AFF',
    borderPrimary: '1px solid #007AFF',
    borderHoverPrimary: '1px solid #3395FF',
    borderPressedPrimary: '1px solid #0062CC',
    borderFocusPrimary: '1px solid #007AFF',
    borderRadiusMedium: '8px',
    borderRadiusSmall: '6px',
    // 默认按钮
    color: '#1E293B',
    colorHover: '#334155',
    colorPressed: '#1E293B',
    textColor: '#F8FAFC',
    border: '1px solid #47556980',
    borderHover: '1px solid #007AFF'
  },
  // 表单样式
  Form: {
    labelTextColor: '#CBD5E1',
    feedbackTextColorError: '#EF4444'
  },
  // 表格样式
  DataTable: {
    thColor: '#1E293B',
    tdColor: '#0F172A',
    thTextColor: '#CBD5E1',
    tdTextColor: '#F8FAFC',
    borderColor: '#4755694D',
    thColorHover: '#334155',
    tdColorHover: '#1E293B'
  },
  // 分页样式
  Pagination: {
    itemColor: '#1E293B',
    itemColorHover: '#334155',
    itemColorActive: '#007AFF',
    itemColorActiveHover: '#3395FF',
    itemTextColor: '#CBD5E1',
    itemTextColorActive: '#FFFFFF',
    itemBorder: '1px solid #47556980',
    itemBorderActive: '1px solid #007AFF'
  },
  // 标签页样式
  Tabs: {
    tabTextColorLine: '#94A3B8',
    tabTextColorActiveLine: '#007AFF',
    tabTextColorHoverLine: '#3395FF',
    barColor: '#007AFF'
  },
  // 加载样式
  Spin: {
    color: '#007AFF'
  },
  // 消息样式
  Message: {
    colorInfo: '#1E293B',
    colorSuccess: '#1E293B',
    colorWarning: '#1E293B',
    colorError: '#1E293B',
    textColorInfo: '#F8FAFC',
    textColorSuccess: '#F8FAFC',
    textColorWarning: '#F8FAFC',
    textColorError: '#F8FAFC',
    borderRadius: '8px'
  },
  // 卡片样式
  Card: {
    color: '#1E293B',
    colorModal: '#1E293B',
    textColor: '#F8FAFC',
    titleTextColor: '#F8FAFC',
    borderColor: '#47556966',
    borderRadius: '12px'
  }
}
</script>

<template>
  <NConfigProvider :locale="zhCN" :date-locale="dateZhCN" :theme="darkTheme" :theme-overrides="themeOverrides">
    <NMessageProvider>
      <NDialogProvider>
        <component :is="MessageSetup" />
        <router-view />
      </NDialogProvider>
    </NMessageProvider>
  </NConfigProvider>
</template>
