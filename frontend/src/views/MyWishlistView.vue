<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api/client.js'

const items = ref([])
const error = ref('')
const editingId = ref(null)
const form = ref(emptyForm())

function emptyForm() {
  return { title: '', description: '', priceRange: '', productUrl: '', occasion: '' }
}

const statusLabel = { OPEN: '開放認領', CLAIMED: '已被認領', FULFILLED: '已收到' }

async function load() {
  try {
    items.value = await api('/api/items/mine')
  } catch (e) {
    error.value = e.message
  }
}

async function submit() {
  error.value = ''
  try {
    if (editingId.value) {
      await api(`/api/items/${editingId.value}`, { method: 'PUT', body: JSON.stringify(form.value) })
    } else {
      await api('/api/items', { method: 'POST', body: JSON.stringify(form.value) })
    }
    form.value = emptyForm()
    editingId.value = null
    await load()
  } catch (e) {
    error.value = e.message
  }
}

function edit(item) {
  editingId.value = item.id
  form.value = {
    title: item.title,
    description: item.description || '',
    priceRange: item.priceRange || '',
    productUrl: item.productUrl || '',
    occasion: item.occasion || '',
  }
}

async function remove(item) {
  if (!confirm(`確定刪除「${item.title}」？`)) return
  try {
    await api(`/api/items/${item.id}`, { method: 'DELETE' })
    await load()
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>

<template>
  <section>
    <h1>我的心願清單</h1>
    <div class="card">
      <h2>{{ editingId ? '編輯心願' : '新增心願' }}</h2>
      <form @submit.prevent="submit">
        <label>想要的禮物
          <input v-model="form.title" required maxlength="120" placeholder="例如：手沖咖啡濾杯組" />
        </label>
        <label>說明
          <textarea v-model="form.description" rows="2" maxlength="1000" placeholder="顏色、款式、為什麼想要…" />
        </label>
        <div class="row">
          <label class="grow">價格範圍
            <input v-model="form.priceRange" maxlength="50" placeholder="NT$800-1,200" />
          </label>
          <label class="grow">場合
            <input v-model="form.occasion" maxlength="50" placeholder="生日 / 聖誕節 / 入厝" />
          </label>
        </div>
        <label>參考連結（選填）
          <input v-model="form.productUrl" maxlength="500" placeholder="https://…" />
        </label>
        <p v-if="error" class="error">{{ error }}</p>
        <div class="row">
          <button class="btn primary">{{ editingId ? '儲存修改' : '加入清單' }}</button>
          <button v-if="editingId" type="button" class="btn ghost" @click="editingId = null; form = emptyForm()">取消編輯</button>
        </div>
      </form>
    </div>

    <p v-if="!items.length" class="muted">還沒有心願，先新增第一個吧。</p>
    <div class="grid">
      <article v-for="item in items" :key="item.id" class="card">
        <div class="card-head">
          <h2>{{ item.title }}</h2>
          <span class="tag">{{ statusLabel[item.status] }}</span>
        </div>
        <p class="muted">{{ item.occasion }}<span v-if="item.priceRange"> · {{ item.priceRange }}</span></p>
        <p v-if="item.description">{{ item.description }}</p>
        <div v-if="item.status === 'OPEN'" class="row">
          <button class="btn ghost" @click="edit(item)">編輯</button>
          <button class="btn ghost danger" @click="remove(item)">刪除</button>
        </div>
      </article>
    </div>
  </section>
</template>
