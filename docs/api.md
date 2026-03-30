# 企业饭堂管理系统接口清单

## 1. 统一返回结构
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 2. 登录与当前用户
### 2.1 登录
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/auth/login` | 用户登录，返回 token、角色、权限 |

请求示例：
```json
{
  "username": "admin",
  "password": "admin123"
}
```

返回示例：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "admin",
    "nickname": "System Admin",
    "token": "f280147095454af59ad10427347dc40a",
    "expiresInSeconds": 43200,
    "roleCodes": ["ADMIN"],
    "permissionCodes": [
      "dish:view",
      "dish:write",
      "ingredient:view",
      "ingredient:write",
      "import:execute",
      "export:view",
      "nutrition:view",
      "nutrition:calculate",
      "upload:image"
    ]
  }
}
```

### 2.2 当前登录用户
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/auth/me` | 获取当前登录用户信息 |

请求头：
- `Authorization: Bearer <token>`
- 或 `X-Token: <token>`

返回示例：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "admin",
    "nickname": "System Admin",
    "roleCodes": ["ADMIN"],
    "permissionCodes": ["dish:view", "dish:write", "ingredient:view"]
  }
}
```

## 3. 权限控制说明
权限码：
- `dish:view`
- `dish:write`
- `ingredient:view`
- `ingredient:write`
- `import:execute`
- `export:view`
- `nutrition:view`
- `nutrition:calculate`
- `upload:image`

典型受控接口：
- 菜品/分类/规格/菜品原料配置：`dish:view` / `dish:write`
- 原料/原料营养标准：`ingredient:view` / `ingredient:write`
- 导入：`import:execute`
- 导出：`export:view`
- 营养详情：`nutrition:view`
- 营养计算：`nutrition:calculate`
- 图片上传：`upload:image`

无权限返回示例：
```json
{
  "code": 403,
  "message": "access denied: missing permission export:view",
  "data": null
}
```

未登录返回示例：
```json
{
  "code": 401,
  "message": "please login first",
  "data": null
}
```

## 4. 图片上传接口
### 4.1 单图片上传
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/upload/image` | 上传单张图片 |

请求类型：`multipart/form-data`

请求参数：
- `file`：图片文件，必填

### 4.2 批量图片上传
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/upload/images` | 批量上传多张图片 |

请求参数：
- `files`：图片文件数组，必填，可重复传多个

### 4.3 菜品图片绑定
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| PUT | `/api/dish/items/{id}/image` | 把上传后的图片路径绑定到菜品 |

请求示例：
```json
{
  "imageUrl": "/uploads/images/20260329/example.png"
}
```

## 5. Excel 导出接口
说明：导出接口直接返回 `xlsx` 文件流，不使用 `Result` 包装。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/export/dishes` | 导出菜品列表 |
| GET | `/api/export/ingredients` | 导出原料列表 |
| GET | `/api/export/dish-ingredients` | 导出菜品原料配置 |
| GET | `/api/export/dish-nutrition` | 导出菜品营养结果 |

## 6. Excel 导入接口
说明：导入接口使用 `multipart/form-data`，字段名固定为 `file`。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/import/ingredients` | 导入原料 |
| POST | `/api/import/dishes` | 导入菜品 |
| POST | `/api/import/dish-ingredients` | 导入菜品原料配置 |

## 7. curl 示例
### 7.1 admin 登录
```bash
curl -X POST "http://localhost:8080/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 7.2 获取当前用户
```bash
curl "http://localhost:8080/auth/me" \
  -H "Authorization: Bearer <token>"
```

### 7.3 operator 上传图片
```bash
curl -X POST "http://localhost:8080/api/upload/image" \
  -H "Authorization: Bearer <operator-token>" \
  -F "file=@dish-one.png"
```

### 7.4 operator 导出菜品
```bash
curl "http://localhost:8080/api/export/dishes" \
  -H "Authorization: Bearer <operator-token>"
```

### 7.5 viewer 查看菜品分页
```bash
curl "http://localhost:8080/api/dish/items?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer <viewer-token>"
```

### 7.6 viewer 触发营养计算
```bash
curl -X POST "http://localhost:8080/api/dish/items/1/nutrition/calculate" \
  -H "Authorization: Bearer <viewer-token>"
```