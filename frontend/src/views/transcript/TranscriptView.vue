<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>成绩单查看</span>
        </div>
      </template>
      
      <!-- 查询区域 -->
      <div class="query-section">
        <el-radio-group v-model="queryType" @change="handleQueryTypeChange">
          <el-radio-button label="student">按学生查询</el-radio-button>
          <el-radio-button label="class">按班级查询</el-radio-button>
        </el-radio-group>
        
        <div class="query-select">
          <el-select 
            v-if="queryType === 'student'"
            v-model="selectedStudentId" 
            placeholder="请选择学生" 
            filterable 
            style="width: 300px"
            @change="loadTranscript"
          >
            <el-option v-for="s in studentList" :key="s.id" :label="`${s.studentNo} - ${s.name} (${s.className || '未分班'})`" :value="s.id" />
          </el-select>
          <el-select 
            v-else
            v-model="selectedClassId" 
            placeholder="请选择班级" 
            style="width: 300px"
            @change="loadClassTranscripts"
          >
            <el-option v-for="c in classList" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </div>
      </div>
      
      <!-- 成绩单内容 -->
      <div v-if="queryType === 'student' && transcript" class="transcript-content">
        <div class="transcript-header" ref="printArea">
          <h2>学生成绩单</h2>
          <div class="student-info">
            <el-descriptions :column="4" border>
              <el-descriptions-item label="学号">{{ transcript.studentNo }}</el-descriptions-item>
              <el-descriptions-item label="姓名">{{ transcript.studentName }}</el-descriptions-item>
              <el-descriptions-item label="班级">{{ transcript.className || '-' }}</el-descriptions-item>
              <el-descriptions-item label="专业">{{ transcript.major || '-' }}</el-descriptions-item>
            </el-descriptions>
          </div>
          
          <el-table :data="transcript.courses" stripe style="margin-top: 20px" class="print-table">
            <el-table-column prop="courseCode" label="课程代码" min-width="90" />
            <el-table-column prop="courseName" label="课程名称" min-width="120" />
            <el-table-column prop="credit" label="学分" min-width="50" align="center" />
            <el-table-column prop="teacher" label="教师" min-width="60" align="center" />
            <el-table-column prop="semester" label="学期" min-width="80" align="center" />
            <el-table-column prop="score" label="成绩" min-width="50" align="center">
              <template #default="{ row }">
                <span v-if="row.score !== null" :class="getScoreClass(row.score)">{{ row.score }}</span>
                <span v-else class="text-gray">未录入</span>
              </template>
            </el-table-column>
            <el-table-column prop="gradeLevel" label="等级" min-width="50" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.gradeLevel" :type="getGradeType(row.gradeLevel)" size="small">{{ row.gradeLevel }}</el-tag>
                <span v-else class="text-gray">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="gradePoint" label="绩点" min-width="50" align="center">
              <template #default="{ row }">
                {{ row.gradePoint !== null ? row.gradePoint : '-' }}
              </template>
            </el-table-column>
          </el-table>
          
          <div class="summary-section">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-statistic title="总学分" :value="transcript.totalCredit" />
              </el-col>
              <el-col :span="8">
                <el-statistic title="课程数" :value="transcript.courses?.length || 0" />
              </el-col>
              <el-col :span="8">
                <el-statistic title="GPA" :value="transcript.gpa" :precision="2">
                  <template #suffix>
                    <span style="font-size: 14px; color: #909399;">/ 4.0</span>
                  </template>
                </el-statistic>
              </el-col>
            </el-row>
          </div>
        </div>
        
        <div class="actions">
          <el-button type="primary" @click="handlePrint">
            <el-icon><Printer /></el-icon>打印成绩单
          </el-button>
        </div>
      </div>
      
      <!-- 班级成绩单 -->
      <div v-if="queryType === 'class' && classTranscripts.length > 0" class="class-transcripts">
        <el-table :data="classTranscripts" stripe>
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="studentName" label="姓名" width="100" />
          <el-table-column prop="className" label="班级" min-width="150" />
          <el-table-column label="课程数" width="80" align="center">
            <template #default="{ row }">{{ row.courses?.length || 0 }}</template>
          </el-table-column>
          <el-table-column prop="totalCredit" label="总学分" width="80" align="center" />
          <el-table-column prop="gpa" label="GPA" width="100" align="center">
            <template #default="{ row }">
              <span :class="getGpaClass(row.gpa)">{{ row.gpa?.toFixed(2) || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="viewStudentTranscript(row.studentId)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="!transcript && classTranscripts.length === 0" description="请选择学生或班级查看成绩单" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Printer } from '@element-plus/icons-vue'
import request from '@/utils/request'

const queryType = ref('student')
const studentList = ref([])
const classList = ref([])
const selectedStudentId = ref(null)
const selectedClassId = ref(null)
const transcript = ref(null)
const classTranscripts = ref([])

const getScoreClass = (score) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

const getGradeType = (grade) => {
  const types = { '优秀': 'success', '良好': 'primary', '中等': 'warning', '及格': 'info', '不及格': 'danger' }
  return types[grade] || 'info'
}

const getGpaClass = (gpa) => {
  if (gpa >= 3.5) return 'gpa-high'
  if (gpa >= 2.0) return 'gpa-medium'
  return 'gpa-low'
}

const loadStudentList = async () => {
  try {
    const res = await request.get('/students/simple')
    studentList.value = res.data || []
  } catch (error) {
    console.error('加载学生列表失败:', error)
  }
}

const loadClassList = async () => {
  try {
    const res = await request.get('/classes/simple')
    classList.value = res.data || []
  } catch (error) {
    console.error('加载班级列表失败:', error)
  }
}

const loadTranscript = async () => {
  if (!selectedStudentId.value) {
    transcript.value = null
    return
  }
  try {
    const res = await request.get(`/transcripts/student/${selectedStudentId.value}`)
    transcript.value = res.data
  } catch (error) {
    console.error('加载成绩单失败:', error)
  }
}

const loadClassTranscripts = async () => {
  if (!selectedClassId.value) {
    classTranscripts.value = []
    return
  }
  try {
    const res = await request.get(`/transcripts/class/${selectedClassId.value}`)
    classTranscripts.value = res.data || []
  } catch (error) {
    console.error('加载班级成绩单失败:', error)
  }
}

const handleQueryTypeChange = () => {
  transcript.value = null
  classTranscripts.value = []
  selectedStudentId.value = null
  selectedClassId.value = null
}

const viewStudentTranscript = (studentId) => {
  queryType.value = 'student'
  selectedStudentId.value = studentId
  loadTranscript()
}

const handlePrint = () => {
  window.print()
}

onMounted(() => {
  loadStudentList()
  loadClassList()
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

.query-section {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 25px;
}

.query-select {
  margin-top: 10px;
}

.transcript-content {
  padding: 20px 0;
}

.transcript-header h2 {
  text-align: center;
  margin-bottom: 20px;
  color: #303133;
}

.student-info {
  margin-bottom: 20px;
}

.summary-section {
  margin-top: 30px;
  padding: 25px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 12px;
}

.actions {
  margin-top: 20px;
  text-align: center;
}

.text-gray {
  color: #909399;
}

.score-excellent { color: #67c23a; font-weight: 600; }
.score-pass { color: #409eff; font-weight: 500; }
.score-fail { color: #f56c6c; font-weight: 600; }

.gpa-high { color: #67c23a; font-weight: 600; }
.gpa-medium { color: #409eff; font-weight: 500; }
.gpa-low { color: #f56c6c; font-weight: 600; }

@media print {
  /* 隐藏非成绩单内容 */
  .query-section,
  .actions,
  .class-transcripts {
    display: none !important;
  }
  
  :deep(.el-card__header) {
    display: none !important;
  }
  
  :deep(.el-card) {
    box-shadow: none !important;
    border: none !important;
    background: transparent !important;
  }
  
  :deep(.el-card__body) {
    padding: 0 !important;
  }
  
  /* 表格容器 - 确保完全可见 */
  :deep(.el-table) {
    width: 100% !important;
    overflow: visible !important;
    background-color: white !important;
    font-size: 10pt !important;
    color: #000 !important;
  }
  
  :deep(.el-table__inner-wrapper) {
    overflow: visible !important;
  }
  
  :deep(.el-table__header-wrapper),
  :deep(.el-table__body-wrapper) {
    overflow: visible !important;
  }
  
  /* 移除 Element Plus 伪边框 */
  :deep(.el-table__inner-wrapper::before),
  :deep(.el-table__inner-wrapper::after),
  :deep(.el-table__border-left-patch) {
    display: none !important;
  }
  
  /* 表格本体 - 添加外边框 */
  :deep(.el-table__header-wrapper table),
  :deep(.el-table__body-wrapper table) {
    border-collapse: collapse !important;
    width: 100% !important;
    border: 2px solid #000 !important; /* 添加表格外边框 */
  }
  
  /* 移除条纹背景干扰 */
  :deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
    background: white !important;
  }
  
  /* 表头 */
  :deep(.el-table th.el-table__cell) {
    background-color: #eee !important;
    color: #000 !important;
    font-weight: bold !important;
    border: 1px solid #000 !important;
    padding: 6px 4px !important;
    text-align: center !important;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }

  /* 所有数据单元格 - 强制边框 */
  :deep(.el-table td.el-table__cell) {
    border: 1px solid #000 !important;
    padding: 6px 4px !important;
    color: #000 !important;
    text-align: center !important;
    background: white !important;
  }
  
  /* 最后一列添加加粗右边框 - 解决右边框被裁剪问题 */
  :deep(.el-table th.el-table__cell:last-child),
  :deep(.el-table td.el-table__cell:last-child) {
    border-right: 2px solid #000 !important;
  }
  
  /* 给表格容器添加右边框作为后备 */
  :deep(.el-table__inner-wrapper) {
    border-right: 2px solid #000 !important;
  }

  /* 单元格内容 */
  :deep(.el-table .cell) {
    padding: 0 2px !important;
    line-height: 1.2 !important;
    white-space: nowrap !important;
    overflow: visible !important;
    text-overflow: clip !important;
  }

  /* 学生信息描述 */
  :deep(.el-descriptions) {
    margin-bottom: 15px !important;
  }
  
  :deep(.el-descriptions__body) {
    background: transparent !important;
  }

  :deep(.el-descriptions__cell) {
    border: 1px solid #000 !important;
    padding: 6px 8px !important;
    color: #000 !important;
    font-size: 10pt !important;
  }

  :deep(.el-descriptions__label) {
    font-weight: bold !important;
    background-color: transparent !important;
    text-align: center !important;
  }
  
  /* 统计区域 */
  .summary-section {
    background: transparent !important;
    border: 1px solid #000 !important;
    margin-top: 15px !important;
    padding: 10px !important;
    page-break-inside: avoid;
    border-radius: 0 !important;
  }
  
  :deep(.el-statistic__head) {
    font-size: 10pt !important;
    color: #000 !important;
    font-weight: bold !important;
  }
  
  :deep(.el-statistic__content) {
    font-size: 14pt !important;
    color: #000 !important;
    font-weight: bold !important;
  }
  
  /* 所有颜色强制黑色 */
  :deep(.score-excellent),
  :deep(.score-pass),
  :deep(.score-fail),
  .score-excellent,
  .score-pass,
  .score-fail { 
    color: #000 !important; 
  }
  
  :deep(.el-tag) {
    border: none !important;
    background: transparent !important;
    color: #000 !important;
    padding: 0 !important;
  }
  
  /* 标题 */
  .transcript-header h2 {
    font-size: 18pt !important;
    margin-bottom: 15px !important;
    text-align: center !important;
    font-weight: bold !important;
    color: #000 !important;
  }
  
  /* 页面容器 - 减小边距 */
  .page-container {
    padding: 5mm !important;
    margin: 0 !important;
    width: 100% !important;
    box-sizing: border-box !important;
  }
  
  .transcript-content {
    padding: 0 !important;
    width: 100% !important;
  }
  
  /* 页面设置 - A4 横向，小边距 */
  @page {
    margin: 5mm;
    size: A4 landscape;
  }
}
</style>
