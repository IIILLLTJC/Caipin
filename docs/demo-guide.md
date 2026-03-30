# 演示指南

## 1. 初始化数据库
推荐直接执行：
```powershell
.\init-db.ps1
```

如果你想手动执行：
```powershell
Get-Content .\sql\schema.sql | & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -uroot -p123456 --default-character-set=utf8mb4
Get-Content .\sql\data.sql | & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -uroot -p123456 --default-character-set=utf8mb4 enterprise_canteen
```

## 2. 启动项目
推荐直接执行：
```powershell
.\start.ps1
```

## 3. 使用哪个账号登录
建议按以下顺序：
1. `admin / admin123`
2. `operator / operator123`
3. `viewer / viewer123`

## 4. 先演示哪些接口
建议先演示这几个：
1. `GET /health`
2. `POST /auth/login`
3. `GET /auth/me`
4. `GET /api/dish/items?pageNum=1&pageSize=10`
5. `POST /api/dish/items/1/nutrition/calculate`
6. `GET /api/dish/items/1/nutrition`

## 5. 权限差异怎么演示
### admin
演示点：
- 登录成功
- 查看当前用户权限列表
- 可以访问菜品分页
- 可以上传图片
- 可以导出 Excel
- 可以触发营养计算

### operator
演示点：
- 登录成功
- 可以访问菜品分页
- 可以上传图片
- 可以触发营养计算
- 访问导出接口时返回 `403`
- 新增原料时返回 `403`

### viewer
演示点：
- 登录成功
- 可以访问菜品分页
- 访问图片上传接口返回 `403`
- 访问营养计算接口返回 `403`
- 说明 viewer 只有只读权限

## 6. 导入导出如何演示
### 导出
推荐先用 `admin` 演示：
```bash
curl -L "http://localhost:8080/api/export/dishes" \
  -H "Authorization: Bearer <admin-token>" \
  -o dishes.xlsx
```

### 导入
推荐用 `admin` 演示：
```bash
curl -X POST "http://localhost:8080/api/import/ingredients" \
  -H "Authorization: Bearer <admin-token>" \
  -F "file=@ingredients-import.xlsx"
```

说明：
- 导入接口走策略模式 + 工厂模式
- 内部使用 `CompletableFuture` 做校验、执行和结果汇总异步编排

## 7. 图片上传如何演示
### 单图上传
```bash
curl -X POST "http://localhost:8080/api/upload/image" \
  -H "Authorization: Bearer <admin-token>" \
  -F "file=@dish-one.png"
```

### 批量上传
```bash
curl -X POST "http://localhost:8080/api/upload/images" \
  -H "Authorization: Bearer <admin-token>" \
  -F "files=@dish-one.png" \
  -F "files=@dish-two.png"
```

### 图片绑定到菜品
```bash
curl -X PUT "http://localhost:8080/api/dish/items/1/image" \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{"imageUrl":"/uploads/images/20260330/example.png"}'
```

### 验证绑定结果
```bash
curl "http://localhost:8080/api/dish/items/1" \
  -H "Authorization: Bearer <admin-token>"
```

## 8. 营养计算如何演示
推荐用 `admin` 或 `operator`：
```bash
curl -X POST "http://localhost:8080/api/dish/items/1/nutrition/calculate" \
  -H "Authorization: Bearer <admin-token>"
```

然后查询详情：
```bash
curl "http://localhost:8080/api/dish/items/1/nutrition" \
  -H "Authorization: Bearer <admin-token>"
```

演示话术建议：
- 菜品营养结果不是手工写死的
- 是按菜品原料配置、原料营养标准和重量实时计算
- 计算链路已接入 `CompletableFuture + 自定义线程池`

## 9. 推荐完整演示顺序
1. 初始化数据库
2. 启动项目
3. admin 登录
4. `/auth/me`
5. 菜品分页
6. 营养计算
7. 图片上传 + 图片绑定
8. Excel 导出
9. operator 登录并演示受限导出
10. viewer 登录并演示只读限制

## 10. 答辩时建议强调
- 这是一个完整可运行的企业后台型项目，不是单纯 CRUD 拼接
- 业务流程做了策略工厂解耦
- 导入和营养计算做了异步编排
- 权限控制是数据库角色权限真实联动
- 图片上传、导入导出、营养计算和 RBAC 都能实际演示