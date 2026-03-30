# 系统设计

## 1. 模块设计
当前系统按单体应用组织，但代码结构已经为后续拆分微服务预留边界：
- 认证与基础能力
- 菜品基础资料管理
- 原料与营养管理
- 导入导出处理
- 业务流程处理策略层
- 异步任务编排层
- 本地文件上传与资源访问层
- RBAC 权限控制层

## 2. 分层架构
```text
controller
service
service/impl
strategy
mapper
entity / dto / vo
common / utils / config / interceptor
```

职责说明：
- `controller`：接收请求、参数校验、返回统一响应
- `service`：面向业务功能编排，组织上下文并调用工厂
- `strategy`：承载具体业务流程实现
- `mapper`：数据库访问
- `entity/dto/vo`：数据载体
- `common/utils/config/interceptor`：公共能力、鉴权、异步与文件上传支撑

## 3. 策略工厂设计
### 3.1 统一接口
- `BusinessProcessStrategy<C, R>`
- `BusinessProcessType`
- `BusinessProcessStrategyFactory`

### 3.2 已落地策略
- 菜品保存
- 原料导入
- 菜品导入
- 菜品原料配置导入
- 菜品营养计算

## 4. CompletableFuture 异步设计
### 4.1 自定义线程池
配置类：`AsyncExecutorConfig`

线程池 Bean：`businessProcessExecutor`
- `corePoolSize=4`
- `maxPoolSize=8`
- `queueCapacity=200`
- `keepAliveSeconds=60`
- `threadNamePrefix=canteen-biz-`
- `CallerRunsPolicy`

### 4.2 已异步化流程
- Excel 导入校验
- 导入结果汇总
- 菜品营养计算

## 5. 图片上传设计
### 5.1 本地存储方案
- `UploadProperties` 维护上传目录与访问前缀
- `UploadResourceConfig` 映射 `/uploads/**`
- `LocalFileStorageUtils` 负责文件校验、重命名、落盘
- `UploadController` 提供单图与批量上传接口
- `DishMapper.updateImageUrlById(...)` 打通 `dish.image_url`

## 6. RBAC 设计
### 6.1 数据模型
- `sys_user`：系统用户
- `sys_role`：角色
- `sys_user_role`：用户角色关联
- `sys_menu`：菜单/按钮/接口权限定义，使用 `permission_code` 作为权限码
- `sys_role_menu`：角色权限关联

### 6.2 登录与 token
- 登录时使用 `sys_user` 真实校验用户名和密码
- 密码使用 SHA-256 哈希存储
- token 使用随机字符串
- token 会话优先存入 Redis，Redis 不可用时写入本地内存兜底
- token 会话中缓存：`userId`、`username`、`nickname`、`roleCodes`、`permissionCodes`

### 6.3 鉴权流程
```text
Request
 -> AuthInterceptor
 -> 解析 Authorization / X-Token
 -> TokenService 读取会话
 -> LoginUserHolder 保存当前用户
 -> @RequirePermission 校验权限码
 -> Controller
```

### 6.4 权限控制方式
- 默认：除公开接口外，所有业务接口都要求登录
- 细粒度权限：通过 `@RequirePermission` 标注在 controller 类或方法上
- 读取类接口使用 `*:view`
- 写入类接口使用 `*:write` 或专用权限码

### 6.5 当前角色设计
- `ADMIN`：拥有所有权限
- `OPERATOR`：可查看/维护菜品、查看原料、计算营养、上传图片，不能导入导出或维护原料
- `VIEWER`：只读查看菜品、原料和营养

## 7. 核心流程说明
### 7.1 登录流程
```text
AuthController -> AuthService -> SysUserMapper / SysRoleMapper / SysMenuMapper -> TokenService -> Redis/Local Cache
```

### 7.2 权限校验流程
```text
Request -> AuthInterceptor -> LoginUserHolder -> @RequirePermission -> Controller
```

### 7.3 图片上传流程
```text
UploadController -> UploadService -> LocalFileStorageUtils -> uploads/**
```

### 7.4 营养计算流程
```text
Controller -> DishNutritionService -> StrategyFactory -> NutritionCalculateStrategy
           -> CompletableFuture load + calculate + save
```

## 8. 当前收益
- 从演示登录升级为真实数据库登录
- 用户、角色、权限关系已真实联动
- 接口权限集中在拦截器和注解层管理
- 保留原有业务结构，只在现有接口上叠加鉴权能力
- 更贴近简历中的“企业后台系统 + RBAC + 策略工厂 + CompletableFuture”描述