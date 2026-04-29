# 企业级接口文档自动生成与测试平台

## 项目简介

这是一个功能完善的企业级接口文档自动生成与测试平台，采用Java Spring Boot + MyBatis-Plus + Spring Security + JWT技术栈开发，支持接口自动扫描、文档自动生成、接口在线调试、请求参数校验、响应结果对比、测试用例管理、测试报告生成、接口版本控制等功能。

**适用场景：**
- 后端接口测试与文档管理
- 接口自动化测试平台
- 开发团队接口协作平台
- 课程设计/毕业设计项目

---

## 功能特性

### 1. 接口自动扫描
- 支持从Java代码包路径扫描接口
- 自动解析Spring MVC注解（@GetMapping, @PostMapping等）
- 自动识别请求参数、响应类型
- 支持从Swagger/OpenAPI文档导入
- 支持从Postman导出文件导入

### 2. 文档自动生成
- 自动生成接口文档（包含请求方式、路径、参数、响应等）
- 支持Markdown格式导出
- 支持JSON格式导出
- 接口分类分组管理

### 3. 接口在线调试
- 支持所有HTTP方法（GET, POST, PUT, DELETE, PATCH）
- 支持多种请求体类型（JSON, Form-Data, x-www-form-urlencoded等）
- 支持自定义请求头
- 支持环境变量配置
- 支持代理设置
- 实时显示响应结果、状态码、响应时间

### 4. 请求参数校验
- 支持参数类型校验
- 支持参数必填校验
- 支持参数格式校验（正则表达式）
- 支持自定义校验规则

### 5. 响应结果对比
- 支持两个响应的差异对比
- 支持JSON深度比较
- 支持响应时间对比
- 差异高亮显示

### 6. 测试用例管理
- 支持为接口创建多个测试用例
- 支持测试用例的增删改查
- 支持测试用例复制
- 支持测试用例批量操作
- 支持优先级标记（高/中/低）

### 7. 测试报告生成
- 自动生成详细测试报告
- 支持HTML格式报告
- 支持JSON格式报告
- 包含成功率统计
- 包含详细的执行日志
- 测试趋势分析

### 8. 接口版本控制
- 支持接口版本历史记录
- 支持版本回滚
- 支持版本对比
- 变更日志记录

### 9. 权限分级管理
- 基于RBAC的权限模型
- 支持多角色（超级管理员、系统管理员、项目管理员、测试工程师、普通用户）
- 支持细粒度权限控制
- JWT Token认证
- Token刷新机制

---

## 技术栈

### 后端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.2.0 | 核心框架 |
| Spring Security | 6.2.0 | 安全框架 |
| MyBatis-Plus | 3.5.5 | ORM框架 |
| JWT | 0.12.3 | Token认证 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.0+ | 缓存数据库 |
| Hutool | 5.8.24 | 工具类库 |
| Knife4j | 4.4.0 | 接口文档 |
| Lombok | 1.18.30 | 代码简化 |

### 开发工具
| 工具 | 说明 |
|------|------|
| IDEA/Eclipse | 开发IDE |
| Maven | 项目构建 |
| Navicat/DBeaver | 数据库管理 |
| Postman | 接口测试 |

---

## 数据库设计

### 数据库概览

数据库名：`api_platform`
字符集：`utf8mb4`
排序规则：`utf8mb4_unicode_ci`

### 数据表列表

#### 1. 权限管理模块
| 表名 | 说明 |
|------|------|
| sys_user | 用户表 |
| sys_role | 角色表 |
| sys_permission | 权限表 |
| sys_user_role | 用户角色关联表 |
| sys_role_permission | 角色权限关联表 |

#### 2. 接口管理模块
| 表名 | 说明 |
|------|------|
| api_project | 项目表 |
| api_group | 接口分组表 |
| api_info | 接口信息表 |

#### 3. 测试管理模块
| 表名 | 说明 |
|------|------|
| test_case | 测试用例表 |
| test_suite | 测试套件表 |
| test_execution | 测试执行记录表 |
| test_report | 测试报告表 |

#### 4. 版本控制模块
| 表名 | 说明 |
|------|------|
| api_version_history | 接口版本历史表 |
| project_environment | 项目环境配置表 |

### 详细表结构

