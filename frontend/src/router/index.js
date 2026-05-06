import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', icon: 'House' }
      },
      {
        path: 'classes',
        name: 'Classes',
        component: () => import('@/views/class/ClassList.vue'),
        meta: { title: '班级管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'students',
        name: 'Students',
        component: () => import('@/views/student/StudentList.vue'),
        meta: { title: '学生管理', icon: 'User' }
      },
      {
        path: 'courses',
        name: 'Courses',
        component: () => import('@/views/course/CourseList.vue'),
        meta: { title: '课程管理', icon: 'Reading' }
      },
      {
        path: 'enrollments',
        name: 'Enrollments',
        component: () => import('@/views/enrollment/EnrollmentList.vue'),
        meta: { title: '选课管理', icon: 'List' }
      },
      {
        path: 'scores',
        name: 'Scores',
        component: () => import('@/views/score/ScoreList.vue'),
        meta: { title: '成绩管理', icon: 'EditPen' }
      },
      {
        path: 'transcripts',
        name: 'Transcripts',
        component: () => import('@/views/transcript/TranscriptView.vue'),
        meta: { title: '成绩单查看', icon: 'Document' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', icon: 'Setting' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || ''} - 学生信息管理系统`
  
  const token = localStorage.getItem('token')
  
  if (to.meta.public) {
    if (token && to.path === '/login') {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
