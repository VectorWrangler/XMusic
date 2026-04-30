<script setup lang="ts">
import { ref, reactive, onBeforeUnmount } from 'vue'
import type { FormInst, FormRules } from 'naive-ui'
import { NTabs, NTabPane, NForm, NFormItem, NInput, NInputOtp, NButton } from 'naive-ui'
import { fetchSendCode, fetchRegister } from '@/service/api/auth'
import { useAuthStore } from '@/stores'
import { appEvents, showMessage, showLoadingBar } from '@/utils/appEvents'

const emit = defineEmits<{
  'login-success': []
}>()

const authStore = useAuthStore()

// ==================== 登录相关 ====================
const activeTab = ref<'signin' | 'signup'>('signin')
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
      await authStore.login(pwdLoginModel.identifier, pwdLoginModel.password, '')
      showLoadingBar('finish')
      emit('login-success')
    } else {
      showLoadingBar('error')
    }
  } catch (error) {
    showLoadingBar('error')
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
      await authStore.login(codeLoginModel.identifier, '', code)
      showLoadingBar('finish')
      emit('login-success')
    } else {
      showLoadingBar('error')
    }
  } catch (error) {
    showLoadingBar('error')
  } finally {
    codeLoginLoading.value = false
  }
}

// ==================== 注册相关 ====================
const registerFormRef = ref<FormInst | null>(null)
const registerModel = reactive({
  email: '',
  code: [] as string[],
  password: '',
  confirmPassword: '',
})

// 注册表单规则
const registerRules: FormRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    {
      validator: (_, value: string) => {
        if (!value) return true
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
        if (!emailRegex.test(value)) {
          return new Error('请输入正确的邮箱格式')
        }
        return true
      },
      trigger: 'blur',
    },
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    {
      validator: (_, value: string[]) => {
        if (!value || value.filter(Boolean).length < 6) {
          return new Error('请输入6位验证码')
        }
        return true
      },
      trigger: 'input',
    },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    {
      validator: (_, value: string) => {
        if (!value) return true
        const pwdRegex =
          /^(?=.*[A-Za-z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=[\]{};':"\\|,.<>/?]).{8,20}$/
        if (!pwdRegex.test(value)) {
          return new Error('密码必须包含字母、数字和特殊符号，长度8-20位')
        }
        return true
      },
      trigger: 'blur',
    },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_, value: string) => {
        if (!value) return true
        if (value !== registerModel.password) {
          return new Error('两次输入的密码不一致')
        }
        return true
      },
      trigger: 'blur',
    },
  ],
}

// 注册验证码按钮
const regCodeBtn = reactive({
  loading: false,
  disabled: false,
  text: '获取验证码',
})

let regCountdownTimer: ReturnType<typeof setInterval> | null = null

// 发送注册验证码
const handleSendRegCode = async () => {
  if (!registerModel.email) {
    showMessage('warning', '请输入邮箱')
    return
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(registerModel.email)) {
    showMessage('warning', '请输入正确的邮箱格式')
    return
  }

  regCodeBtn.loading = true
  try {
    await fetchSendCode(registerModel.email, 'REGISTER')
    showMessage('success', '验证码已发送')
    startRegCountdown()
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    regCodeBtn.loading = false
  }
}

const startRegCountdown = () => {
  regCodeBtn.disabled = true
  let count = 60
  regCodeBtn.text = `${count}秒`

  regCountdownTimer = setInterval(() => {
    count--
    regCodeBtn.text = `${count}秒`

    if (count <= 0) {
      clearInterval(regCountdownTimer!)
      regCountdownTimer = null
      regCodeBtn.disabled = false
      regCodeBtn.text = '获取验证码'
    }
  }, 1000)
}

// 完成注册
const handleRegister = async () => {
  if (!registerFormRef.value) return

  showLoadingBar('start')

  try {
    const valid = await registerFormRef.value.validate()
    if (valid) {
      const { error } = await fetchRegister(
        registerModel.email,
        registerModel.code.join(''),
        registerModel.password,
      )
      if (!error) {
        showMessage('success', '注册成功，请登录')
        showLoadingBar('finish')
        // 清空表单
        registerModel.email = ''
        registerModel.code = []
        registerModel.password = ''
        registerModel.confirmPassword = ''
        // 切换回登录页
        activeTab.value = 'signin'
      } else {
        showLoadingBar('error')
      }
    } else {
      showLoadingBar('error')
    }
  } catch (error) {
    showLoadingBar('error')
  }
}