#### sys_user（用户表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键ID |
| username | VARCHAR(50) | 用户名（唯一） |
| password | VARCHAR(255) | 密码（BCrypt加密） |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| nickname | VARCHAR(50) | 昵称 |
| avatar | VARCHAR(500) | 头像URL |
| status | TINYINT | 状态：0-禁用，1-正常 |
| last_login_time | DATETIME | 最后登录时间 |
| last_login_ip | VARCHAR(50) | 最后登录IP |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| is_deleted | TINYINT | 逻辑删除：0-未删除，1-已删除 |

#### sys_role（角色表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键ID |
| role_name | VARCHAR(50) | 角色名称 |
| role_code | VARCHAR(50) | 角色编码（唯一） |
| description | VARCHAR(200) | 角色描述 |
| sort | INT | 排序 |
| status | TINYINT | 状态 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| is_deleted | TINYINT | 逻辑删除 |

#### 预置角色
| ID | 角色名称 | 角色编码 | 说明 |
|----|----------|----------|------|
| 1 | 超级管理员 | ROLE_SUPER_ADMIN | 拥有系统所有权限 |
| 2 | 系统管理员 | ROLE_ADMIN | 拥有系统管理权限 |
| 3 | 项目管理员 | ROLE_PROJECT_ADMIN | 拥有项目管理权限 |
| 4 | 测试工程师 | ROLE_TEST_ENGINEER | 拥有接口测试权限 |
| 5 | 普通用户 | ROLE_USER | 拥有基本查看权限 |

#### api_info（接口信息表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键ID |
| project_id | BIGINT | 项目ID |
| group_id | BIGINT | 分组ID |
| api_name | VARCHAR(200) | 接口名称 |
| api_method | VARCHAR(10) | 请求方式（GET/POST/PUT/DELETE/PATCH） |
| api_path | VARCHAR(500) | 接口路径 |
| description | VARCHAR(1000) | 接口描述 |
| request_header | TEXT | 请求头（JSON） |
| request_params | TEXT | 请求参数（JSON） |
| request_body | TEXT | 请求体（JSON） |
| response_schema | TEXT | 响应结构（JSON） |
| response_example | TEXT | 响应示例（JSON） |
| status | TINYINT | 状态：0-禁用，1-正常，2-待开发，3-已废弃 |
| version | VARCHAR(20) | 接口版本 |
| tags | VARCHAR(500) | 标签（逗号分隔） |
| create_user_id | BIGINT | 创建人ID |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| is_deleted | TINYINT | 逻辑删除 |

#### test_case（测试用例表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键ID |
| api_id | BIGINT | 接口ID |
| project_id | BIGINT | 项目ID |
| case_name | VARCHAR(200) | 用例名称 |
| description | VARCHAR(500) | 用例描述 |
| request_header | TEXT | 请求头（JSON） |
| request_params | TEXT | 请求参数（JSON） |
| request_body | TEXT | 请求体（JSON） |
| expected_status | INT | 期望HTTP状态码 |
| expected_response | TEXT | 期望响应内容（JSON） |
| assert_rules | TEXT | 断言规则（JSON） |
| priority | TINYINT | 优先级：1-高，2-中，3-低 |
| status | TINYINT | 状态：0-禁用，1-启用 |
| create_user_id | BIGINT | 创建人ID |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| is_deleted | TINYINT | 逻辑删除 |

---

## 项目结构

