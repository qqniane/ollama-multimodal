<template>
  <div id="app">
    <AppHeader v-if="showHeader" />
    <main :class="{ 'has-header': showHeader }">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from './components/AppHeader.vue'

const route = useRoute()
const showHeader = computed(() => route.path !== '/login')
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: 'Helvetica Neue', Arial, sans-serif; background: #f5f7fa; }
#app { min-height: 100vh; }
main { padding: 20px; }
main.has-header { padding-top: 80px; max-width: 1400px; margin: 0 auto; }
</style>
