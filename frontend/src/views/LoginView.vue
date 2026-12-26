<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, saveAuth } from '../api/client.js'

const router = useRouter()
const mode = ref('login')
const form = ref({ email: '', displayName: '', password: '' })
const error = ref('')
const busy = ref(false)

async function submit() {
  error.value = ''
  busy.value = true
  try {
    const path = mode.value === 'login' ? '/api/auth/login' : '/api/auth/register'
    const body = mode.value === 'login'
      ? { email: form.value.email, password: form.value.password }
      : form.value
    const data = await api(path, { method: 'POST', body: JSON.stringify(body) })
    saveAuth(data.token, data.user)
    router.push('/my-wishlist')
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <section class="card narrow">
    <h1>{{ mode === 'login' ? '登入' : '註冊' }}</h1>
    <form @submit.prevent="submit">
      <label v-if="mode === 'register'">暱稱
        <input v-model="form.displayName" required maxlength="50" placeholder="大家會看到的名字" />
      </label>
      <label>Email
        <input v-model="form.email" type="email" required placeholder="you@example.com" />
      </label>
      <label>密碼
        <input v-model="form.password" type="password" required minlength="8" placeholder="至少 8 個字元" />
      </label>
      <p v-if="error" class="error">{{ error }}</p>
      <button class="btn primary full" :disabled="busy">{{ busy ? '處理中…' : (mode === 'login' ? '登入' : '註冊') }}</button>
    </form>
    <p class="muted center">
      <a href="#" @click.prevent="mode = mode === 'login' ? 'register' : 'login'">
        {{ mode === 'login' ? '還沒有帳號？註冊一個' : '已有帳號？直接登入' }}
      </a>
    </p>
    <p class="muted center">示範帳號：mei@example.com / demo1234</p>
  </section>
</template>
