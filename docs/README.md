# 明道云 Agent

基于明道云 HAP OpenAPI 和 MCP（Model Context Protocol）协议的可扩展低代码工具框架。

## 架构概览

4层插件化架构：

1. **核心基础层** — 插件 SPI、MCP 引擎、凭证管理、字段类型注册中心（38种类型）、异常处理
2. **能力抽象层** — MCP 封装的原子能力接口（应用、工作表、视图、字段、记录管理）
3. **插件业务层** — 独立 Maven 模块，实现 Plugin 接口，自动发现加载
4. **前端通用层** — 可复用组件，根据插件自动生成菜单和路由

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- npm 9+

### 启动

```bash
# 生产模式（一键构建+启动）
./start.sh

# 开发模式（前后端分离启动）
./start-dev.sh

# 仅构建
./build.sh
```

### 访问

- 应用: http://localhost:8080
- Swagger API: http://localhost:8080/swagger-ui.html
- H2 控制台: http://localhost:8080/h2-console

## 模块结构

| 模块 | 说明 |
|------|------|
| `mingdao-agent-common` | 通用 DTO、枚举、异常、工具类（无 Spring 依赖） |
| `mingdao-agent-core` | 插件 SPI、MCP 引擎、API 封装、凭证管理、字段注册中心 |
| `mingdao-agent-capability` | MCP 工具定义（应用/工作表/视图/字段/记录管理） |
| `mingdao-agent-plugin-migration` | 跨应用表结构迁移插件 |
| `mingdao-agent-web` | Spring Boot 应用入口、REST 控制器 |
| `mingdao-agent-frontend` | Vue 3 前端（独立构建） |

## 开发新插件

1. 创建 Maven 模块 `mingdao-agent-plugin-{name}`，依赖 `mingdao-agent-capability`
2. 实现 `com.mingdao.agent.core.spi.Plugin` 接口
3. 使用 `@Component` 注解，启动时自动发现
4. 在根 `pom.xml` 和 `mingdao-agent-web/pom.xml` 中添加模块引用
5. 前端页面放在 `mingdao-agent-frontend/src/plugins/{name}/`

## 配置

配置项在 `application.yml` 中，以 `mingdao.agent` 为前缀：

```yaml
mingdao:
  agent:
    base-url: https://your-instance.mingdaoyun.cn
    api-token: your-api-token
    connect-timeout: 10
    read-timeout: 30
    max-retries: 3
```

可通过环境变量覆盖：`MINGDAO_BASE_URL`, `MINGDAO_API_TOKEN`
