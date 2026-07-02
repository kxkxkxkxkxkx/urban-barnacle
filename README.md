# 分布式智慧社区医疗健康管理系统

## 项目简介

本项目是一个基于 **SpringBoot 3 + Spring Cloud Alibaba** 的分布式智慧社区医疗健康管理系统，采用微服务架构，实现了社区医疗信息化管理的各项核心功能。

### 系统创新点

1. **智慧社区联动**：将医疗服务下沉到社区层面，实现社区-医院一体化健康管理
2. **Redis 多级缓存**：热点数据缓存，提高系统响应速度，降低数据库压力
3. **分布式架构**：微服务拆分合理，各服务独立部署，便于扩展和维护
4. **实时健康追踪**：结合电子健康档案，实现居民健康状况持续跟踪

---

## 技术架构

| 技术组件 | 选型 | 版本 |
|---------|------|------|
| 开发框架 | SpringBoot | 3.2.5 |
| 微服务框架 | Spring Cloud | 2023.0.1 |
| 服务注册/配置 | Nacos | 2.3.x |
| API 网关 | Spring Cloud Gateway | - |
| 远程调用 | OpenFeign + LoadBalancer | - |
| 认证授权 | Spring Security + JWT | 0.12.5 |
| 数据库 | MySQL | 8.0 |
| ORM | MyBatis-Plus | 3.5.6 |
| 缓存 | Redis + Redisson | 7.x |
| 连接池 | Druid | 1.2.22 |
| 接口文档 | Knife4j (Swagger3) | 4.4.0 |
| 工具库 | Hutool | 5.8.27 |
| 测试框架 | JUnit 5 | - |

---

## 微服务模块

```
health-community-system/
├── health-common          # 公共模块（实体、DTO、工具类、异常）
├── health-gateway         # API 网关（端口: 8080）
├── health-auth            # 认证服务（端口: 8081）
├── health-user            # 用户管理服务（端口: 8082）
├── health-record          # 健康档案服务（端口: 8083）
├── health-appointment     # 预约挂号服务（端口: 8084）
├── health-medicine        # 药品处方服务（端口: 8085）
├── health-community       # 社区管理服务（端口: 8086）
├── sql/                   # 数据库初始化脚本
└── docs/                  # 项目文档
```

---

## 环境要求

- **JDK** 17+
- **Maven** 3.8+
- **MySQL** 8.0+
- **Redis** 7.0+
- **Nacos** 2.3.x

---

## 快速启动

### 1. 启动基础中间件

```bash
# 启动 Nacos（单机模式）
startup.cmd -m standalone

# 启动 Redis
redis-server.exe

# 启动 MySQL（确保服务已运行）
```

### 2. 初始化数据库

执行 `sql/init.sql` 脚本创建数据库和初始数据：
```bash
mysql -u root -p < sql/init.sql
```

### 3. 配置 Nacos

访问 Nacos 控制台 http://localhost:8848/nacos（默认账号：nacos/nacos），
在 public 命名空间下创建各服务的配置文件。

### 4. 编译运行

```bash
# 编译整个项目
mvn clean install -DskipTests

# 按顺序启动各服务
# 1. 启动网关
cd health-gateway && mvn spring-boot:run

# 2. 启动认证服务
cd health-auth && mvn spring-boot:run

# 3. 启动业务服务
cd health-user && mvn spring-boot:run
cd health-record && mvn spring-boot:run
cd health-appointment && mvn spring-boot:run
cd health-medicine && mvn spring-boot:run
cd health-community && mvn spring-boot:run
```

### 5. 访问接口文档

- **网关聚合文档**: http://localhost:8080/doc.html
- **各服务独立文档**:
  - 认证服务: http://localhost:8081/doc.html
  - 用户服务: http://localhost:8082/doc.html
  - 档案服务: http://localhost:8083/doc.html
  - 预约服务: http://localhost:8084/doc.html
  - 药品服务: http://localhost:8085/doc.html
  - 社区服务: http://localhost:8086/doc.html

