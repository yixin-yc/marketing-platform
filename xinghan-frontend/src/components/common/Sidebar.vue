<template>
  <aside class="sidebar" :class="{ collapsed }">
    <div class="logo">
      <slot name="logo" />
    </div>
    <slot name="menu" />
  </aside>
</template>

<script setup>
defineProps({
  collapsed: {
    type: Boolean,
    default: false
  }
})
</script>

<style scoped>
.sidebar {
  width: 220px;
  height: 100vh;
  background: #001529;
  transition: width 0.3s ease;
  overflow: hidden;
}

.sidebar.collapsed {
  width: 64px;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
</style>