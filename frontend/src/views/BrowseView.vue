<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, getToken, getUser } from '../api/client.js'

const router = useRouter()
const items = ref([])
const error = ref('')
const loading = ref(true)
const me = getUser()

const dialogItem = ref(null)
const giftForm = ref({ anonymous: true, message: '' })
const sending = ref(false)
const notice = ref('')

async function load() {
  loading.value = true
  try {
    items.value = await api('/api/items/browse')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function openSend(item) {
  if (!getToken()) {
    router.push('/login')
    return
  }
  dialogItem.value = item
  giftForm.value = { anonymous: true, message: '' }
  error.value = ''
}

async function sendGift() {
  sending.value = true
  try {
    await api(`/api/gifts/send/${dialogItem.value.id}`, {
      method: 'POST',
      body: JSON.stringify(giftForm.value),
    })
    notice.value = `已認領「${dialogItem.value.title}」，謝謝你的心意！`
    dialogItem.value = null
    await load()
  } catch (e) {
    error.value = e.message
  } finally {
    sending.value = false
  }
}

onMounted(load)
</script>

<template>
  <section>
    <h1>大家的心願清單</h1>
    <p class="muted">看到想送的禮物就認領它，可以選擇匿名，對方只會收到你的祝福訊息。</p>
    <p v-if="notice" class="notice">{{ notice }}</p>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="loading" class="muted">載入中…</p>
    <p v-else-if="!items.length" class="muted">目前沒有開放中的心願。</p>
    <div class="grid">
      <article v-for="item in items" :key="item.id" class="card">
        <div class="card-head">
          <h2>{{ item.title }}</h2>
          <span v-if="item.occasion" class="tag">{{ item.occasion }}</span>
        </div>
        <p class="muted">來自 {{ item.ownerName }}<span v-if="item.priceRange"> · {{ item.priceRange }}</span></p>
        <p v-if="item.description">{{ item.description }}</p>
        <p v-if="item.productUrl"><a :href="item.productUrl" target="_blank" rel="noopener">參考連結</a></p>
        <button
          class="btn primary"
          :disabled="me && me.id === item.ownerId"
          @click="openSend(item)"
        >
          {{ me && me.id === item.ownerId ? '這是你的心願' : '我要送這個' }}
        </button>
      </article>
    </div>

    <div v-if="dialogItem" class="overlay" @click.self="dialogItem = null">
      <div class="card dialog">
        <h2>送出「{{ dialogItem.title }}」</h2>
        <p class="muted">收禮者：{{ dialogItem.ownerName }}</p>
        <label class="check">
          <input v-model="giftForm.anonymous" type="checkbox" />
          匿名送禮（對方不會知道是你）
        </label>
        <label>祝福訊息
          <textarea v-model="giftForm.message" rows="3" maxlength="1000" placeholder="寫一句話給對方吧" />
        </label>
        <div class="row">
          <button class="btn ghost" @click="dialogItem = null">取消</button>
          <button class="btn primary" :disabled="sending" @click="sendGift">
            {{ sending ? '送出中…' : '確認認領' }}
          </button>
        </div>
      </div>
    </div>
  </section>
</template>
