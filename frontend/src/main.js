import { createApp } from 'vue'
import { createRouter, createWebHashHistory } from 'vue-router'
import App from './App.vue'
import BrowseView from './views/BrowseView.vue'
import MyWishlistView from './views/MyWishlistView.vue'
import MyGiftsView from './views/MyGiftsView.vue'
import LoginView from './views/LoginView.vue'
import MyEventsView from './views/MyEventsView.vue'
import EventView from './views/EventView.vue'
import { getToken } from './api/client.js'
import './style.css'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', component: BrowseView },
    { path: '/my-wishlist', component: MyWishlistView, meta: { auth: true } },
    { path: '/my-gifts', component: MyGiftsView, meta: { auth: true } },
    { path: '/login', component: LoginView },
    { path: '/my-events', component: MyEventsView, meta: { auth: true } },
    { path: '/event/:code', component: EventView },
  ],
})

router.beforeEach((to) => {
  if (to.meta.auth && !getToken()) return '/login'
})

createApp(App).use(router).mount('#app')
