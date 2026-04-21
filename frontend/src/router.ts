import { createRouter, createWebHistory } from 'vue-router'
import ResidentsPage from './views/ResidentsPage.vue'
import StaffPage from './views/StaffPage.vue'
import ActivitiesPage from './views/ActivitiesPage.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/residents' },
    { path: '/residents', component: ResidentsPage },
    { path: '/staff', component: StaffPage },
    { path: '/activities', component: ActivitiesPage },
  ],
})

