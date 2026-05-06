<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>成绩管理</span>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索学号、姓名、课程名"
          style="width: 280px"
          clearable
          @clear="loadData"
          @keyup.enter="loadData"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" min-width="150" />
        <el-table-column prop="courseCode" label="课程代码" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="150" />
        <el-table-column prop="credit" label="学分" width="70" align="center" />
        <el-table-column prop="score" label="成绩" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.score !== null" :type="getScoreType(row.score)">{{ row.score }}</el-tag>
            <span v-else class="text-gray">未录入</span>
          </template>
        </el-table-column>
        <el-table-column prop="gradeLevel" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gradeLevel" :type="getGradeType(row.gradeLevel)" size="small">{{ row.gradeLevel }}</el-tag>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleScore(row)">
              {{ row.score !== null ? '修改' : '录入' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 成绩录入对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="成绩录入"
      width="400px"
      destroy-on-close
    >
      <div class="score-info">
        <p><strong>学生：</strong>{{ currentRow?.studentNo }} - {{ currentRow?.studentName }}</p>
        <p><strong>课程：</strong>{{ currentRow?.courseCode }} - {{ currentRow?.courseName }}</p>
      </div>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="60px"
      >
        <el-form-item label="成绩" prop="score">
          <el-input-number 
            v-model="form.score" 
            :min="0" 
            :max="100" 
            :precision="1"
            style="width: 100%" 
            placeholder="请输入成绩 (0-100)"
          />
        </el-form-item>
        <div class="grade-preview" v-if="form.score !== null">
          <span>等级预览：</span>
          <el-tag :type="getGradeType(calculateGrade(form.score))">{{ calculateGrade(form.score) }}</el-tag>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const searchKeyword = ref('')
const formRef = ref(null)
const currentRow = ref(null)

const form = reactive({
  score: null
})

const rules = {
  score: [{ required: true, message: '请输入成绩', trigger: 'blur' }]
}

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 60) return 'primary'
  return 'danger'
}

const getGradeType = (grade) => {
  const types = { '优秀': 'success', '良好': 'primary', '中等': 'warning', '及格': 'info', '不及格': 'danger' }
  return types[grade] || 'info'
}

const calculateGrade = (score) => {
  if (score >= 90) return '优秀'
  if (score >= 80) return '良好'
  if (score >= 70) return '中等'
  if (score >= 60) return '及格'
  return '不及格'
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    const res = await request.get('/enrollments', { params })
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleScore = (row) => {
  currentRow.value = row
  form.score = row.score
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      await request.put(`/enrollments/${currentRow.value.id}/score`, { score: form.score })
      ElMessage.success('成绩录入成功')
      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('提交失败:', error)
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.text-gray {
  color: #909399;
  font-size: 13px;
}

.score-info {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.score-info p {
  margin: 8px 0;
  color: #606266;
}

.grade-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #f0f9eb;
  border-radius: 8px;
  margin-top: 15px;
}
</style>
