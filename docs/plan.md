# Mingdao Agent - Project Scaffolding Plan

## Context

Greenfield project to build a plugin-based MCP tool framework for Mingdao HAP OpenAPI. The directory is empty. The user provided detailed specs covering: 4-layer architecture, 6 Maven modules, Vue 3 frontend, and a cross-app table migration plugin as the first feature.

## Implementation Steps

### Step 1: CLAUDE.md + Root POM
- Create `CLAUDE.md` with project summary, architecture, build commands, key patterns
- Create root `pom.xml` (Spring Boot 3.2.x BOM, 5 child modules, dependency management)
- Create `mingdao-agent-frontend/package.json`

### Step 2: mingdao-agent-common Module
- POM (Hutool, Jackson, Lombok only — no Spring)
- `ApiResponse<T>`, `PageResponse<T>`, `PageRequest` DTOs
- `ErrorCode` enum, `PluginStatus` enum
- `BusinessException`, `PluginException`, `MingdaoApiException`
- `GlobalExceptionHandler` (@RestControllerAdvice)
- `ApiPaths`, `MingdaoApiConst` constants
- `JsonUtil`, `AssertUtil` utilities

### Step 3: mingdao-agent-core Module (SPI + Implementations)
- POM (depends on common, Spring Boot Web, OkHttp, H2, SpringDoc)
- **SPI interfaces**: `Plugin`, `McpTool`, `McpToolResult`, `McpToolContext`, `PluginContext`, `PluginFrontendMetadata`, `PluginConfig`
- **Credential**: `Credential` entity, `CredentialManager` interface, `CredentialManagerImpl`, `CredentialStore` (H2), `CredentialEncryptor` (AES)
- **Plugin management**: `PluginManager`, `PluginRegistry`, `PluginConfigStore`, `PluginAutoConfiguration`
- **MCP**: `McpEngine`, `McpProtocolHandler`, `McpTransport`, `McpMessage`
- **API client**: `MingdaoApiClient` (OkHttp), `MingdaoRequestInterceptor`, endpoint classes (AppApi, WorksheetApi, ViewApi, RecordApi, FieldApi)
- **Field registry**: `FieldType`, `FieldTypeConverter`, `FieldTypeRegistry` interface, `FieldTypeRegistryImpl` with 38 types
- **Config**: `MingdaoAgentProperties`, `MingdaoAgentAutoConfiguration`, `H2SchemaInitializer`
- H2 schema: credential, plugin_config tables

### Step 4: mingdao-agent-capability Module
- POM (depends on core)
- DTOs: AppDto, WorksheetDto, ViewDto, FieldDto, RecordDto, FieldOptionDto
- MapStruct mappers
- MCP tools: AppManagementTool, WorksheetManagementTool, ViewManagementTool, FieldManagementTool, RecordManagementTool

### Step 5: mingdao-agent-plugin-migration Module
- POM (depends on capability)
- `MigrationPlugin` implements `Plugin`
- Models: MigrationTask, MigrationLog, FieldMapping, MigrationMode, MigrationProgress
- Services: MigrationService, SchemaAnalyzerService, FieldMappingService, MigrationExecutorService, MigrationRollbackService
- Handlers: WorksheetMigrationHandler, ViewMigrationHandler, RelationshipHandler
- Engine: MigrationEngine (state machine), MigrationTaskQueue, MigrationProgressTracker (SSE)
- Controllers: MigrationController
- H2 schema: migration_task, migration_log tables

### Step 6: mingdao-agent-web Module
- POM (depends on capability + plugin-migration, spring-boot-maven-plugin repackage)
- `MingdaoAgentApplication` main class
- Controllers: PluginController, PluginConfigController, CredentialController, HealthController, FrontendController
- Config: WebConfig (CORS), SpringDocConfig
- `application.yml` with H2 console, logging

### Step 7: Vue 3 Frontend
- Scaffold: index.html, vite.config.ts, tsconfig.json, main.ts, App.vue
- Common layer: AppLayout, Sidebar, Header, reusable components, Pinia stores, Axios request layer
- Migration plugin: views (MigrationHome, SourceSelect, TargetSelect, FieldMappingPreview, MigrationExecution, MigrationHistory), components, composables

### Step 8: Scripts + Documentation
- start.sh, start-dev.sh, build.sh
- docs/ with architecture, API, plugin guide, migration guide

## Key Decisions
- Spring ApplicationContext for plugin loading (not Pf4J — simpler, sufficient)
- H2 for local state (zero setup, embedded)
- Frontend as separate build (no frontend-maven-plugin)
- MCP via HTTP SSE (web app needs it; stdio for CLI clients)
- Async migration with SSE progress (non-blocking for large datasets)

## Verification
- `mvn clean package -DskipTests` succeeds for all modules
- `npm run build` succeeds in frontend
- Application starts on port 8080 with H2 console at /h2-console
- SpringDoc available at /swagger-ui.html
- Plugin auto-discovery loads MigrationPlugin
- Credential CRUD works via REST API