```
api-doc-test-platform/
├── pom.xml                              # Maven依赖管理
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/apiplatform/
│   │   │       ├── ApiDocTestPlatformApplication.java    # 启动类
│   │   │       ├── common/               # 通用类
│   │   │       │   ├── BaseEntity.java   # 基础实体类
│   │   │       │   ├── Result.java       # 统一响应结果
│   │   │       │   └── PageQuery.java    # 分页查询参数
│   │   │       ├── config/               # 配置类
│   │   │       │   ├── SecurityConfig.java          # Spring Security配置
│   │   │       │   ├── MybatisPlusConfig.java       # MyBatis-Plus配置
│   │   │       │   └── MyMetaObjectHandler.java     # 自动填充处理器
│   │   │       ├── controller/           # 控制器
│   │   │       │   ├── AuthController.java          # 认证控制器
│   │   │       │   ├── ProjectController.java       # 项目管理控制器
│   │   │       │   ├── ApiInfoController.java       # 接口管理控制器
│   │   │       │   ├── TestCaseController.java      # 测试用例控制器
│   │   │       │   └── DebugController.java         # 接口调试控制器
│   │   │       ├── dto/                  # 数据传输对象
│   │   │       │   ├── LoginDTO.java                # 登录请求DTO
│   │   │       │   ├── ApiDebugDTO.java             # 接口调试请求DTO
│   │   │       │   └── ApiDebugResponseDTO.java     # 接口调试响应DTO
│   │   │       ├── entity/               # 实体类
│   │   │       │   ├── User.java                     # 用户实体
│   │   │       │   ├── Role.java                     # 角色实体
│   │   │       │   ├── Permission.java               # 权限实体
│   │   │       │   ├── Project.java                  # 项目实体
│   │   │       │   ├── ApiInfo.java                  # 接口信息实体
│   │   │       │   ├── ApiGroup.java                 # 接口分组实体
│   │   │       │   ├── TestCase.java                 # 测试用例实体
│   │   │       │   ├── TestSuite.java                # 测试套件实体
│   │   │       │   ├── TestExecution.java            # 测试执行记录实体
│   │   │       │   ├── TestReport.java               # 测试报告实体
│   │   │       │   ├── ApiVersionHistory.java        # 接口版本历史实体
│   │   │       │   └── ProjectEnvironment.java       # 项目环境配置实体
│   │   │       ├── exception/            # 异常处理
│   │   │       │   ├── GlobalExceptionHandler.java   # 全局异常处理器
│   │   │       │   └── BusinessException.java        # 业务异常类
│   │   │       ├── mapper/               # Mapper接口
│   │   │       │   ├── UserMapper.java
│   │   │       │   ├── RoleMapper.java
│   │   │       │   ├── PermissionMapper.java
│   │   │       │   ├── ProjectMapper.java
│   │   │       │   ├── ApiInfoMapper.java
│   │   │       │   └── TestCaseMapper.java
│   │   │       ├── security/             # 安全模块
│   │   │       │   ├── JwtTokenUtil.java             # JWT工具类
│   │   │       │   ├── LoginUser.java                # 登录用户信息
│   │   │       │   ├── UserDetailsServiceImpl.java   # 用户详情服务
│   │   │       │   └── JwtAuthenticationFilter.java  # JWT认证过滤器
│   │   │       ├── service/              # 服务层
│   │   │       │   ├── ApiScanService.java
│   │   │       │   ├── ApiDebugService.java
│   │   │       │   ├── TestCaseService.java
│   │   │       │   ├── TestReportService.java
│   │   │       │   └── impl/
│   │   │       │       ├── ApiScanServiceImpl.java
│   │   │       │       ├── ApiDebugServiceImpl.java
│   │   │       │       └── TestCaseServiceImpl.java
│   │   │       └── utils/                # 工具类
│   │   │           └── SecurityUtils.java            # 安全工具类
│   │   └── resources/
│   │       ├── application.yml           # 应用配置
│   │       └── db/
│   │           └── init.sql              # 数据库初始化脚本
│   └── test/
│       └── java/
│           └── com/apiplatform/          # 测试代码
└── README.md                              # 项目说明文档
```

---

## 本地运行教程

### 环境准备

#### 必需环境
| 软件 | 版本 | 下载地址 |
|------|------|----------|
| JDK | 17+ | https://adoptium.net/ |
| Maven | 3.8+ | https://maven.apache.org/ |
| MySQL | 8.0+ | https://www.mysql.com/ |
| Redis | 7.0+ | https://redis.io/ |

#### 可选环境
| 软件 | 说明 |
|------|------|
| IDEA/Eclipse | 开发IDE（推荐IDEA） |
| Navicat/DBeaver | 数据库可视化工具 |
| Postman | 接口测试工具 |

### 安装步骤

#### 第一步：安装数据库

1. 创建MySQL数据库
```sql
CREATE DATABASE IF NOT EXISTS api_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行数据库初始化脚本
   - 脚本位置：`src/main/resources/db/init.sql`
   - 使用Navicat或命令行执行：
```bash
mysql -u root -p api_platform < src/main/resources/db/init.sql
```

3. 验证数据库
   - 登录MySQL，检查数据库和表是否创建成功
   - 检查预置数据是否正确（用户、角色、权限）

#### 第二步：安装Redis

1. Windows系统：
   - 下载Redis for Windows：https://github.com/microsoftarchive/redis/releases
   - 解压后运行 `redis-server.exe`

2. Linux/Mac系统：
```bash
# Ubuntu/Debian
sudo apt-get install redis-server

# CentOS/RHEL
sudo yum install redis

# Mac (使用Homebrew)
brew install redis
```

3. 启动Redis
```bash
# 后台启动
redis-server --daemonize yes

