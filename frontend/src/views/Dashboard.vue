<template>
  <div class="dashboard">
    <div class="welcome-section">
      <h1>欢迎回来，{{ userStore.user?.nickname || userStore.user?.username }}！</h1>
      <p>学生信息管理系统 - 高效管理班级、学生、课程和成绩</p>
    </div>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card stat-classes" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.classCount }}</h3>
              <p>班级总数</p>
            </div>
            <el-icon :size="48" class="stat-icon"><OfficeBuilding /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-students" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.studentCount }}</h3>
              <p>学生总数</p>
            </div>
            <el-icon :size="48" class="stat-icon"><User /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-courses" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.courseCount }}</h3>
              <p>课程总数</p>
            </div>
            <el-icon :size="48" class="stat-icon"><Reading /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-enrollments" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.enrollmentCount }}</h3>
              <p>选课记录</p>
            </div>
            <el-icon :size="48" class="stat-icon"><List /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <div class="action-item action-primary" @click="$router.push('/classes')">
              <el-icon :size="28"><OfficeBuilding /></el-icon>
              <span>班级管理</span>
            </div>
            <div class="action-item action-success" @click="$router.push('/students')">
              <el-icon :size="28"><User /></el-icon>
              <span>学生管理</span>
            </div>
            <div class="action-item action-warning" @click="$router.push('/courses')">
              <el-icon :size="28"><Reading /></el-icon>
              <span>课程管理</span>
            </div>
            <div class="action-item action-danger" @click="$router.push('/scores')">
              <el-icon :size="28"><EditPen /></el-icon>
              <span>成绩管理</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>系统信息</span>
            </div>
          </template>
          <div class="system-info">
            <div class="info-item">
              <span class="label">系统名称：</span>
              <span class="value">学生信息管理系统</span>
            </div>
            <div class="info-item">
              <span class="label">版本号：</span>
              <span class="value">v1.0.0</span>
            </div>
            <div class="info-item">
              <span class="label">技术栈：</span>
              <span class="value">Vue 3 + Spring Boot + MyBatis</span>
            </div>
            <div class="info-item">
              <span class="label">当前用户：</span>
              <span class="value">{{ userStore.user?.username }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { OfficeBuilding, User, Reading, List, EditPen } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()

const stats = ref({
  classCount: 0,
  studentCount: 0,
  courseCount: 0,
  enrollmentCount: 0
})

const loadStats = async () => {
  try {
    const [classRes, studentRes, courseRes, enrollRes] = await Promise.all([
      request.get('/classes'),
      request.get('/students'),
      request.get('/courses'),
      request.get('/enrollments')
    ])
    stats.value = {
      classCount: classRes.data?.length || 0,
      studentCount: studentRes.data?.length || 0,
      courseCount: courseRes.data?.length || 0,
      enrollmentCount: enrollRes.data?.length || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard {
  padding: 10px;
}

.welcome-section {
  margin-bottom: 30px;
}

.welcome-section h1 {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.welcome-section p {
  font-size: 14px;
  color: #909399;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  overflow: hidden;
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}

.stat-info h3 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
}

.stat-info p {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  opacity: 0.8;
}

.stat-classes .stat-info h3 { color: #409eff; }
.stat-classes .stat-icon { color: #409eff; }

.stat-students .stat-info h3 { color: #67c23a; }
.stat-students .stat-icon { color: #67c23a; }

.stat-courses .stat-info h3 { color: #e6a23c; }
.stat-courses .stat-icon { color: #e6a23c; }

.stat-enrollments .stat-info h3 { color: #f56c6c; }
.stat-enrollments .stat-icon { color: #f56c6c; }

.info-card {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  gap: 10px;
}

.action-item span {
  font-size: 14px;
  font-weight: 500;
}

.action-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.action-primary {
  background: linear-gradient(135deg, #e8f4ff 0%, #d4e8ff 100%);
  color: #409eff;
}

.action-primary:hover {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #fff;
}

.action-success {
  background: linear-gradient(135deg, #e8fff0 0%, #d4f7e2 100%);
  color: #67c23a;
}

.action-success:hover {
  background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%);
  color: #fff;
}

.action-warning {
  background: linear-gradient(135deg, #fff8e8 0%, #ffefd4 100%);
  color: #e6a23c;
}

.action-warning:hover {
  background: linear-gradient(135deg, #e6a23c 0%, #cf9236 100%);
  color: #fff;
}

.action-danger {
  background: linear-gradient(135deg, #fff0f0 0%, #ffd9d9 100%);
  color: #f56c6c;
}

.action-danger:hover {
  background: linear-gradient(135deg, #f56c6c 0%, #dd6161 100%);
  color: #fff;
}

.system-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-item .label {
  width: 100px;
  color: #909399;
}

.info-item .value {
  color: #303133;
  font-weight: 500;
}
</style>
