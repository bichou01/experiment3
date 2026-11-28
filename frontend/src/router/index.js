
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
 { path: '/products/:id/edit', component: () => import('../pages/ProductForm.vue') },
  {
    path: '/',
    name: 'Dashboard',
    component: () => import('../pages/Dashboard.vue')
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('../pages/Products.vue')
  },
  {
    path: '/products/new',
    name: 'AddProduct',
    component: () => import('../pages/ProductForm.vue')
  },
  {
    path: '/products/:id',
    name: 'ProductDetails',
    component: () => import('../pages/ProductDetails.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
