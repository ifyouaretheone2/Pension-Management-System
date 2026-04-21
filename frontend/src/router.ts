import { createRouter, createWebHistory } from 'vue-router'
import ResidentsPage from './views/ResidentsPage.vue'
import StaffPage from './views/StaffPage.vue'
import ActivitiesPage from './views/ActivitiesPage.vue'
import CarePlansPage from './views/CarePlansPage.vue'
import CareExecutionsPage from './views/CareExecutionsPage.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/residents' },
    { path: '/residents', component: ResidentsPage },
    { path: '/staff', component: StaffPage },
    { path: '/activities', component: ActivitiesPage },
    { path: '/care-plans', component: CarePlansPage },
    { path: '/care-executions', component: CareExecutionsPage },
  ],
})

