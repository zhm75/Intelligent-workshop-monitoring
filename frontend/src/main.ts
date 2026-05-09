// 应用入口
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import naive from 'naive-ui'
import App from './App.vue'
import router from './router'
import { setupPermissionDirectives } from './directives/permission'
import 'virtual:uno.css'
import './styles/globals.css'

const app = createApp(App)
app.use(createPinia())  // 状态管理
app.use(router)         // 路由
app.use(naive)          // UI组件库
setupPermissionDirectives(app)  // 注册权限指令
app.mount('#app')
