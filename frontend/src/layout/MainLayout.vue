<template>
  <div class="flex h-screen bg-[#F5F0E8]">
    <ParticleBackground />
    <Sidebar />
    <div class="flex-1 flex flex-col min-w-0 relative z-[1]">
      <Header />
      <main class="flex-1 overflow-y-auto p-6">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'
import ParticleBackground from '@/components/ParticleBackground.vue'
</script>
