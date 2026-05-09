<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="login-brand">
      <div class="login-brand__content">
        <!-- Logo SVG -->
        <div class="login-brand__logo">
          <svg viewBox="0 0 48 48" fill="none">
            <rect x="4" y="8" width="40" height="32" rx="4" stroke="currentColor" stroke-width="2"/>
            <path d="M4 16h40" stroke="currentColor" stroke-width="2"/>
            <circle cx="10" cy="12" r="2" fill="currentColor"/>
            <circle cx="16" cy="12" r="2" fill="currentColor"/>
            <circle cx="22" cy="12" r="2" fill="currentColor"/>
            <rect x="10" y="22" width="12" height="8" rx="1" stroke="currentColor" stroke-width="1.5"/>
            <rect x="26" y="22" width="12" height="8" rx="1" stroke="currentColor" stroke-width="1.5"/>
            <path d="M10 34h28" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
        </div>
        
        <h1 class="login-brand__title">智能车间监控平台</h1>
        <p class="login-brand__subtitle">Intelligent Workshop Monitoring System</p>
        
        <!-- 功能特性 -->
        <div class="login-features">
          <div class="login-feature">
            <svg class="login-feature__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 3v18h18"/>
              <path d="M18 17V9"/>
              <path d="M13 17V5"/>
              <path d="M8 17v-3"/>
            </svg>
            <span>实时数据监控</span>
          </div>
          <div class="login-feature">
            <svg class="login-feature__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="2" y="6" width="20" height="12" rx="2"/>
              <path d="M6 12h.01M10 12h.01"/>
              <path d="M14 12h4"/>
            </svg>
            <span>设备状态管理</span>
          </div>
          <div class="login-feature">
            <svg class="login-feature__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2"/>
              <rect x="9" y="3" width="6" height="4" rx="1"/>
              <path d="M9 12h6M9 16h6"/>
            </svg>
            <span>工单流程追踪</span>
          </div>
          <div class="login-feature">
            <svg class="login-feature__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
            </svg>
            <span>生产报表分析</span>
          </div>
        </div>
      </div>
      
      <!-- 装饰背景 -->
      <div class="login-brand__bg"></div>
    </div>

    <!-- 右侧登录区 -->
    <div class="login-form-area">
      <div class="login-box">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>请输入您的账号信息</p>
        </div>

        <NForm ref="formRef" :model="form" :rules="rules" class="login-form">
          <NFormItem path="username">
            <NInput 
              v-model:value="form.username" 
              placeholder="请输入用户名" 
              size="large"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <NIcon :component="PersonOutline" class="input-icon" />
              </template>
            </NInput>
          </NFormItem>
          <NFormItem path="password">
            <NInput 
              v-model:value="form.password" 
              type="password" 
              placeholder="请输入密码" 
              size="large"
              show-password-on="click" 
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <NIcon :component="LockClosedOutline" class="input-icon" />
              </template>
            </NInput>
          </NFormItem>
          <NButton 
            type="primary" 
            size="large" 
            block 
            :loading="loading" 
            @click="handleLogin"
            class="login-btn"
          >
            <template #icon>
              <NIcon :component="LogInOutline" />
            </template>
            登 录
          </NButton>
        </NForm>

        <!-- 测试账号 -->
        <div class="test-accounts">
          <div class="test-title">快速登录测试账号</div>
          <div class="test-btns">
            <button class="test-btn" @click="fillTestAccount('admin')">
              <span class="test-role">管理员</span>
              <span class="test-user">admin</span>
            </button>
            <button class="test-btn" @click="fillTestAccount('operator')">
              <span class="test-role">操作员</span>
              <span class="test-user">zhangsan</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { NForm, NFormItem, NInput, NButton, NIcon, useMessage } from 'naive-ui'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { PersonOutline, LockClosedOutline, LogInOutline } from '@vicons/ionicons5'

const router = useRouter()
const authStore = useAuthStore()
const message = useMessage()

const loading = ref(false)
const formRef = ref()
const form = reactive({ username: '', password: '' })

const rules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' }
}

async function handleLogin() {
  try {
    await formRef.value?.validate()
    loading.value = true
    await authStore.login(form)
    message.success('登录成功')
    router.push('/dashboard')
  } catch (e: any) {
    if (e?.message) message.error(e.message)
  } finally {
    loading.value = false
  }
}

function fillTestAccount(type: 'admin' | 'operator') {
  form.username = type === 'admin' ? 'admin' : 'zhangsan'
  form.password = type ==='admin' ? 'admin123' : '123456'
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
}

/* 左侧品牌区 */
.login-brand {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-10);
  background: linear-gradient(135deg, var(--primary-dark) 0%, var(--primary) 50%, var(--info) 100%);
  overflow: hidden;
}

.login-brand__content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
  max-width: 400px;
}

.login-brand__logo {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--space-6);
  color: white;
}

.login-brand__logo svg {
  width: 100%;
  height: 100%;
}

.login-brand__title {
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: var(--space-2);
}

.login-brand__subtitle {
  font-size: 0.875rem;
  opacity: 0.8;
  margin-bottom: var(--space-10);
}

/* 功能特性 */
.login-features {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-4);
}

.login-feature {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  background: #FFFFFF26;
  backdrop-filter: blur(8px);
  border-radius: var(--radius-md);
  font-size: 0.875rem;
  transition: all var(--transition-normal);
}

.login-feature:hover {
  background: #FFFFFF40;
  transform: translateY(-2px);
}

.login-feature__icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

/* 装饰背景 */
.login-brand__bg {
  position: absolute;
  inset: 0;
  background: 
    radial-gradient(circle at 20% 80%, #FFFFFF1A 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, #FFFFFF1A 0%, transparent 50%);
}

/* 右侧登录区 */
.login-form-area {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-10);
  background: var(--bg-primary);
}

.login-box {
  width: 100%;
  max-width: 360px;
}

.login-header {
  text-align: center;
  margin-bottom: var(--space-8);
}

.login-header h2 {
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--space-2);
}

.login-header p {
  font-size: 0.875rem;
  color: var(--text-muted);
}

.login-form {
  margin-bottom: var(--space-6);
}

.input-icon {
  color: var(--text-muted);
  font-size: 18px;
}

.login-btn {
  margin-top: var(--space-2);
  height: 44px;
  font-size: 1rem;
}

/* 测试账号 */
.test-accounts {
  border-top: 1px solid var(--border);
  padding-top: var(--space-5);
}

.test-title {
  font-size: 0.75rem;
  color: var(--text-muted);
  text-align: center;
  margin-bottom: var(--space-3);
}

.test-btns {
  display: flex;
  gap: var(--space-3);
}

.test-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: var(--space-3);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  background: var(--bg-secondary);
  cursor: pointer;
  transition: all var(--transition-normal);
}

.test-btn:hover {
  border-color: var(--primary);
  background: #3B82F61A;
}

.test-role {
  font-size: 0.75rem;
  color: var(--text-muted);
  margin-bottom: var(--space-1);
}

.test-user {
  font-size: 0.875rem;
  color: var(--primary-light);
  font-weight: 500;
}

/* 响应式 */
@media (max-width: 900px) {
  .login-page {
    flex-direction: column;
  }
  
  .login-brand {
    padding: var(--space-8);
    min-height: 300px;
  }
  
  .login-features {
    display: none;
  }
  
  .login-form-area {
    width: 100%;
    flex: 1;
  }
}

@media (max-width: 480px) {
  .login-form-area {
    padding: var(--space-6);
  }
  
  .login-brand__title {
    font-size: 1.5rem;
  }
}
</style>