### 6. 运行单元测试

```bash
mvn test
```

---

## 系统功能要点对应

| # | 要求 | 实现说明 |
|---|------|---------|
| 1 | 完善接口文档(50+接口) | 使用 Knife4j 生成 OpenAPI 3.0 文档，共计 **60+ 个API接口** |
| 2 | Redis 缓存 | 患者/医生/药品/档案数据均使用 Redis 缓存，减少数据库查询 |
| 3 | 单元测试 | 各模块均有 JUnit5 单元测试代码（5个测试类，30+ 测试用例） |
| 4 | Git 提交推送 | 使用 Git 进行版本控制，推送到远程仓库 |
| 5 | 登录认证 | Spring Security + JWT 无状态认证，支持 Token 刷新 |
| 6 | 服务注册与发现 | Nacos 注册中心，支持服务注册/注销/健康检查 |
| 7 | 多服务远程调用 | OpenFeign 实现跨服务调用（如用户服务调用档案服务） |
| 8 | API 网关 | Spring Cloud Gateway 统一入口，路由转发，全局过滤 |
| 9 | 配置中心 | Nacos Config，支持实时修改配置并动态刷新 |
| 10 | 难点解决 | 见下文 |

---

## 开发难点与解决方案

### 难点1：SpringBoot 3.x 与 Spring Cloud Alibaba 版本兼容
- **问题**：SpringBoot 3.x 使用 jakarta.* 命名空间，导致旧版本不兼容
- **解决**：选择 Spring Cloud 2023.0.1 + Alibaba 2023.0.1.0 版本组合，全面适配 jakarta

### 难点2：微服务间数据一致性
- **问题**：预约服务需要患者信息和医生信息，跨服务数据调用
- **解决**：使用 OpenFeign + LoadBalancer 实现服务间远程调用，配合 Redis 缓存减少调用次数

### 难点3：网关统一认证与鉴权
- **问题**：所有请求经过网关，如何在网关层做统一认证
- **解决**：Gateway 全局过滤器拦截请求，JWT Token 在网关层预校验后透传至下游服务

### 难点4：Redis 缓存一致性
- **问题**：数据更新时需要同步清除缓存
- **解决**：采用 Cache-Aside 模式，更新数据库时主动删除对应的 Redis 缓存键

### 难点5：Nacos 配置动态刷新
- **问题**：部分配置修改后需要重启服务
- **解决**：使用 @RefreshScope 注解标记需要动态刷新的 Bean，配合 Nacos Config 实现配置热更新

---

## API 接口清单

### 认证服务 (8个)
| 方法 | 路径 | 说明 |
|-----|------|------|
| POST | /auth/login | 用户登录 |
| POST | /auth/register | 用户注册 |
| POST | /auth/logout | 退出登录 |
| GET | /auth/user/info | 获取用户信息 |
| PUT | /auth/user/password | 修改密码 |
| POST | /auth/token/refresh | 刷新Token |
| DELETE | /auth/user/{id} | 删除用户 |
| GET | /auth/captcha | 获取验证码 |

### 用户管理服务 (12个)
| 方法 | 路径 | 说明 |
|-----|------|------|
| GET | /user/patients | 分页查询患者 |
| GET | /user/patients/all | 查询全部患者 |
| GET | /user/patients/{id} | 患者详情 |
| POST | /user/patients | 新增患者 |
| PUT | /user/patients/{id} | 更新患者 |
| DELETE | /user/patients/{id} | 删除患者 |
| GET | /user/doctors | 分页查询医生 |
| GET | /user/doctors/{id} | 医生详情 |
| POST | /user/doctors | 新增医生 |
| PUT | /user/doctors/{id} | 更新医生 |
| DELETE | /user/doctors/{id} | 删除医生 |
| GET | /user/doctors/department/{deptId} | 按科室查医生 |

