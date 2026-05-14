# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

所有的git提交说明、以及项目中的注释相关必须使用中文

## Project Summary

Plugin-based MCP (Model Context Protocol) tool framework for Mingdao HAP (low-code platform) OpenAPI. Provides a unified backend + frontend for wrapping Mingdao APIs as MCP tools with a 4-layer plugin architecture. First built-in plugin: cross-app table structure migration.

## Tech Stack

- Backend: Spring Boot 3.2.x, JDK 17, Maven, OkHttp3, Jackson, H2, Hutool, SpringDoc OpenAPI
- Frontend: Vue 3, TypeScript 5.x, Vite, Element Plus, Pinia, Vue Router 4.x, Axios

## Architecture

4-layer plugin system:

1. **Core Layer** — Plugin SPI, MCP engine, credential manager, field type registry (38 types), exception handling
2. **Capability Layer** — MCP-wrapped atomic APIs (app, worksheet, view, field, record management)
3. **Plugin Business Layer** — Independent Maven modules implementing `Plugin` interface
4. **Frontend Common Layer** — Reusable components, auto-generated plugin menus from enabled plugins

## Module Structure

| Module | Artifact | Purpose |
|--------|----------|---------|
| common | mingdao-agent-common | DTOs, utils, exceptions (no Spring dependency) |
| core | mingdao-agent-core | Plugin SPI, MCP engine, API wrapper, credentials |
| capability | mingdao-agent-capability | MCP tool definitions for atomic APIs |
| plugin-migration | mingdao-agent-plugin-migration | Cross-app table structure migration |
| web | mingdao-agent-web | Spring Boot app, REST controllers, static host |
| frontend | mingdao-agent-frontend | Vue 3 SPA (not a Maven module — separate npm build) |

## Build Commands

```bash
# Full backend build (from project root)
mvn clean package -DskipTests

# Run application
java -jar mingdao-agent-web/target/mingdao-agent-web-1.0.0-SNAPSHOT.jar

# Frontend dev server (from mingdao-agent-frontend/)
npm install
npm run dev

# Frontend production build
npm run build
```

## Key Patterns

- **Plugin interface**: all plugins implement `com.mingdao.agent.core.spi.Plugin`
- **MCP tool registration**: tools implement `com.mingdao.agent.core.spi.McpTool`
- **Unified API response**: `com.mingdao.agent.common.dto.ApiResponse<T>` — `{code: int, message: String, data: T}`
- **Credential storage**: `com.mingdao.agent.core.credential.CredentialManager` — AES-encrypted H2 storage
- **Field type registry**: `com.mingdao.agent.core.field.FieldTypeRegistry` — 38 Mingdao field types
- **Plugin config**: each plugin declares `getPluginConfig()` returning a `PluginConfig` schema
- **Plugin loading**: Spring `ApplicationContext.getBeansOfType(Plugin.class)` — no Pf4J, no classloader isolation

## Conventions

- All REST endpoints under `/api/v1/`
- Request/response DTOs use Java records where possible
- Lombok `@Data` for mutable DTOs
- Hutool for HTTP calls, string utils, JSON parsing
- Field type constants in `FieldTypeRegistry`, never hardcoded integers
- Each plugin has its own Maven module and Spring config properties prefix
- Frontend: Vue 3 Composition API with `<script setup lang="ts">`
- Frontend is built separately; `npm run build` output goes to `mingdao-agent-web/src/main/resources/static/`

## Adding a New Plugin

1. Create new Maven module `mingdao-agent-plugin-{name}` depending on `mingdao-agent-capability`
2. Implement `com.mingdao.agent.core.spi.Plugin` interface
3. Register via Spring `@Component` — auto-discovered at startup
4. Add module to root `pom.xml` `<modules>` and to `mingdao-agent-web/pom.xml` dependencies
5. Add frontend pages under `mingdao-agent-frontend/src/plugins/{name}/`
6. Declare routes/menus via `Plugin.getFrontendMetadata()`
