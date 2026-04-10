# MCP Server

基于 Spring AI 的 Model Context Protocol (MCP) 服务器示例项目。

## 什么是 MCP

**Model Context Protocol (MCP)** 是一个标准化协议，使 AI 模型能够以结构化方式与外部工具和资源进行交互。它可以看作是 AI
模型与现实世界之间的桥梁，允许 AI 通过一致的接口访问数据库、API、文件系统等外部服务。

## 技术栈

- **Java 21**
- **Spring Boot 4.0.0**
- **Spring AI 2.0.0-SNAPSHOT**

## 项目结构

```
mcp-server/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── money/
│   │   │           ├── McpServerApplication.java    # 主启动类
│   │   │           └── example/
│   │   │               └── Example.java             # MCP 组件示例（Tool、Resource、Prompt）
│   │   └── resources/
│   │       └── application.yml
│   └── test/
├── pom.xml
└── README.md
```

## 配置说明

当前配置为 **Streamable-HTTP 传输模式**，配置文件位于 `src/main/resources/application.yml`：

```yaml
spring:
  ai:
    mcp:
      server:
        name: mcp-server
        version: 1.0.0
        protocol: streamable
```

### 传输模式配置

| 传输模式                | 配置                                         | 依赖                                    |
|---------------------|--------------------------------------------|---------------------------------------|
| **STDIO**           | `spring.ai.mcp.server.stdio=true`          | `spring-ai-starter-mcp-server`        |
| **SSE**             | `spring.ai.mcp.server.protocol=sse`        | `spring-ai-starter-mcp-server-webmvc` |
| **Streamable-HTTP** | `spring.ai.mcp.server.protocol=streamable` | `spring-ai-starter-mcp-server-webmvc` |
| **Stateless HTTP**  | `spring.ai.mcp.server.protocol=stateless`  | `spring-ai-starter-mcp-server-webmvc` |

## MCP 组件

MCP 提供三种核心组件类型：**Tools（工具）**、**Resources（资源）**、**Prompts（提示词）**。

详见：[Example.java](src/main/java/com/money/example/Example.java)

### 可用注解

#### 服务器端注解

| 注解             | 用途            | 说明                       |
|----------------|---------------|--------------------------|
| `@McpTool`     | 将方法暴露为 MCP 工具 | AI 可执行的函数调用，支持动态参数和上下文集成 |
| `@McpResource` | 定义资源访问        | 通过 URI 模板提供文件、数据库等资源访问   |
| `@McpPrompt`   | 提供提示模板        | 预定义的提示词模板，支持参数化          |
| `@McpComplete` | 完成提示          | 实现自动补全功能                 |

#### 参数注解

| 注解              | 用途           | 属性                                        |
|-----------------|--------------|-------------------------------------------|
| `@McpToolParam` | 定义工具参数的描述和约束 | `description`, `required`, `defaultValue` |

#### 特殊参数类型

| 参数类型                     | 描述         |
|--------------------------|------------|
| `McpSyncServerExchange`  | 同步服务器交换上下文 |
| `McpAsyncServerExchange` | 异步服务器交换上下文 |
| `McpTransportContext`    | 传输上下文      |
| `McpMeta`                | 元数据信息      |

## 使用示例

### 使用 MCP Inspector 调试

[MCP Inspector](https://github.com/modelcontextprotocol/inspector) 是官方提供的 MCP 调试客户端，支持浏览器 UI 和 CLI
两种交互方式。

```bash
npx @modelcontextprotocol/inspector
```

启动后会自动打开浏览器，在 UI 中设置：

- **Transport Type**: `Streamable HTTP`
- **URL**: `http://localhost:8080/mcp`

### 在 Cursor 中使用

1. 打开项目根目录下的 `.cursor/mcp.json`（或在 Cursor 设置中添加 MCP Server）
2. 添加以下配置：

```json
{
  "mcpServers": {
    "my-mcp-server": {
      "url": "http://localhost:8080/mcp",
      "headers": {
        "Authorization": "Bearer your-token-here"
      }
    }
  }
}
```

3. 重启 Cursor，在对话中即可调用 `add`、`get_authorization_header` 等工具

### 在 Claude Desktop 中使用

在 Claude Desktop 的 MCP 配置中添加：

```json
{
  "mcpServers": {
    "my-mcp-server": {
      "type": "http",
      "url": "http://localhost:8080/mcp",
      "headers": {
        "Authorization": "Bearer your-token-here"
      }
    }
  }
}
```

## 参考文档

- [Spring AI MCP Overview](https://docs.spring.io/spring-ai/reference/2.0-SNAPSHOT/api/mcp/mcp-overview.html)
- [MCP Annotations](https://docs.spring.io/spring-ai/reference/2.0-SNAPSHOT/api/mcp/mcp-annotations-overview.html)
- [Model Context Protocol Specification](https://modelcontextprotocol.io/)
