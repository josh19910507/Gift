<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../api/client.js'

const route = useRoute()
const event = ref(null)
const error = ref('')
const loading = ref(true)
const submitted = ref(false)
const form = ref({ guestName: '', attending: true, headcount: 1, dietary: '', message: '' })

async function load() {
  try {
    event.value = await api(`/api/events/public/${route.params.code}`)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function submit() {
  error.value = ''
  try {
    await api(`/api/events/public/${route.params.code}/rsvp`, {
      method: 'POST',
      body: JSON.stringify(form.value),
    })
    submitted.value = true
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>

<template>
  <section>
    <p v-if="loading" class="muted center">載入邀請中…（伺服器喚醒可能需要一點時間）</p>
    <p v-else-if="error && !event" class="error center">{{ error }}</p>

    <template v-else-if="event">
      <div class="card center">
        <p class="muted">🏠 {{ event.hostName }} 邀請你來新家玩</p>
        <h1>{{ event.title }}</h1>
        <p>📅 {{ event.eventDate }}<template v-if="event.eventTime"> {{ event.eventTime }}</template></p>
        <p v-if="event.location">📍 {{ event.location }}</p>
        <p v-if="event.description">{{ event.description }}</p>
        <p v-if="event.rsvpDeadline" class="muted">請於 {{ event.rsvpDeadline }} 前回覆</p>
      </div>

      <div v-if="submitted" class="card center">
        <h2>回覆成功，謝謝你！</h2>
        <p class="muted">{{ form.attending ? '到時候見，期待一起慶祝新家 🎉' : '沒關係，下次再約！' }}</p>
      </div>

      <div v-else class="card">
        <h2>回覆參加</h2>
        <p v-if="error" class="error">{{ error }}</p>
        <form @submit.prevent="submit">
          <label>你的名字
            <input v-model="form.guestName" required maxlength="50" placeholder="讓主辦人知道你是誰" />
          </label>
          <div class="row">
            <label class="check grow">
              <input v-model="form.attending" type="radio" :value="true" /> 我會去 🎉
            </label>
            <label class="check grow">
              <input v-model="form.attending" type="radio" :value="false" /> 無法參加
            </label>
          </div>
          <template v-if="form.attending">
            <div class="row">
              <label class="grow">參加人數（含自己）
                <input v-model.number="form.headcount" type="number" min="1" max="20" required />
              </label>
              <label class="grow">飲食需求（可不填）
                <input v-model="form.dietary" maxlength="200" placeholder="例如：吃素、不吃牛" />
              </label>
            </div>
          </template>
          <label>想說的話（可不填）
            <textarea v-model="form.message" rows="2" maxlength="1000" placeholder="恭喜新家！" />
          </label>
          <button class="btn primary full" type="submit">送出回覆</button>
        </form>
      </div>

      <div v-if="event.wishlist?.length" class="card">
        <h2>🎁 {{ event.hostName }} 的入厝心願清單</h2>
        <p class="muted">想送禮的話可以從這裡挑，登入後就能認領，不會跟別人重複。</p>
        <ul>
          <li v-for="item in event.wishlist" :key="item.id">
            <strong>{{ item.title }}</strong>
            <span v-if="item.priceRange" class="muted">・{{ item.priceRange }}</span>
            <span v-if="item.description" class="muted">・{{ item.description }}</span>
          </li>
        </ul>
        <RouterLink to="/" class="btn primary">去認領禮物</RouterLink>
      </div>
    </template>
  </section>
</template>