# 检查状态
redis-cli ping
# 返回 PONG 表示成功
```

#### 第三步：修改配置文件

打开 `src/main/resources/application.yml`，修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/api_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root           # 修改为你的MySQL用户名
    password: root           # 修改为你的MySQL密码
  
  data:
    redis:
      host: localhost        # Redis地址
      port: 6379             # Redis端口
      password:              # Redis密码（如果没有则留空）
      database: 0
```

#### 第四步：导入项目

1. 使用IDEA打开项目：
   - File → Open → 选择项目根目录
   - 等待Maven自动下载依赖

2. 等待依赖下载完成（首次可能需要几分钟）

#### 第五步：启动项目

**方式一：使用IDEA启动**
1. 找到启动类：`ApiDocTestPlatformApplication.java`
2. 右键 → Run 'ApiDocTestPlatformApplication'
3. 观察控制台输出，看到以下信息表示启动成功：
```
========================================
  企业级接口文档自动生成与测试平台启动成功！
  访问地址：http://localhost:8080/api
  接口文档：http://localhost:8080/api/doc.html
========================================
```

**方式二：使用Maven命令启动**
```bash
# 进入项目根目录
cd d:\ai_code\036

# 编译并运行
mvn spring-boot:run
```

**方式三：打包后运行**
```bash
# 打包
mvn clean package

# 运行jar包
java -jar target/api-doc-test-platform-1.0.0.jar
```

#### 第六步：访问系统

系统启动后，访问以下地址：

| 地址 | 说明 |
|------|------|
| http://localhost:8080/api | 系统根路径 |
| http://localhost:8080/api/doc.html | Swagger接口文档（Knife4j） |
| http://localhost:8080/api/auth/login | 登录接口 |

### 预置账号

数据库初始化后，预置了以下测试账号：

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | 超级管理员 | 拥有所有权限 |
| tester | admin123 | 测试工程师 | 拥有接口测试权限 |

**注意：** 密码使用BCrypt加密存储，实际密码为 `admin123`

### 接口测试示例

使用Postman测试登录接口：

1. **登录接口**
   - URL：`POST http://localhost:8080/api/auth/login`
   - Headers：`Content-Type: application/json`
   - Body：
```json
{
    "username": "admin",
    "password": "admin123"
}
```

2. **登录成功响应**
```json
{
    "code": 200,
    "message": "登录成功",
    "data": {
        "token": "Bearer eyJhbGciOiJIUzI1NiJ9...",
        "tokenType": "Bearer",
        "userId": 1,
        "username": "admin",
        "nickname": "超级管理员",
        "roles": ["SUPER_ADMIN"],
        "permissions": [...]
    },
    "timestamp": 1700000000000
}
```

3. **使用Token访问其他接口**
   - 在请求头中添加：
   - `Authorization: Bearer {你的token}`

4. **访问接口文档**
   - 打开浏览器访问：`http://localhost:8080/api/doc.html`
   - 这是Knife4j提供的可视化接口文档界面

### 核心功能使用指南

#### 1. 项目管理
- 创建项目：`POST /api/project`
- 查询项目列表：`GET /api/project/list`
- 更新项目：`PUT /api/project`
- 删除项目：`DELETE /api/project/{id}`

#### 2. 接口扫描
- 从Java代码扫描接口：`POST /api/api/scan`
- 请求示例：
```json
{
    "basePackage": "com.example.controller",
    "projectId": 1,
    "overwrite": false
}
```

#### 3. 接口调试
- 发送HTTP请求：`POST /api/debug/send`
- 请求示例：
```json
{
    "method": "POST",
    "url": "https://api.example.com/user/login",
    "headers": {
        "Content-Type": "application/json"
    },
    "bodyType": "raw",
    "body": "{\"username\":\"test\",\"password\":\"123456\"}",
    "timeout": 30000
}
```

#### 4. 测试用例管理
- 创建测试用例：`POST /api/test/case`
- 查询用例列表：`GET /api/test/case/list`
- 执行测试用例（需要结合调试服务）

---

## API接口列表

### 认证模块（无需登录）
| 接口 | 方法 | 说明 |
|------|------|------|
| /auth/login | POST | 用户登录 |
| /auth/register | POST | 用户注册 |
| /auth/refresh | POST | 刷新Token |

### 认证模块（需要登录）
| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /auth/info | GET | 获取当前用户信息 | 已登录 |
| /auth/logout | POST | 用户登出 | 已登录 |

