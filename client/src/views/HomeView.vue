<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const navigateTo = (path: string) => {
  router.push(path)
}
</script>

<template>
  <div class="home-container">
    <!-- 欢迎标题 -->
    <div class="welcome-header">
      <h1>欢迎使用行李报价管理系统</h1>
      <p class="subtitle">选择功能模块开始使用</p>
    </div>

    <!-- 导航卡片网格 -->
    <el-row :gutter="20" class="navigation-grid">
      <!-- 行李报价管理卡片 (旧版) -->
      <el-col :xs="24" :sm="12" :md="12" :lg="12">
        <el-card class="navigation-card" shadow="hover" @click="navigateTo('/luggage')">
          <div class="card-header">
            <h2>行李报价管理</h2>
          </div>
          <div class="card-description">
            <p>查询和管理行李报价信息,支持批量操作和单项管理</p>
          </div>
          <div class="card-features">
            <ul>
              <li>行李报价信息管理</li>
              <li>批量操作支持</li>
              <li>单项精细化管理</li>
            </ul>
          </div>
          <div class="card-footer">
            <el-button type="primary" text>进入管理</el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 行李计价规则卡片 (新版) -->
      <el-col :xs="24" :sm="12" :md="12" :lg="12">
        <el-card class="navigation-card" shadow="hover" @click="navigateTo('/luggage/baggage-pricing')">
          <div class="card-header">
            <h2>行李计价规则</h2>
            <el-tag type="success" size="small" class="new-badge">最新版</el-tag>
          </div>
          <div class="card-description">
            <p>最新重构的行李计价系统,支持记件和记重两种计量方式,提供价格策略校验和冲突检测</p>
          </div>
          <div class="card-features">
            <ul>
              <li>记件和记重计量方式</li>
              <li>价格策略校验</li>
              <li>冲突检测功能</li>
            </ul>
          </div>
          <div class="card-footer">
            <el-button type="primary" text>进入管理</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 40px auto;
  padding: 20px;
}

.welcome-header {
  text-align: center;
  margin-bottom: 40px;
}

.welcome-header h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
  font-weight: 600;
}

.subtitle {
  font-size: 16px;
  color: #909399;
}

.navigation-grid {
  margin-top: 30px;
}

.navigation-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 100%;
  min-height: 280px;
}

.navigation-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.card-header h2 {
  font-size: 22px;
  color: #303133;
  margin: 0;
  font-weight: 600;
}

.new-badge {
  margin-left: 10px;
}

.card-description {
  margin-bottom: 20px;
}

.card-description p {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

.card-features {
  margin-bottom: 20px;
}

.card-features ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.card-features li {
  padding: 8px 0;
  color: #606266;
  font-size: 14px;
  display: flex;
  align-items: center;
}

.card-features li::before {
  content: '✓';
  color: #67c23a;
  font-weight: bold;
  margin-right: 10px;
  font-size: 16px;
}

.card-footer {
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .home-container {
    padding: 15px;
  }

  .welcome-header h1 {
    font-size: 24px;
  }

  .subtitle {
    font-size: 14px;
  }

  .navigation-card {
    margin-bottom: 20px;
  }
}
</style>