// 清理定时器
onBeforeUnmount(() => {
  if (loginCountdownTimer) clearInterval(loginCountdownTimer)
  if (regCountdownTimer) clearInterval(regCountdownTimer)
})
</script>

<template>
  <n-tabs v-model:value="activeTab" size="large" justify-content="space-evenly" animated>
    <!-- 登录页 -->
    <n-tab-pane name="signin" tab="登录">
      <div class="login-container">
        <div class="login-type-switch">
          <n-button
            :type="loginType === 'password' ? 'primary' : 'default'"
            quaternary
            @click="loginType = 'password'"
          >
            密码登录
          </n-button>
          <n-button
            :type="loginType === 'code' ? 'primary' : 'default'"
            quaternary
            @click="loginType = 'code'"
          >
            验证码登录
          </n-button>
        </div>

        <!-- 密码登录 -->
        <n-form
          v-if="loginType === 'password'"
          ref="pwdLoginFormRef"
          :model="pwdLoginModel"
          :rules="pwdLoginRules"
        >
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

        <!-- 验证码登录 -->
        <n-form
          v-else
          ref="codeLoginFormRef"
          :model="codeLoginModel"
          :rules="codeLoginRules"
        >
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
      </div>
    </n-tab-pane>

    <!-- 注册页 -->
    <n-tab-pane name="signup" tab="注册">
      <div class="register-container">
        <n-form ref="registerFormRef" :model="registerModel" :rules="registerRules">
          <n-form-item label="邮箱：" path="email">
            <n-input
              round
              v-model:value="registerModel.email"
              placeholder="请输入您的电子邮箱"
              clearable
            />
          </n-form-item>
          <n-form-item label="验证码：" path="code">
            <div class="code-wrapper">
              <n-input-otp v-model:value="registerModel.code" />
              <n-button
                class="send-code-btn"
                strong
                secondary
                round
                :loading="regCodeBtn.loading"
                :disabled="regCodeBtn.disabled"
                @click="handleSendRegCode"
              >
                {{ regCodeBtn.text }}
              </n-button>
            </div>
          </n-form-item>
          <n-form-item label="密码：" path="password">
            <n-input
              round
              type="password"
              v-model:value="registerModel.password"
              placeholder="请输入密码（8-20位，含字母、数字、特殊符号）"
              show-password-on="click"
              clearable
            />
          </n-form-item>
          <n-form-item label="确认密码：" path="confirmPassword">
            <n-input
              round
              type="password"
              v-model:value="registerModel.confirmPassword"
              placeholder="请再次输入密码"
              show-password-on="click"
              clearable
            />
          </n-form-item>
          <n-button class="register-btn" type="primary" round @click="handleRegister">
            注册
          </n-button>
        </n-form>
      </div>
    </n-tab-pane>
  </n-tabs>
</template>

<style lang="scss" scoped>
// 公共容器样式
%form-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 400px;
  padding: 24px;
  box-sizing: border-box;

  .n-form {
    width: 100%;
    max-width: 360px;

    .n-form-item {
      margin-bottom: 20px;
    }

    .n-input {
      width: 100%;
    }
  }

  .login-btn,
  .register-btn {
    width: 100%;
    max-width: 360px;
    height: 40px;
    font-size: 16px;
    margin-top: 16px;
  }
}

// 验证码包装器样式
%code-wrapper {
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

.login-container {
  @extend %form-container;

  .code-wrapper {
    @extend %code-wrapper;
  }

  .login-type-switch {
    display: flex;
    justify-content: center;
    gap: 24px;
    margin-bottom: 24px;
  }
}

.register-container {
  @extend %form-container;

  .code-wrapper {
    @extend %code-wrapper;
  }
}
</style>
