<template>
  <div class="admin-nav card">
    <router-link to="/admin/overview" class="admin-link">总览</router-link>
    <router-link to="/admin/content" class="admin-link">内容管理</router-link>
    <router-link to="/admin/users" class="admin-link">用户管理</router-link>
    <router-link to="/admin/messages" class="admin-link">消息管理</router-link>
    <router-link to="/admin/reports" class="admin-link">举报审核</router-link>
  </div>
</template>

<style scoped>
.admin-nav {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  padding: 14px 16px;
  margin-bottom: 20px;
}

.admin-link {
  padding: 8px 14px;
  border-radius: 999px;
  color: #6a5c4c;
  background: rgba(206, 151, 88, 0.08);
  transition: all 0.2s ease;
}

.admin-link:hover,
.admin-link.router-link-active {
  color: #8c4c1e;
  background: rgba(206, 151, 88, 0.18);
}
</style>
