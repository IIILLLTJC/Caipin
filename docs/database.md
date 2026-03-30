# 企业饭堂管理系统数据库设计

## 1. 当前已落地表
| 表名 | 说明 |
| --- | --- |
| `sys_user` | 系统用户表 |
| `sys_role` | 系统角色表 |
| `sys_user_role` | 用户角色关系表 |
| `sys_menu` | 菜单/按钮/接口权限表 |
| `sys_role_menu` | 角色权限关系表 |
| `dish_category` | 菜品分类表 |
| `dish_spec` | 菜品规格表 |
| `dish` | 菜品表 |
| `ingredient` | 原料表 |
| `dish_ingredient` | 菜品原料配置表 |
| `ingredient_nutrition` | 原料营养标准表 |
| `dish_nutrition` | 菜品营养结果表 |

## 2. RBAC 表设计
### 2.1 `sys_user`
| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | bigint | 主键 |
| `username` | varchar(64) | 登录账号，唯一 |
| `password` | varchar(128) | 密码哈希 |
| `nickname` | varchar(64) | 昵称 |
| `status` | tinyint | 状态，1 启用 0 停用 |
| `deleted` | tinyint | 逻辑删除标记 |
| `created_time` | datetime | 创建时间 |
| `updated_time` | datetime | 更新时间 |

### 2.2 `sys_role`
| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | bigint | 主键 |
| `role_code` | varchar(64) | 角色编码，唯一 |
| `role_name` | varchar(64) | 角色名称 |
| `status` | tinyint | 状态 |
| `created_time` | datetime | 创建时间 |
| `updated_time` | datetime | 更新时间 |

### 2.3 `sys_user_role`
| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | bigint | 主键 |
| `user_id` | bigint | 用户 ID |
| `role_id` | bigint | 角色 ID |
| `created_time` | datetime | 创建时间 |

### 2.4 `sys_menu`
| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | bigint | 主键 |
| `parent_id` | bigint | 父级 ID，当前默认 0 |
| `menu_name` | varchar(100) | 菜单/按钮名称 |
| `menu_type` | varchar(16) | 类型，当前主要用 `BUTTON` |
| `route_path` | varchar(255) | 关联路径 |
| `permission_code` | varchar(128) | 权限码 |
| `sort_no` | int | 排序 |
| `status` | tinyint | 状态 |
| `deleted` | tinyint | 逻辑删除标记 |
| `created_time` | datetime | 创建时间 |
| `updated_time` | datetime | 更新时间 |

### 2.5 `sys_role_menu`
| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | bigint | 主键 |
| `role_id` | bigint | 角色 ID |
| `menu_id` | bigint | 菜单/权限 ID |
| `created_time` | datetime | 创建时间 |

## 3. 业务表说明
### 3.1 `dish`
核心字段：
- `dish_code`
- `dish_name`
- `category_id`
- `spec_id`
- `price`
- `description`
- `image_url`
- `status`
- `deleted`

### 3.2 `ingredient_nutrition`
当前营养基准固定为 `PER_100G`。

### 3.3 `dish_nutrition`
保存最近一次菜品营养计算结果。

## 4. 表关系说明
- `sys_user_role.user_id -> sys_user.id`
- `sys_user_role.role_id -> sys_role.id`
- `sys_role_menu.role_id -> sys_role.id`
- `sys_role_menu.menu_id -> sys_menu.id`
- `dish.category_id -> dish_category.id`
- `dish.spec_id -> dish_spec.id`
- `dish_ingredient.dish_id -> dish.id`
- `dish_ingredient.ingredient_id -> ingredient.id`
- `ingredient_nutrition.ingredient_id -> ingredient.id`
- `dish_nutrition.dish_id -> dish.id`

当前项目优先保证演示可运行和代码可扩展，因此关系完整性主要由服务层校验实现，数据库层暂未增加外键约束。

## 5. 权限种子数据
当前 `sys_menu.permission_code` 种子包括：
- `dish:view`
- `dish:write`
- `ingredient:view`
- `ingredient:write`
- `import:execute`
- `export:view`
- `nutrition:view`
- `nutrition:calculate`
- `upload:image`

## 6. 测试账号
| 用户名 | 密码 | 角色 |
| --- | --- | --- |
| `admin` | `admin123` | `ADMIN` |
| `operator` | `operator123` | `OPERATOR` |
| `viewer` | `viewer123` | `VIEWER` |

## 7. 初始化 SQL 使用说明
1. 执行 [../sql/schema.sql](../sql/schema.sql)
2. 执行 [../sql/data.sql](../sql/data.sql)
3. 先调登录接口获取 token
4. 再带 token 验证角色权限差异