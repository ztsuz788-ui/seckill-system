import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },

  // 客户端
  {
    path: '/products',
    name: 'ProductList',
    component: () => import('../views/ProductList.vue')
  },
  {
    path: '/products/:id',
    name: 'ProductDetail',
    component: () => import('../views/ProductDetail.vue')
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/OrderList.vue')
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('../views/OrderDetail.vue')
  },

  // 管理端
  {
    path: '/admin/products',
    name: 'ProductManage',
    component: () => import('../views/ProductManage.vue')
  },
  {
    path: '/admin/activities',
    name: 'ActivityManage',
    component: () => import('../views/ActivityManage.vue')
  },
  {
    path: '/admin/activities/:id/products',
    name: 'ActivityProductManage',
    component: () => import('../views/ActivityProductManage.vue')
  },

  // 默认进入客户端商品列表
  {
    path: '/',
    redirect: '/products'
  },

  // 404
  {
    path: '/:pathMatch(.*)*',
    redirect: '/products'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router