# 企业饭堂管理系统

## 项目简介
企业饭堂管理系统是一个面向企业内部餐饮运营管理的后端项目，用于实现菜品基础资料管理、原料与营养信息管理、图片上传、Excel 导入导出、RBAC 权限控制以及系统运营支撑能力。

项目以“可直接本地运行、可用于简历展示、可用于面试答辩演示”为目标进行构建。整体采用 Spring Boot 单体架构，代码分层清晰，并预留了后续拆分 Spring Cloud 微服务的边界。

## 技术栈
- Java 17
- Spring Boot 3
- Spring Web
- MyBatis
- MySQL 8
- Redis
- Maven
- Lombok
- Jakarta Validation
- SpringDoc OpenAPI
- Apache POI
- CompletableFuture

## 功能模块
- 用户登录与当前用户信息获取
- RBAC 权限控制
- 菜品分类管理
- 菜品规格管理
- 菜品管理
- 原料管理
- 菜品原料配置
- 原料营养标准维护
- 菜品营养计算
- Excel 导入导出
- 单图片上传与批量图片上传
- 菜品图片绑定

## 权限模型
当前项目使用标准 RBAC 模型：
- `sys_user`：用户
- `sys_role`：角色
- `sys_user_role`：用户角色关联
- `sys_menu`：菜单/按钮/接口权限定义
- `sys_role_menu`：角色权限关联

当前预置权限码：
- `dish:view`
- `dish:write`
- `ingredient:view`
- `ingredient:write`
- `import:execute`
- `export:view`
- `nutrition:view`
- `nutrition:calculate`
- `upload:image`

## 测试账号
| 用户名 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | `admin123` | `ADMIN` | 拥有全部权限 |
| `operator` | `operator123` | `OPERATOR` | 可看菜品、维护菜品、上传图片、计算营养，但不能导出和维护原料 |
| `viewer` | `viewer123` | `VIEWER` | 只读查看，不能写操作、不能上传、不能导出、不能触发营养计算 |

## 数据库初始化步骤
默认数据库配置见 [application-dev.yml](G:\CodexProject\Caipin\src\main\resources\application-dev.yml)。

方式一：直接执行脚本
```powershell
.\init-db.ps1
```

方式二：手动执行
```powershell
Get-Content .\sql\schema.sql | & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -uroot -p123456 --default-character-set=utf8mb4
Get-Content .\sql\data.sql | & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -uroot -p123456 --default-character-set=utf8mb4 enterprise_canteen
```

## 启动步骤
方式一：使用脚本启动
```powershell
.\start.ps1
```

方式二：手动启动
```powershell
$env:JAVA_HOME='G:\Data\Java17'
$env:Path='G:\Data\Java17\bin;' + $env:Path
mvn -DskipTests package
& 'G:\Data\Java17\bin\java.exe' -jar .\target\enterprise-canteen-management-system-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

## 演示顺序
推荐按下面顺序演示：
1. 健康检查：`GET /health`
2. `admin` 登录：`POST /auth/login`
3. 当前用户：`GET /auth/me`
4. 菜品分页：`GET /api/dish/items`
5. 菜品营养计算：`POST /api/dish/items/1/nutrition/calculate`
6. 图片上传：`POST /api/upload/image`
7. 菜品图片绑定：`PUT /api/dish/items/1/image`
8. Excel 导出：`GET /api/export/dishes`
9. Excel 导入：`POST /api/import/ingredients`
10. 切换 `operator` / `viewer` 账号演示权限差异

更完整的演示步骤见 [demo-guide.md](G:\CodexProject\Caipin\docs\demo-guide.md)。

## 核心架构亮点
- 策略模式 + 工厂模式：把菜品保存、Excel 导入、营养计算等流程从 service impl 中解耦出来
- CompletableFuture + 自定义线程池：把导入校验、结果汇总、营养计算链路异步化
- 真实 RBAC：数据库用户、角色、权限联动，接口层真实拦截
- Excel 导入导出：支持菜品、原料、菜品原料配置、营养结果
- 图片上传：支持单图、批量上传和与 `dish.image_url` 的直接打通

详细话术见 [project-highlights.md](G:\CodexProject\Caipin\docs\project-highlights.md)。

## 上传目录配置
配置文件：[application.yml](G:\CodexProject\Caipin\src\main\resources\application.yml)

```yaml
app:
  upload:
    base-dir: uploads
    image-sub-dir: images
    access-url-prefix: /uploads/
```

实际示例：
- 物理路径：`G:\CodexProject\Caipin\uploads\images\20260330\xxx.png`
- 访问路径：`/uploads/images/20260330/xxx.png`

## 常见问题说明
1. `mvn spring-boot:run` 用到的不是 Java 17
原因：本机 Maven 默认 Java 版本可能不是 17。
处理：优先使用 `start.ps1`，或先手动设置 `JAVA_HOME` 到 `G:\Data\Java17`。

2. Redis 没启动还能不能登录
可以。当前 token 采用 Redis 优先，本地内存兜底。Redis 不可用时不影响演示登录和接口鉴权。

3. `/health` 显示降级状态
通常是 Redis 未启动导致。只要 MySQL 正常、应用能登录并访问业务接口，就不影响功能演示。

4. 图片上传后为什么访问不到
请确认：
- 应用已经启动
- 上传成功返回了 `fileUrl`
- 使用的是 `http://localhost:8080/uploads/...` 访问

5. 权限演示看不出差异
请确认你已经切换账号，并使用新的 token 调接口。`admin`、`operator`、`viewer` 的 token 不能混用。