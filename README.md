# 学生信息管理系统

一个现代化的全栈学生信息管理系统，使用 Vue 3 + Spring Boot 3 + MySQL 构建。交付环境已改为同级目录单个 Dockerfile 启动，不再依赖 Docker Compose。

## 功能特性

### 核心功能
- ✅ **用户注册/登录**：支持新用户注册，注册后获得管理员权限
- ✅ **班级管理**：完整的班级信息 CRUD 操作
- ✅ **学生管理**：学生信息管理，支持按班级筛选
- ✅ **课程管理**：课程信息管理，支持按学期筛选
- ✅ **选课管理**：学生选课、退课功能
- ✅ **成绩管理**：成绩录入，自动计算等级
- ✅ **成绩单查看**：按学生/班级查看成绩单，支持 GPA 计算和打印

### 系统功能
- ✅ 用户认证（JWT Token）
- ✅ 个人中心（修改个人信息、密码）
- ✅ 响应式侧边栏布局
- ✅ 现代化 UI 设计（渐变背景、动画效果）

### 表单验证
- ✅ 邮箱/手机号：选填，填写时自动验证格式
- ✅ 实时错误提示，友好的用户体验

## 更新日志

### 2026-02-09 修复
- **登录图标修复**：修复了登录页面输入框图标不显示的问题（改用 Element Plus 图标组件）
- **重复提示修复**：解决了删除操作时同时显示"删除成功"和"网络异常"两条消息的问题（实现消息去重机制）
- **打印样式优化**：成绩单打印功能全面优化
  - 隐藏侧边栏、导航等非成绩单元素
  - 专业 A4 横向布局，清晰的表格边框
  - 移除浏览器默认页眉页脚
  - 强制黑白色适配正式文档打印

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Vue Router |
| 后端 | Spring Boot 3 + MyBatis + JWT |
| 数据库 | MySQL 8.0 |
| 容器化 | 单 Dockerfile |

## 快速启动

### Docker 启动

从本项目同级目录构建镜像：

```bash
docker build -t student-management-641 .
docker run --rm -p 3000:80 -p 8000:8080 student-management-641
```

### 访问地址
| 服务 | 地址 |
|------|------|
| 前端界面 | http://localhost:3000 |
| 后端 API | http://localhost:8000 |

容器启动时会自动启动 MySQL、导入 `db/init.sql`，再启动 Spring Boot 后端和 Nginx 前端。

### 测试账号
| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | 123456 | 预置管理员账号 |

> 💡 也可以点击"立即注册"创建新账号，注册用户自动获得管理员权限

## 项目结构

```
学生信息管理系统641/
├── README.md               # 项目说明
├── backend/                # Spring Boot 后端
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/student/
│           │   ├── StudentApplication.java
│           │   ├── config/         # 配置类
│           │   ├── controller/     # REST 控制器
│           │   ├── dto/            # 数据传输对象
│           │   ├── entity/         # 实体类
│           │   ├── exception/      # 异常处理
│           │   ├── mapper/         # MyBatis 映射
│           │   ├── security/       # 安全配置
│           │   ├── service/        # 业务逻辑
│           │   └── util/           # 工具类
│           └── resources/
│               ├── application.yml
│               └── mapper/         # MyBatis XML
├── frontend/               # Vue 3 前端
│   ├── nginx.conf
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── App.vue
│       ├── main.js
│       ├── router/         # 路由配置
│       ├── stores/         # Pinia 状态管理
│       ├── styles/         # 全局样式
│       ├── utils/          # 工具函数
│       └── views/          # 页面组件
│           ├── Login.vue
│           ├── Layout.vue
│           ├── Dashboard.vue
│           ├── Profile.vue
│           ├── class/
│           ├── student/
│           ├── course/
│           ├── enrollment/
│           ├── score/
│           └── transcript/
└── db/
    └── init.sql            # 数据库初始化脚本
```

## API 接口

### 认证
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册（注册后为管理员角色） |

### 用户
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/users/me | 获取当前用户信息 |
| PUT | /api/users/me | 更新个人信息 |
| PUT | /api/users/me/password | 修改密码 |

### 班级
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/classes | 获取班级列表 |
| GET | /api/classes/{id} | 获取班级详情 |
| POST | /api/classes | 创建班级 |
| PUT | /api/classes/{id} | 更新班级 |
| DELETE | /api/classes/{id} | 删除班级（需先删除班级内学生） |

### 学生
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/students | 获取学生列表 |
| GET | /api/students/{id} | 获取学生详情 |
| POST | /api/students | 创建学生 |
| PUT | /api/students/{id} | 更新学生 |
| DELETE | /api/students/{id} | 删除学生 |

### 课程
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/courses | 获取课程列表 |
| GET | /api/courses/{id} | 获取课程详情 |
| POST | /api/courses | 创建课程 |
| PUT | /api/courses/{id} | 更新课程 |
| DELETE | /api/courses/{id} | 删除课程 |

### 选课/成绩
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/enrollments | 获取选课列表 |
| POST | /api/enrollments | 学生选课 |
| PUT | /api/enrollments/{id}/score | 录入成绩 |
| DELETE | /api/enrollments/{id} | 退课 |

### 成绩单
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/transcripts/student/{id} | 获取学生成绩单 |
| GET | /api/transcripts/class/{id} | 获取班级成绩单 |

## 成绩等级说明

| 分数范围 | 等级 | 绩点 |
|----------|------|------|
| 90-100 | 优秀 | 4.0 |
| 85-89 | - | 3.7 |
| 82-84 | - | 3.3 |
| 78-81 | 良好 | 3.0 |
| 75-77 | - | 2.7 |
| 72-74 | - | 2.3 |
| 68-71 | 中等 | 2.0 |
| 64-67 | - | 1.5 |
| 60-63 | 及格 | 1.0 |
| 0-59 | 不及格 | 0 |

## 常用命令

```bash
# 构建镜像
docker build -t student-management-641 .

# 启动服务并映射端口
docker run --rm -p 3000:80 -p 8000:8080 student-management-641

# 后端健康检查
curl http://localhost:8000/api/auth/login
```

## 开发环境

### 后端开发
```bash
cd backend
mvn spring-boot:run
```

### 前端开发
```bash
cd frontend
npm install
npm run dev
```

## License

MIT
