# 插件开发指南

## 概述

所有业务功能均为独立插件，框架提供统一底层能力。插件开发零侵入——新增功能仅需创建新 Maven 模块，实现 `Plugin` 接口，编写业务代码即可。

## Plugin 接口

```java
public interface Plugin {
    String getPluginId();          // 唯一标识
    String getPluginName();        // 显示名称
    String getVersion();           // 版本号
    String getDescription();       // 描述
    String getAuthor();            // 作者
    List<McpTool> getTools();     // 提供的 MCP 工具
    PluginConfig getPluginConfig(); // 配置模式
    default void onActivate(PluginContext context) {}  // 激活回调
    default void onDeactivate() {}                      // 禁用回调
    default void onShutdown() {}                        // 关闭回调
    default PluginFrontendMetadata getFrontendMetadata() { return null; } // 前端路由
}
```

## Hello World 插件示例

### 1. 创建 Maven 模块

```xml
<!-- mingdao-agent-plugin-hello/pom.xml -->
<parent>
    <groupId>com.mingdao.agent</groupId>
    <artifactId>mingdao-agent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</parent>
<artifactId>mingdao-agent-plugin-hello</artifactId>
<dependencies>
    <dependency>
        <groupId>com.mingdao.agent</groupId>
        <artifactId>mingdao-agent-capability</artifactId>
    </dependency>
</dependencies>
```

### 2. 实现 Plugin 接口

```java
@Slf4j
@Component
public class HelloPlugin implements Plugin {

    @Override
    public String getPluginId() { return "hello"; }

    @Override
    public String getPluginName() { return "Hello World 插件"; }

    @Override
    public String getVersion() { return "1.0.0"; }

    @Override
    public String getDescription() { return "演示用的 Hello World 插件"; }

    @Override
    public String getAuthor() { return "Developer"; }

    @Override
    public List<McpTool> getTools() {
        return List.of(new HelloTool());
    }

    @Override
    public PluginConfig getPluginConfig() {
        return new PluginConfig(
            List.of(new PluginConfig.ConfigField(
                "greeting", "问候语", PluginConfig.ConfigFieldType.TEXT,
                "自定义问候语", false, List.of()
            )),
            null
        );
    }

    @Override
    public void onActivate(PluginContext context) {
        log.info("Hello 插件已激活!");
    }

    @Override
    public PluginFrontendMetadata getFrontendMetadata() {
        return new PluginFrontendMetadata(
            "/hello",
            List.of(new PluginFrontendMetadata.PluginRoute("", "HelloView", "Hello World", false)),
            PluginFrontendMetadata.PluginMenuItem.of("Hello World", "chat-dot-round", 10)
        );
    }
}
```

### 3. 注册模块

在根 `pom.xml` 的 `<modules>` 中添加：
```xml
<module>mingdao-agent-plugin-hello</module>
```

在 `mingdao-agent-web/pom.xml` 的 `<dependencies>` 中添加：
```xml
<dependency>
    <groupId>com.mingdao.agent</groupId>
    <artifactId>mingdao-agent-plugin-hello</artifactId>
</dependency>
```

### 4. 启动验证

应用启动后，插件会自动被发现和加载。查看日志确认：
```
发现并加载插件: Hello World 插件 (hello) v1.0.0
```