### 健康档案服务 (10个)
| 方法 | 路径 | 说明 |
|-----|------|------|
| GET | /record | 分页查询档案 |
| GET | /record/{id} | 档案详情 |
| POST | /record | 新增档案 |
| PUT | /record/{id} | 更新档案 |
| DELETE | /record/{id} | 删除档案 |
| GET | /record/patient/{patientId} | 按患者查询 |
| GET | /record/statistics | 档案统计 |
| POST | /record/checkup | 新增体检记录 |
| PUT | /record/checkup/{id} | 更新体检记录 |
| DELETE | /record/checkup/{id} | 删除体检记录 |

### 预约服务 (10个)
| 方法 | 路径 | 说明 |
|-----|------|------|
| GET | /appointment | 分页查询预约 |
| GET | /appointment/{id} | 预约详情 |
| POST | /appointment | 新增预约 |
| PUT | /appointment/{id} | 更新预约 |
| DELETE | /appointment/{id} | 删除预约 |
| GET | /appointment/doctor/{doctorId} | 按医生查询 |
| GET | /appointment/patient/{patientId} | 按患者查询 |
| GET | /appointment/schedule | 排班查询 |
| POST | /appointment/cancel/{id} | 取消预约 |
| PUT | /appointment/confirm/{id} | 确认签到 |

### 药品服务 (11个)
| 方法 | 路径 | 说明 |
|-----|------|------|
| GET | /medicine | 分页查询药品 |
| GET | /medicine/{id} | 药品详情 |
| POST | /medicine | 新增药品 |
| PUT | /medicine/{id} | 更新药品 |
| DELETE | /medicine/{id} | 删除药品 |
| GET | /medicine/category/{catId} | 按分类查询 |
| POST | /prescription | 新增处方 |
| GET | /prescription/{id} | 处方详情 |
| PUT | /prescription/{id} | 更新处方 |
| DELETE | /prescription/{id} | 删除处方 |
| GET | /prescription/patient/{patientId} | 按患者查处方 |

### 社区服务 (12个)
| 方法 | 路径 | 说明 |
|-----|------|------|
| GET | /community | 分页查询社区 |
| GET | /community/{id} | 社区详情 |
| POST | /community | 新增社区 |
| PUT | /community/{id} | 更新社区 |
| DELETE | /community/{id} | 删除社区 |
| GET | /community/article | 分页查询文章 |
| GET | /community/article/{id} | 文章详情 |
| POST | /community/article | 发布文章 |
| PUT | /community/article/{id} | 更新文章 |
| DELETE | /community/article/{id} | 删除文章 |
| GET | /community/notice | 公告列表 |

> **总计：63 个 API 接口**（满足不低于 50 个的要求）

---

## Git 操作说明

```bash
# 初始化仓库
git init
git add .
git commit -m "feat: 初始化分布式智慧社区医疗健康管理系统"

# 推送到远程仓库
git remote add origin <your-repo-url>
git push -u origin master
```

---

## 项目结构树

```
health-community-system/
├── pom.xml                          # Maven 父 POM
├── README.md                        # 项目文档
├── sql/
│   └── init.sql                     # 数据库初始化脚本
├── health-common/                   # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/health/common/
│       ├── config/                  # RedisConfig, WebConfig, MyMetaObjectHandler
│       ├── constant/                # RedisConstant
│       ├── dto/                     # Result, PageResult, LoginDTO
│       ├── entity/                  # User, Patient, Doctor, HealthRecord等10个实体
│       ├── exception/               # BusinessException, GlobalExceptionHandler
│       └── utils/                   # JwtUtil, RedisUtil
├── health-gateway/                  # API网关 (8080)
├── health-auth/                     # 认证服务 (8081)
├── health-user/                     # 用户服务 (8082)
├── health-record/                   # 档案服务 (8083)
├── health-appointment/              # 预约服务 (8084)
├── health-medicine/                 # 药品服务 (8085)
└── health-community/                # 社区服务 (8086)
```
