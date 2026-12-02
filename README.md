# 实验室设备预约系统

一个业务，三种技术视角。同一个业务需求用三套技术栈实现，分别对应 **JavaWeb**、**JavaEE**、**Web 前端框架** 三门课程的期末答辩。

仓库：<https://github.com/sAchNMN/lab-booking>

```
浏览器 ──> Vue 3 前端 ──> Spring Boot API ──┐
                       └─> 原生 Servlet ────┴─> MySQL 8 (lab_booking)
```

---

## 一、三门课对应关系

| 课程 | 代码位置 | 技术栈 | 答辩重点 |
|---|---|---|---|
| **JavaWeb** | `server/final-javaweb` | Servlet 4.0 + JSP + JSTL + JDBC + Filter + Session | 请求响应链路、Servlet 生命周期、手写 DAO、Filter 链、会话管理 |
| **JavaEE** | `server/final-javaee` | Spring Boot 3 + MyBatis-Plus + JWT + BCrypt | IoC/DI、声明式事务、乐观锁、RESTful、拦截器、无状态鉴权 |
| **Web 前端框架** | `src/` | Vue 3 + Vite + Pinia + Vue Router + Element Plus + ECharts | 组合式 API、组件拆分、状态管理、路由守卫、axios 封装 |

`server/final-common` 是两个后端**共用**的实体与 DTO 模块，这样"同一套实体、两种持久层实现"本身就能在答辩里讲清 ORM 的演进。

---

## 二、目录结构

```
finalProject/
├── src/                          # Vue 3 前端
│   ├── api/                      # axios 封装 + 接口定义
│   ├── layouts/BasicLayout.vue   # 侧边栏 + 顶栏布局
│   ├── router/index.js           # 路由表 + 全局守卫（权限控制）
│   ├── stores/user.js            # Pinia 用户状态
│   ├── utils/status.js           # 状态映射（复用逻辑抽离）
│   ├── styles/main.css
│   └── views/                    # 6 个页面
├── server/                       # Maven 多模块后端
│   ├── pom.xml                   # 父 POM
│   ├── final-common/             # 共用实体 / DTO / 统一返回
│   ├── final-javaee/             # Spring Boot（端口 8080）
│   └── final-javaweb/            # 原生 Servlet（打 war，部署 Tomcat 9）
├── sql/schema.sql                # 建表 + 初始化数据
└── README.md
```

---

## 三、启动步骤

三个服务，三个窗口，顺序不能反：

| 顺序 | 双击 | 地址 | 关掉窗口 = 停止 |
|---|---|---|---|
| 1 | `sql/start-mysql.bat` | `127.0.0.1:3306` | 是 |
| 2 | `run-backend.bat` | <http://localhost:8080> | 是 |
| 3 | `run-frontend.bat` | <http://localhost:5173> | 是 |

### 1. 数据库

本项目的数据库跑在一个**独立的本地 MySQL 实例**上（不是 Windows 服务），数据目录 `C:\Users\34759\mysql-local\data`，端口 3306，账号 `root / 123456`。

启动、导入、停止都做成了脚本，双击即可：

| 脚本 | 作用 |
|---|---|
| `sql/start-mysql.bat` | 启动数据库（关闭黑窗口即停止） |
| `sql/init-db.bat` | 重建 `lab_booking` 库并导入演示数据 |
| `sql/stop-mysql.bat` | 停止数据库 |

**顺序：先 `start-mysql.bat`，再 `init-db.bat`。**

> **为什么 `mysql` 命令提示 not found？**
> MySQL 的 `bin` 目录没在系统 PATH 里。临时解决（当前 Git Bash 会话有效）：
>
> ```bash
> export PATH="$PATH:/c/Program Files/MySQL/MySQL Server 26.10/bin"
> mysql -uroot -p123456 < sql/schema.sql
> ```
>
> 永久解决：把 `C:\Program Files\MySQL\MySQL Server 26.10\bin` 加进系统环境变量 `Path`。

> 这个实例使用独立数据目录，和以后用 MySQL Configurator 配置的官方实例互不干扰；想彻底清理，删掉 `C:\Users\34759\mysql-local` 文件夹即可。

**如果你的 MySQL 密码不是 123456**，需要同步修改两处：

