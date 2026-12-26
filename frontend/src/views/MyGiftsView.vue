<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api/client.js'

const sent = ref([])
const received = ref([])
const error = ref('')

async function load() {
  try {
    ;[sent.value, received.value] = await Promise.all([
      api('/api/gifts/sent'),
      api('/api/gifts/received'),
    ])
  } catch (e) {
    error.value = e.message
  }
}

async function markReceived(gift) {
  try {
    await api(`/api/gifts/${gift.id}/received`, { method: 'POST' })
    await load()
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>

<template>
  <section>
    <h1>我的禮物</h1>
    <p v-if="error" class="error">{{ error }}</p>

    <h2>我收到的</h2>
    <p v-if="!received.length" class="muted">還沒有人認領你的心願。</p>
    <div class="grid">
      <article v-for="gift in received" :key="gift.id" class="card">
        <div class="card-head">
          <h3>{{ gift.itemTitle }}</h3>
          <span class="tag">{{ gift.status === 'RECEIVED' ? '已確認收到' : '已認領' }}</span>
        </div>
        <p class="muted">送禮者：{{ gift.senderName }}</p>
        <p v-if="gift.message">「{{ gift.message }}」</p>
        <button v-if="gift.status !== 'RECEIVED'" class="btn primary" @click="markReceived(gift)">
          我收到了
        </button>
      </article>
    </div>

    <h2>我送出的</h2>
    <p v-if="!sent.length" class="muted">還沒有送出禮物，去瀏覽大家的心願吧。</p>
    <div class="grid">
      <article v-for="gift in sent" :key="gift.id" class="card">
        <div class="card-head">
          <h3>{{ gift.itemTitle }}</h3>
          <span class="tag">{{ gift.status === 'RECEIVED' ? '對方已收到' : '已認領' }}</span>
        </div>
        <p class="muted">送給 {{ gift.receiverName }}{{ gift.anonymous ? '（匿名）' : '' }}</p>
        <p v-if="gift.message">「{{ gift.message }}」</p>
      </article>
    </div>
  </section>
</template>
