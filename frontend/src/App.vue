<template>
  <div class="layout">
    <header class="topbar">
      <div class="brand">养老管理（无数据库示例）</div>
      <nav class="nav">
        <RouterLink to="/residents" class="link">老人档案</RouterLink>
        <RouterLink to="/staff" class="link">员工管理</RouterLink>
        <RouterLink to="/activities" class="link">活动管理</RouterLink>
        <RouterLink to="/care-plans" class="link">护理计划</RouterLink>
        <RouterLink to="/care-executions" class="link">执行记录</RouterLink>
      </nav>
    </header>

    <main class="content">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  background: #0b1220;
  color: #e7eefc;
}
.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-bottom: 1px solid rgba(231, 238, 252, 0.12);
  background: rgba(11, 18, 32, 0.75);
  backdrop-filter: blur(10px);
}
.brand {
  font-weight: 700;
  letter-spacing: 0.2px;
}
.nav {
  display: flex;
  gap: 10px;
}
.link {
  padding: 8px 10px;
  border-radius: 10px;
  color: #cfe0ff;
  text-decoration: none;
  border: 1px solid rgba(231, 238, 252, 0.12);
}
.link.router-link-active {
  background: rgba(96, 165, 250, 0.2);
  border-color: rgba(96, 165, 250, 0.45);
  color: #ffffff;
}
.content {
  padding: 18px;
  max-width: 1100px;
  margin: 0 auto;
}
</style>