### 项目管理模块
| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /project/list | GET | 分页查询项目 | project:list:query |
| /project/all | GET | 查询所有项目 | project:list:query |
| /project/{id} | GET | 查询项目详情 | project:list:query |
| /project | POST | 新增项目 | project:list:add |
| /project | PUT | 更新项目 | project:list:edit |
| /project/{id} | DELETE | 删除项目 | project:list:delete |
| /project/batch | DELETE | 批量删除项目 | project:list:delete |
| /project/count | GET | 统计项目数量 | project:list:query |

### 接口管理模块
| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /api/list | GET | 分页查询接口 | api:list:query |
| /api/{id} | GET | 查询接口详情 | api:list:query |
| /api | POST | 新增接口 | api:list:add |
| /api | PUT | 更新接口 | api:list:edit |
| /api/{id} | DELETE | 删除接口 | api:list:delete |
| /api/scan | POST | 扫描接口 | api:scan:execute |
| /api/import/swagger | POST | 从Swagger导入 | api:scan:execute |
| /api/count | GET | 统计接口数量 | api:list:query |
| /api/stats | GET | 按状态统计 | api:list:query |

### 接口调试模块
| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /debug/send | POST | 发送HTTP请求 | debug:send |
| /debug/compare | POST | 对比响应 | debug:send |
| /debug/validate | POST | 验证响应 | debug:send |
| /debug/http-statuses | GET | 获取HTTP状态码 | 已登录 |
| /debug/content-types | GET | 获取Content-Type | 已登录 |

### 测试用例模块
| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /test/case/list | GET | 分页查询用例 | test:case:query |
| /test/case/api/{apiId} | GET | 查询接口用例 | test:case:query |
| /test/case/{id} | GET | 查询用例详情 | test:case:query |
| /test/case | POST | 新增用例 | test:case:add |
| /test/case | PUT | 更新用例 | test:case:edit |
| /test/case/{id} | DELETE | 删除用例 | test:case:delete |
| /test/case/batch | DELETE | 批量删除用例 | test:case:delete |
| /test/case/copy/{id} | POST | 复制用例 | test:case:add |
| /test/case/count | GET | 统计用例数量 | test:case:query |

---

## 常见问题

### Q1: 启动时报数据库连接错误
**原因：** MySQL配置不正确或MySQL服务未启动

**解决方法：**
1. 检查MySQL服务是否启动
2. 检查 `application.yml` 中的数据库配置
3. 确认数据库 `api_platform` 已创建
4. 确认用户名密码正确

### Q2: 启动时报Redis连接错误
**原因：** Redis服务未启动或配置错误

**解决方法：**
1. 检查Redis服务是否启动
2. 检查 `application.yml` 中的Redis配置
3. 如果不需要Redis，可以暂时注释掉Redis配置或修改为内存缓存

### Q3: 登录时提示密码错误
**原因：** 密码加密方式不匹配

**解决方法：**
1. 确认使用预置账号登录：admin / admin123
2. 如果修改了密码，需要使用BCrypt加密后存储
3. 数据库中的密码是BCrypt加密后的密文，不是明文

### Q4: 访问接口时提示401未授权
**原因：** 未携带Token或Token无效

**解决方法：**
1. 先调用登录接口获取Token
2. 在请求头中添加 `Authorization: Bearer {token}`
3. 检查Token是否过期（默认24小时有效期）

### Q5: 访问接口时提示403禁止访问
**原因：** 权限不足

**解决方法：**
1. 检查当前用户的角色和权限
2. 超级管理员拥有所有权限
3. 检查接口所需的权限标识

### Q6: Maven依赖下载失败
**原因：** 网络问题或Maven镜像源问题

**解决方法：**
1. 配置阿里云Maven镜像源
2. 在 `settings.xml` 中添加：
```xml
<mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <name>阿里云</name>
    <url>https://maven.aliyun.com/repository/public</url>
</mirror>
```

### Q7: Java版本不兼容
**原因：** 项目使用Java 17，本地环境版本过低

**解决方法：**
1. 安装JDK 17或更高版本
2. 配置IDEA的SDK：File → Project Structure → Project → SDK
3. 配置Maven的JDK版本

---

## 扩展开发指南

### 添加新接口
1. 在 `entity` 包下创建实体类
2. 在 `mapper` 包下创建Mapper接口
3. 在 `service` 包下创建Service接口和实现类
4. 在 `controller` 包下创建Controller
5. 添加权限控制注解 `@PreAuthorize`

### 添加新权限
1. 在数据库 `sys_permission` 表中添加权限记录
2. 在Controller方法上使用 `@PreAuthorize("hasAuthority('权限编码')")`
3. 为角色分配权限（在 `sys_role_permission` 表中添加记录）