- `server/final-javaee/src/main/resources/application.yml` 的 `spring.datasource.password`
- `server/final-javaweb/src/main/resources/jdbc.properties` 的 `jdbc.password`

> 本仓库是公开的，数据库密码和 `lab.jwt.secret` 都以明文提交，仅作本地演示用。真要部署到公网，请改成环境变量注入。

### 2. 后端（Spring Boot）

**双击根目录的 `run-backend.bat`** —— 自动编译打包并启动，窗口不要关。

手动等价命令（PowerShell 或 cmd 里逐行执行，**不要用 `&&` 串联**，PowerShell 5.1 不支持）：

```powershell
cd server
mvn package -DskipTests
java -jar final-javaee\target\lab-booking-server.jar
```

或在 IDE 里直接运行 `com.lab.javaee.LabBookingApplication`。

验证：访问 <http://localhost:8080/api/ping>，返回 `{"code":200,"data":"pong"}` 即成功。

### 3. 前端

**双击根目录的 `run-frontend.bat`** —— 首次会自动 `npm install`，之后直接起服务。

手动等价命令：

```powershell
npm install
npm run dev
```

访问 <http://localhost:5173>。`vite.config.js` 已配置 `/api` 代理到 8080，无需处理跨域。

> 三个窗口分别对应 MySQL、后端、前端。少开一个就会连不上：前端报 401/网络错误 → 后端没起；后端启动报 `Communications link failure` → 数据库没起。

### 4. JavaWeb 模块（可选，答辩演示用）

```bash
cd server
mvn clean package -DskipTests
# 把 final-javaweb/target/lab-booking-web.war 丢进 Tomcat 9 的 webapps 目录
```

访问 <http://localhost:8080/lab-booking-web/>，用同一批账号登录。

> 注意：该模块基于 `javax.servlet`，必须用 **Tomcat 9**。如果你的老师要求 Tomcat 10+，把所有 `javax.servlet` 改成 `jakarta.servlet`，并升级 `javax.servlet-api` 到 `jakarta.servlet-api 6.0`。

---

## 四、演示账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 管理员（可审批、可维护设备） |
| student | 123456 | 学生 |
| lisi / wangwu | 123456 | 学生 |

密码在数据库中以 BCrypt 密文存储，后端启动时会自动把明文密码升级为密文（见 `PasswordMigrationRunner`）。

---

## 五、核心设计（答辩重点）

### 1. 时段冲突检测

判定两段时间是否重叠，只需一个条件：

```sql
已有预约.start_time < 新预约.end_time
AND 已有预约.end_time > 新预约.start_time
```

状态限定为「待审批(0) / 已通过(1)」才占用设备，已驳回、已取消的不算。对应索引 `idx_device_time(device_id, status, start_time, end_time)`。

代码：`BookingServiceImpl#create` / `BookingDao#countOverlap`

### 2. 乐观锁防重复审批

`booking` 表有 `version` 字段。审批时把查询读到的版本号带回更新条件：

```sql
UPDATE booking SET status = ?, version = version + 1
WHERE id = ? AND version = ?
```

影响行数为 0 说明单据已被他人处理，直接抛出业务异常。相比悲观锁（`SELECT ... FOR UPDATE`）不会阻塞读，适合"冲突概率低"的场景。

代码：`BookingServiceImpl#audit`，实体上的 `@Version` + `OptimisticLockerInnerInterceptor`

### 3. 声明式事务

审批 / 取消 / 归还都要同时改 `booking` 和写 `approval_log`，用 `@Transactional(rollbackFor = Exception.class)` 保证要么都成功要么都回滚。

> 演示技巧：答辩时故意把流水表的 `remark` 字段长度改小，触发插入失败，展示主表状态回滚 —— 比口头讲更有说服力。

### 4. JWT vs Session（两套方案对比）

| | JavaWeb 模块 | JavaEE 模块 |
|---|---|---|
| 方案 | `HttpSession` + `JSESSIONID` | JWT 放在 `Authorization` 头 |
| 状态 | 服务端有状态 | 服务端无状态 |
| 横向扩展 | 需要 session 共享 | 天然支持 |
| 注销 | `session.invalidate()` 立即失效 | 只能等过期或维护黑名单 |

### 5. 前端三个关键点

