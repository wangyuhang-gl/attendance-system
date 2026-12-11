# 员工考勤排班系统（骨架项目）

Java 全栈练手项目：后端 Spring Boot 3.2 + MyBatis-Plus + SQLite + JWT，前端 Vue 3 + Element Plus + Pinia。

## 目录结构

```
attendance-system/
├── attendance-backend/          ← Spring Boot 后端
│   ├── pom.xml
│   ├── data/attendance.db       ← 首次启动自动生成的 SQLite 数据库
│   └── src/main/
│       ├── java/com/example/attendance/
│       │   ├── AttendanceApplication.java   # 启动类
│       │   ├── common/                      # 统一响应体 + 全局异常处理
│       │   ├── config/                      # SecurityConfig / CORS / MyBatis-Plus
│       │   ├── security/                    # JWT 工具 + 过滤器
│       │   ├── entity/                      # 5 个实体（User/Employee/Attendance/Schedule/Leave）
│       │   ├── mapper/                     # MyBatis-Plus BaseMapper
│       │   ├── service/                     # AuthService（登录）
│       │   ├── controller/                  # 5 个 Controller
│       │   └── dto/                         # 请求/响应结构
│       └── resources/
│           ├── application.yml
│           └── schema.sql                   # 建表 + 种子数据
│
└── attendance-frontend/         ← Vue3 前端
    ├── package.json
    ├── vite.config.js          # proxy /api → http://localhost:8080
    ├── index.html
    └── src/
        ├── main.js
        ├── App.vue
        ├── api/                # axios 封装 + 各模块 API
        ├── stores/user.js      # Pinia 用户状态 + token
        ├── router/index.js     # 路由 + 登录守卫
        ├── layout/MainLayout.vue   # 侧边栏 + 顶栏
        └── views/              # 6 个页面（Login/Dashboard/Employee/Attendance/Schedule/Leave）
```

## 快速启动

### 后端（JDK 21 + Maven）

```powershell
cd attendance-backend
# 首次：mvn spring-boot:run
# 打包后：
mvn clean package -DskipTests
java -jar target/attendance-backend-1.0.0.jar
```

启动后：http://localhost:8080/api
默认账号：admin / password （manager / employee1 同密码）

### 前端（Node 18+）

```powershell
cd attendance-frontend
npm install          # 首次（已装过可跳过）
npm run dev          # 启动，访问 http://localhost:5173
```

后端代理已在 `vite.config.js` 配置，前端调 `/api/auth/login` 自动转发到后端 8080 端口。

## 技术栈对应关系

| 层 | 技术 | 版本 | 为什么选它 |
| --- | --- | --- | --- |
| 后端框架 | Spring Boot | 3.2.x | 国内企业项目绝对主流，中文资料海量 |
| ORM | MyBatis-Plus | 3.5.x | 单表 CRUD 省一半代码，SQLite 方言原生支持 |
| 数据库 | SQLite | — | 零配置零安装，后续换 MySQL 改 `application.yml` 一行 |
| 认证 | JWT | jjwt 0.12 | 无状态，前端 token 放 localStorage |
| 前端框架 | Vue 3 | 3.4.x | 国内企业管理系统第一选择 |
| UI 组件 | Element Plus | 2.8.x | 表格/表单/日历组件现成，HR 系统标配 |
| 状态管理 | Pinia | 2.x | Vue3 官方推荐，替代 Vuex |
| 构建 | Vite | 5.x | 秒级热更新，开发体验好 |
| HTTP | Axios | 1.x | 拦截器统一处理 token 和错误 |

## 换 MySQL（生产环境）

1. `pom.xml` 里把 `sqlite-jdbc` 换成 `mysql-connector-j`；
2. `application.yml` 改成：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/attendance?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
       driver-class-name: com.mysql.cj.jdbc.Driver
       username: root
       password: 你的密码
   ```
3. 删掉 `schema.sql` 里的 SQLite 特有语法（AUTOINCREMENT → AUTO_INCREMENT，TEXT → VARCHAR(255)，删除 `INSERT OR IGNORE` 的 OR IGNORE）。

## API 一览

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 认证 | POST | /auth/login | 登录拿 JWT |
| 认证 | GET  | /auth/current | 用 token 查当前用户 |
| 员工 | GET  | /employees?current=1&size=10 | 分页列表 |
| 员工 | POST | /employees | 新增 |
| 员工 | PUT  | /employees/{id} | 更新 |
| 员工 | DELETE | /employees/{id} | 删除 |
| 考勤 | POST | /attendance/check-in | 当前登录员工打卡（自动判断上/下班） |
| 考勤 | GET  | /attendance | 查询记录 |
| 排班 | POST | /schedules/batch | 批量保存排班 |
| 排班 | GET  | /schedules | 查询排班 |
| 请假 | POST | /leaves | 发起申请 |
| 请假 | POST | /leaves/{id}/approve | 审批 |
| 请假 | GET  | /leaves | 查询列表 |

前端带 token 请求时，在 Header 自动加 `Authorization: Bearer <token>`。