### 自定义异常
1. 继承 `BusinessException` 类
2. 在 `GlobalExceptionHandler` 中添加对应的异常处理方法

### 自定义配置
1. 在 `application.yml` 中添加配置项
2. 使用 `@Value` 或 `@ConfigurationProperties` 读取配置

---

## 技术要点说明

### 1. JWT Token认证流程
1. 用户登录成功后，服务端生成JWT Token并返回
2. 后续请求需要在Header中携带 `Authorization: Bearer {token}`
3. 过滤器 `JwtAuthenticationFilter` 解析Token并验证
4. 验证通过后，将用户信息存入SecurityContext

### 2. 权限控制机制
- 基于RBAC模型（角色-权限-用户）
- 使用Spring Security的 `@PreAuthorize` 注解进行方法级权限控制
- 支持角色校验（`hasRole`）和权限校验（`hasAuthority`）

### 3. 统一响应格式
所有接口返回统一的 `Result` 对象：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {...},
    "timestamp": 1700000000000
}
```

### 4. 全局异常处理
- 使用 `@RestControllerAdvice` 统一处理异常
- 业务异常使用 `BusinessException`
- 系统异常统一捕获并返回友好提示

### 5. 接口扫描原理
- 使用 `Reflections` 库扫描指定包下的类
- 解析Spring MVC注解（@GetMapping, @PostMapping等）
- 提取方法参数、返回类型等信息
- 自动生成接口信息并保存到数据库

---

## 性能优化建议

### 数据库优化
1. 为常用查询字段添加索引
2. 使用分页查询避免全表扫描
3. 合理设计表结构，避免过度设计

### 缓存优化
1. 使用Redis缓存热点数据
2. 合理设置缓存过期时间
3. 实现缓存更新和删除策略

### 代码优化
1. 避免在循环中进行数据库查询
2. 使用批量操作替代单条操作
3. 合理使用连接池和线程池

---

## 安全建议

### 生产环境配置
1. 修改默认密码（admin123）
2. 配置强密码策略
3. 限制登录失败次数（防止暴力破解）
4. 使用HTTPS协议
5. 配置防火墙，限制数据库和Redis的访问

### Token安全
1. 设置合理的Token过期时间
2. 实现Token黑名单机制
3. 敏感操作需要二次验证
4. 记录Token使用日志

### 接口安全
1. 实现接口请求频率限制
2. 对敏感参数进行加密传输
3. 实现SQL注入和XSS攻击防护
4. 记录接口访问日志

---

## 项目亮点

### 1. 企业级架构
- 分层架构（Controller-Service-Mapper）
- 统一的代码规范和命名约定
- 完善的异常处理和日志记录
- 基于RBAC的权限模型

### 2. 功能完善
- 接口自动扫描和文档生成
- 在线调试功能
- 测试用例管理
- 测试报告生成
- 接口版本控制

### 3. 代码质量
- 详细的中文注释
- 统一的响应格式
- 全局异常处理
- 参数校验机制

### 4. 学习价值
- 涵盖主流Java后端技术栈
- 适合作为课程设计或毕业设计
- 代码结构清晰，易于理解和扩展
- 包含完整的数据库设计和运行教程

---

## 后续扩展建议

### 功能扩展
1. 前端界面开发（Vue3 + Element Plus）
2. 接口Mock功能
3. 定时任务自动执行测试
4. 邮件/钉钉/企业微信通知
5. 接口性能监控
6. 数据导出（Excel/PDF）

### 技术升级
1. 集成Nacos服务发现
2. 使用Sentinel进行流量控制
3. 集成Elasticsearch进行全文搜索
4. 使用WebSocket实现实时通知
5. 集成分布式事务

---

## 联系方式

如有问题或建议，欢迎交流学习。

**项目特点：**
- 代码结构清晰，注释详细
- 功能完善，适合学习
- 基于主流技术栈
- 包含完整的数据库设计和运行教程

**适合人群：**
- Java后端开发学习者
- 需要完成课程设计的学生
- 需要接口测试平台的开发团队

---

## 更新日志

### v1.0.0 (2024-01-01)
- 项目初始化
- 实现基础框架搭建
- 实现权限管理模块
- 实现接口扫描和文档生成
- 实现接口在线调试
- 实现测试用例管理
- 完成数据库设计
- 编写完整的运行教程

---

## 许可证

本项目仅供学习交流使用，禁止用于商业用途。