- **路由守卫**（`router/index.js`）：未登录跳登录并记住原地址；非管理员访问 `/audit` 直接拦截。前端拦截只是体验优化，真正的权限校验在后端。
- **axios 拦截器**（`api/request.js`）：请求自动带 token，响应拆掉 `{code,message,data}` 外壳，401 统一跳登录。刻意不 import router/store，避免循环依赖。
- **逻辑复用**（`utils/status.js`）：状态文案和颜色在 4 个页面都要用，抽成函数而不是各写一遍。

---

## 六、接口清单

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | `/api/auth/login` | 登录，返回 JWT | 公开 |
| POST | `/api/auth/register` | 注册（默认学生） | 公开 |
| GET | `/api/auth/profile` | 当前用户信息 | 登录 |
| GET | `/api/devices` | 设备分页（keyword/categoryId/status） | 登录 |
| GET | `/api/devices/{id}` | 设备详情 | 登录 |
| POST | `/api/devices` | 新增设备 | 管理员 |
| PUT | `/api/devices/{id}` | 修改设备 | 管理员 |
| DELETE | `/api/devices/{id}` | 删除设备 | 管理员 |
| GET | `/api/categories` | 分类列表 | 登录 |
| POST | `/api/bookings` | 提交预约 | 登录 |
| GET | `/api/bookings` | 预约分页（学生只看自己） | 登录 |
| GET | `/api/bookings/{id}/logs` | 审批流水 | 登录 |
| POST | `/api/bookings/audit` | 审批通过 / 驳回 | 管理员 |
| PUT | `/api/bookings/{id}/cancel` | 取消预约 | 本人 |
| PUT | `/api/bookings/{id}/finish` | 确认归还 | 管理员 |
| GET | `/api/stats/overview` | 看板统计 | 登录 |

统一返回结构：

```json
{ "code": 200, "message": "操作成功", "data": {}, "timestamp": 1764670000000 }
```

`code` 约定：200 成功 / 401 未登录 / 403 无权限 / 400 参数错误 / 500 业务或系统异常。

### 自动化冒烟测试

`server/api-test.mjs` 覆盖 16 个场景：登录、错误密码、无 token 拦截、时段冲突、越权审批、重复审批、状态机流转、过去时间、维修中设备等。

```bash
# 后端启动后执行（默认端口 8080，脚本里改 BASE 常量即可）
node server/api-test.mjs
```

全部通过会输出 `结果：通过 16 项，失败 0 项`。答辩时可以直接跑一遍证明系统逻辑正确。

---

## 七、答辩准备

### 演示脚本（建议 6 分钟）

1. 学生登录 → 看板（有图表，先给视觉印象）
2. 设备列表 → 预约一台设备，**选一个已被占用的时段**，展示冲突拦截提示
3. 换一个空闲时段提交 → 我的预约看到「待审批」和流转记录
4. 切换管理员登录 → 审批管理 → 通过 → 学生端状态变「已通过」
5. 管理员确认归还 → 状态变「已完成」
6. 打开一个非管理员账号，手动输入 `/audit` → 被路由守卫拦回看板

### 高频追问

| 问题 | 回答要点 |
|---|---|
| 为什么不直接用一个 `boolean` 表示状态？ | 业务有 5 个状态和固定流转路径，boolean 表达不了"已驳回"和"已取消"的区别 |
| 两个管理员同时点通过会怎样？ | `version` 不匹配，后提交的更新影响 0 行，抛"已被他人处理" |
| 为什么不用悲观锁？ | 预约冲突概率低，悲观锁会长时间持有行锁，影响并发读 |
| JWT 怎么注销？ | 无状态方案的固有缺陷，生产上一般用 Redis 维护黑名单或缩短有效期 + 刷新令牌 |
| 为什么两个后端共用一个实体模块？ | 保证业务模型一致，便于对比"手写 JDBC"和"MyBatis"两种持久层实现 |
| 前端为什么不全部塞进一个组件？ | 页面职责不同，拆分后路由懒加载、维护成本低；复用逻辑抽到 `utils` 和 `stores` |

---

## 八、可扩展方向（时间充裕再加）

- 图片上传（设备实拍图），用本地目录或对象存储
- Redis 缓存验证码 + 设备热度排行
- 定时任务：自动关闭超时未归还的预约单
- 设备评价（`review` 表已建好，接口未实现）
- 导出预约记录为 Excel
