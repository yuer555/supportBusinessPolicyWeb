<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const navigateToLuggage = () => {
  router.push('/luggage')
}
</script>

<template>
  <div class="home-container">
    <el-card class="welcome-card">
      <template #header>
        <h2>欢迎使用行李报价管理系统</h2>
      </template>
      <div class="card-content">
        <p>这是一个专业的机票行李报价管理系统，支持以下功能：</p>
        <ul class="feature-list">
          <li>查询和管理行李报价信息</li>
          <li>支持记件和记重两种计量方式</li>
          <li>批量操作和单项管理</li>
          <li>价格策略校验和冲突检测</li>
        </ul>
        <el-button type="primary" size="large" @click="navigateToLuggage">
          进入行李报价管理
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.home-container {
  max-width: 800px;
  margin: 40px auto;
  padding: 20px;
}

.welcome-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-content {
  padding: 20px;
}

.card-content p {
  font-size: 16px;
  color: #606266;
  margin-bottom: 20px;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 20px 0;
}

.feature-list li {
  padding: 10px 0;
  color: #606266;
  font-size: 14px;
}

.feature-list li::before {
  content: '✓';
  color: #67c23a;
  font-weight: bold;
  margin-right: 10px;
}
</style>
