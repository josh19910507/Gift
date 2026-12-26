<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearAuth, getUser } from './api/client.js'

const route = useRoute()
const router = useRouter()
const user = ref(getUser())

watch(() => route.fullPath, () => {
  user.value = getUser()
})

const isLoggedIn = computed(() => !!user.value)

function logout() {
  clearAuth()
  user.value = null
  router.push('/')
}
</script>

<template>
  <header class="topbar">
    <RouterLink to="/" class="logo">🎁 送禮媒合</RouterLink>
    <nav>
      <RouterLink to="/">瀏覽心願</RouterLink>
      <RouterLink v-if="isLoggedIn" to="/my-wishlist">我的心願</RouterLink>
      <RouterLink v-if="isLoggedIn" to="/my-gifts">我的禮物</RouterLink>
      <RouterLink v-if="isLoggedIn" to="/my-events">我的邀請</RouterLink>
      <span v-if="isLoggedIn" class="user-name">{{ user.displayName }}</span>
      <button v-if="isLoggedIn" class="btn ghost" @click="logout">登出</button>
      <RouterLink v-else to="/login" class="btn">登入 / 註冊</RouterLink>
    </nav>
  </header>
  <main class="container">
    <RouterView />
  </main>
</template>
