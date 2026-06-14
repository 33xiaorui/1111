<template>
  <ResearcherDashboard v-if="userStore.isResearcher" />
  <CollegeDashboard v-else-if="userStore.isCollegeAdmin" />
  <SchoolDashboard v-else-if="userStore.isSchoolAdmin" />
  <FinanceDashboard v-else-if="userStore.isFinance" />
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import ResearcherDashboard from './dashboard/ResearcherDashboard.vue'
import CollegeDashboard from './dashboard/CollegeDashboard.vue'
import SchoolDashboard from './dashboard/SchoolDashboard.vue'
import FinanceDashboard from './dashboard/FinanceDashboard.vue'

const userStore = useUserStore()
</script>
