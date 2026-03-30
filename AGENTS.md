# Agent Instructions

## 项目定位

- 本项目是一个基于 Java 17 + Spring Boot + MyBatis + MySQL + Redis + Maven 的单体后端项目。
- 当前目标是先搭建可运行、可启动、可连库、可返回接口的基础骨架，再逐步补充业务功能。

## 目录规范

- `controller`
- `service`
- `service/impl`
- `mapper`
- `entity`
- `dto`
- `vo`
- `config`
- `common`
- `utils`

## 开发约束

- 所有新增或修改代码后，必须同步更新 `README.md` 和 `docs/dev-log.md`。
- 先保证项目可以启动，再逐步补充业务功能。
- `mapper` 接口与 XML 必须保持一致。
- 所有接口统一使用 `Result` 返回体。
- 必须提供统一异常处理。
- 所有类必须补全 import。
- 优先生成可运行代码，尽量少写伪代码。

## 交付要求

- 每完成一个阶段，都要说明修改了哪些文件。
- 每完成一个阶段，都要说明如何启动项目。
- 每完成一个阶段，都要说明如何验证当前结果。
