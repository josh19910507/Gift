<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api/client.js'

const events = ref([])
const error = ref('')
const notice = ref('')
const form = ref(emptyForm())
const rsvpsByEvent = ref({})
const openEventId = ref(null)

function emptyForm() {
  return { title: '', eventDate: '', eventTime: '', location: '', description: '', rsvpDeadline: '' }
}

function shareLink(event) {
  return `${location.origin}${location.pathname}#/event/${event.code}`
}

async function load() {
  try {
    events.value = await api('/api/events/mine')
  } catch (e) {
    error.value = e.message
  }
}

async function submit() {
  error.value = ''
  notice.value = ''
  try {
    const created = await api('/api/events', { method: 'POST', body: JSON.stringify(form.value) })
    form.value = emptyForm()
    await load()
    notice.value = `邀請已建立！分享連結：${shareLink(created)}`
  } catch (e) {
    error.value = e.message
  }
}

async function copyLink(event) {
  try {
    await navigator.clipboard.writeText(shareLink(event))
    notice.value = '分享連結已複製，貼給朋友就可以了。'
  } catch {
    notice.value = `分享連結：${shareLink(event)}`
  }
}

async function toggleRsvps(event) {
  if (openEventId.value === event.id) {
    openEventId.value = null
    return
  }
  openEventId.value = event.id
  try {
    rsvpsByEvent.value[event.id] = await api(`/api/events/${event.id}/rsvps`)
  } catch (e) {
    error.value = e.message
  }
}

async function remove(event) {
  if (!confirm(`確定刪除「${event.title}」？朋友的回覆也會一起刪除。`)) return
  try {
    await api(`/api/events/${event.id}`, { method: 'DELETE' })
    await load()
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>

<template>
  <section>
    <h1>我的新家邀請</h1>
    <p class="muted">建立邀請後會產生專屬連結，朋友打開就能回覆參加與否，不用註冊。邀請頁也會顯示你開放中的心願清單。</p>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="notice" class="notice">{{ notice }}</p>

    <div class="card">
      <h2>建立邀請</h2>
      <form @submit.prevent="submit">
        <label>活動名稱
          <input v-model="form.title" required maxlength="120" placeholder="例如：銘忠的新家入厝趴" />
        </label>
        <div class="row">
          <label class="grow">日期
            <input v-model="form.eventDate" type="date" required />
          </label>
          <label class="grow">時間
            <input v-model="form.eventTime" maxlength="20" placeholder="例如：18:30" />
          </label>
        </div>
        <label>地點
          <input v-model="form.location" maxlength="300" placeholder="新家地址或集合地點" />
        </label>
        <label>邀請說明
          <textarea v-model="form.description" rows="3" maxlength="1000" placeholder="想跟朋友說的話、注意事項、停車資訊…" />
        </label>
        <label>回覆截止日（可不填）
          <input v-model="form.rsvpDeadline" type="date" />
        </label>
        <button class="btn primary" type="submit">建立邀請</button>
      </form>
    </div>

    <div v-for="event in events" :key="event.id" class="card">
      <div class="card-head">
        <h3>{{ event.title }}</h3>
        <span class="tag">{{ event.eventDate }}<template v-if="event.eventTime"> {{ event.eventTime }}</template></span>
      </div>
      <p v-if="event.location" class="muted">📍 {{ event.location }}</p>
      <p v-if="event.description">{{ event.description }}</p>
      <p class="muted">
        已回覆參加 {{ event.attendingCount }} 組、共 {{ event.attendingHeadcount }} 人
        <template v-if="event.declinedCount">；無法參加 {{ event.declinedCount }} 組</template>
        <template v-if="event.rsvpDeadline">；回覆截止 {{ event.rsvpDeadline }}</template>
      </p>
      <div class="row">
        <button class="btn primary" @click="copyLink(event)">複製分享連結</button>
        <button class="btn" @click="toggleRsvps(event)">
          {{ openEventId === event.id ? '收起名單' : '查看回覆名單' }}
        </button>
        <button class="btn danger" @click="remove(event)">刪除</button>
      </div>
      <div v-if="openEventId === event.id">
        <p v-if="!rsvpsByEvent[event.id]?.length" class="muted">還沒有人回覆。</p>
        <ul v-else>
          <li v-for="r in rsvpsByEvent[event.id]" :key="r.id">
            <strong>{{ r.guestName }}</strong>
            <template v-if="r.attending">：參加（{{ r.headcount }} 人）</template>
            <template v-else>：無法參加</template>
            <span v-if="r.dietary" class="muted">・飲食：{{ r.dietary }}</span>
            <span v-if="r.message" class="muted">・「{{ r.message }}」</span>
          </li>
        </ul>
      </div>
    </div>
    <p v-if="!events.length" class="muted center">還沒有邀請，用上面的表單建立第一個吧。</p>
  </section>
</template>
