<script setup lang="ts">
import { ref, reactive, onBeforeUnmount, onMounted } from 'vue'
import type { FormInst, FormRules } from 'naive-ui'
import { NTabs, NTabPane, NForm, NFormItem, NInput, NInputOtp, NButton } from 'naive-ui'
import { fetchSendCode } from '@/service/api/auth'
import { useAuthStore, useDataStore } from '@/stores'
import { appEvents, showMessage, showLoadingBar } from '@/utils/appEvents'

const emit = defineEmits<{
  'login-success': []
}>()

const authStore = useAuthStore()
const dataStore = useDataStore()

// 登录类型切换（与 n-tabs 的 value 绑定）
const loginType = ref<'password' | 'code'>('password')

// 登录按钮加载状态
const pwdLoginLoading = ref(false)
const codeLoginLoading = ref(false)

// 密码登录表单
const pwdLoginFormRef = ref<FormInst | null>(null)
const pwdLoginModel = reactive({
  identifier: '',
  password: '',
})

// 验证码登录表单
const codeLoginFormRef = ref<FormInst | null>(null)
const codeLoginModel = reactive({
  identifier: '',
  code: [] as string[],
})

// 密码登录规则
const pwdLoginRules: FormRules = {
  identifier: [{ required: true, message: '请输入账号或邮箱', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

// 验证码登录规则
const codeLoginRules: FormRules = {
  identifier: [{ required: true, message: '请输入账号或邮箱', trigger: 'blur' }],
  code: [
    {
      validator: (_, value: string[]) => {
        const isComplete =
          value && value.length === 6 && value.every((v) => v && v.trim())
        if (!isComplete) {
          return new Error('请输入完整的6位验证码')
        }
        return true
      },
      trigger: 'input',
    },
  ],
}

// 登录验证码按钮
const loginCodeBtn = reactive({
  loading: false,
  disabled: false,
  text: '获取验证码',
})

let loginCountdownTimer: ReturnType<typeof setInterval> | null = null

// 发送登录验证码
const handleSendLoginCode = async () => {
  const identifier = codeLoginModel.identifier
  if (!identifier) {
    showMessage('warning', '请输入账号或邮箱')
    return
  }

  loginCodeBtn.loading = true
  try {
    await fetchSendCode(identifier, 'LOGIN')
    showMessage('success', '验证码已发送')
    startLoginCountdown()
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    loginCodeBtn.loading = false
  }
}

const startLoginCountdown = () => {
  loginCodeBtn.disabled = true
  let count = 60
  loginCodeBtn.text = `${count}秒`

  loginCountdownTimer = setInterval(() => {
    count--
    loginCodeBtn.text = `${count}秒`

    if (count <= 0) {
      clearInterval(loginCountdownTimer!)
      loginCountdownTimer = null
      loginCodeBtn.disabled = false
      loginCodeBtn.text = '获取验证码'
    }
  }, 1000)
}

// 密码登录
const handlePwdLogin = async () => {
  if (!pwdLoginFormRef.value) return

  pwdLoginLoading.value = true
  showLoadingBar('start')

  try {
    const valid = await pwdLoginFormRef.value.validate()
    if (valid) {
      const success = await authStore.login(pwdLoginModel.identifier, pwdLoginModel.password, '')
      if (success) {
        dataStore.saveLastUsername(pwdLoginModel.identifier)
        emit('login-success')
      } else {
        showLoadingBar('error')
        showMessage('error', '登录失败，请检查账号和密码')
      }
    } else {
      showLoadingBar('error')
    }
  } catch (error) {
    showLoadingBar('error')
    showMessage('error', '登录异常，请稍后重试')
  } finally {
    pwdLoginLoading.value = false
  }
}

// 验证码登录
const handleCodeLogin = async () => {
  if (!codeLoginFormRef.value) return

  codeLoginLoading.value = true
  showLoadingBar('start')

  try {
    const valid = await codeLoginFormRef.value.validate()
    if (valid) {
      const code = codeLoginModel.code.join('')
      const success = await authStore.login(codeLoginModel.identifier, '', code)
      if (success) {
        dataStore.saveLastUsername(codeLoginModel.identifier)
        emit('login-success')
      } else {
        showLoadingBar('error')
        showMessage('error', '登录失败，请检查验证码是否正确')
      }
    } else {
      showLoadingBar('error')
    }
  } catch (error) {
    showLoadingBar('error')
    showMessage('error', '登录异常，请稍后重试')
  } finally {
    codeLoginLoading.value = false
  }
}

// 初始化：自动填充上一次登录的用户名
onMounted(() => {
  const lastUsername = dataStore.loadLastUsername()
  if (lastUsername) {
    pwdLoginModel.identifier = lastUsername
    codeLoginModel.identifier = lastUsername
  }
})

// 清理定时器
onBeforeUnmount(() => {
  if (loginCountdownTimer) clearInterval(loginCountdownTimer)
})
</script>

<template>
  <div class="login-container">
    <n-tabs
      v-model:value="loginType"
      size="large"
      justify-content="space-evenly"
      animated
    >
      <!-- 密码登录标签页 -->
      <n-tab-pane name="password" tab="密码登录">
        <n-form ref="pwdLoginFormRef" :model="pwdLoginModel" :rules="pwdLoginRules">
          <n-form-item label="账号：" path="identifier">
            <n-input
              round
              v-model:value="pwdLoginModel.identifier"
              placeholder="请输入账号或邮箱"
              clearable
              @keyup.enter="handlePwdLogin"
            />
          </n-form-item>
          <n-form-item label="密码：" path="password">
            <n-input
              round
              type="password"
              v-model:value="pwdLoginModel.password"
              placeholder="请输入密码"
              show-password-on="click"
              clearable
              @keyup.enter="handlePwdLogin"
            />
          </n-form-item>
          <n-button
            class="login-btn"
            type="primary"
            round
            :loading="pwdLoginLoading"
            @click="handlePwdLogin"
          >
            登录
          </n-button>
        </n-form>
      </n-tab-pane>

      <!-- 验证码登录标签页 -->
      <n-tab-pane name="code" tab="验证码登录">
        <n-form ref="codeLoginFormRef" :model="codeLoginModel" :rules="codeLoginRules">
          <n-form-item label="账号：" path="identifier">
            <n-input
              round
              v-model:value="codeLoginModel.identifier"
              placeholder="请输入账号或邮箱"
              clearable
              @keyup.enter="handleCodeLogin"
            />
          </n-form-item>
          <n-form-item label="验证码：" path="code">
            <div class="code-wrapper">
              <n-input-otp
                v-model:value="codeLoginModel.code"
                @finish="handleCodeLogin"
                @keyup.enter="handleCodeLogin()"
              />
              <n-button
                class="send-code-btn"
                strong
                secondary
                round
                :loading="loginCodeBtn.loading"
                :disabled="loginCodeBtn.disabled"
                @click="handleSendLoginCode"
              >
                {{ loginCodeBtn.text }}
              </n-button>
            </div>
          </n-form-item>
          <n-button
            class="login-btn"
            type="primary"
            round
            :loading="codeLoginLoading"
            @click="handleCodeLogin"
          >
            登录
          </n-button>
        </n-form>
      </n-tab-pane>
    </n-tabs>
  </div>
</template>

<style lang="scss" scoped>
.login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 400px;
  padding: 24px;
  box-sizing: border-box;

  :deep(.n-tabs) {
    width: 100%;
    max-width: 400px;
  }

  :deep(.n-tabs-nav) {
    justify-content: center;
  }

  .n-form {
    width: 100%;
    max-width: 360px;
    margin: 0 auto;

    .n-form-item {
      margin-bottom: 20px;
    }

    .n-input {
      width: 100%;
    }
  }

  .login-btn {
    width: 100%;
    max-width: 360px;
    height: 40px;
    font-size: 16px;
    margin-top: 16px;
  }

  .code-wrapper {
    display: flex;
    gap: 12px;
    width: 100%;

    .n-input-otp {
      flex: 2;
    }

    .send-code-btn {
      flex: 1;
    }
  }
}
</style>
