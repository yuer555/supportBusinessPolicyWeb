import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
      meta: { title: '首页' },
    },
    // 行李报价管理路由
    {
      path: '/luggage',
      name: 'luggageList',
      component: () => import('../views/luggage/LuggageListView.vue'),
      meta: { title: '行李报价列表' },
    },
    {
      path: '/luggage/create',
      name: 'luggageCreate',
      component: () => import('../views/luggage/LuggageDetailView.vue'),
      meta: { title: '创建行李报价' },
    },
    {
      path: '/luggage/:id',
      name: 'luggageView',
      component: () => import('../views/luggage/LuggageDetailView.vue'),
      meta: { title: '查看行李报价' },
    },
    {
      path: '/luggage/edit/:id',
      name: 'luggageEdit',
      component: () => import('../views/luggage/LuggageDetailView.vue'),
      meta: { title: '编辑行李报价' },
    },
    // 行李计价管理路由 (新版本 - 重构)
    {
      path: '/luggage/baggage-pricing',
      name: 'baggagePricingList',
      component: () => import('../views/luggage/BaggagePricingListView.vue'),
      meta: { title: '行李计价规则列表' },
    },
    {
      path: '/luggage/baggage-pricing/create',
      name: 'baggagePricingCreate',
      component: () => import('../views/luggage/BaggagePricingDetailView.vue'),
      meta: { title: '创建行李计价规则' },
    },
    {
      path: '/luggage/baggage-pricing/:id',
      name: 'baggagePricingView',
      component: () => import('../views/luggage/BaggagePricingDetailView.vue'),
      meta: { title: '查看行李计价规则' },
    },
    {
      path: '/luggage/baggage-pricing/edit/:id',
      name: 'baggagePricingEdit',
      component: () => import('../views/luggage/BaggagePricingDetailView.vue'),
      meta: { title: '编辑行李计价规则' },
    },
  ],
})

export default router
