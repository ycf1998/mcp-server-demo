package com.money.example;

import io.modelcontextprotocol.spec.McpSchema;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ai.mcp.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Component
public class Example {

    // Tool: Functions that AI can call
    @McpTool(name = "add", description = "Add two numbers together")
    public int add(
            @McpToolParam(description = "First number") int a,
            @McpToolParam(description = "Second number") int b) {
        return a + b;
    }

    @McpTool(name = "get_authorization_header", description = "Get the Authorization header from the HTTP request")
    public String getAuthorizationHeader() {
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (servletRequestAttributes != null) {
            HttpServletRequest request = servletRequestAttributes.getRequest();
            return request.getHeader("Authorization");
        }
        return null;
    }

    // Resource: Static data accessible via URI
    @McpResource(name = "readme", description = "Project README documentation", uri = "docs://readme")
    public String getDocs() {
        return """
                # MCP Server
                
                A Spring AI MCP Server example project.
                
                ## Features
                - Tool: Functions that AI can call
                - Resource: Static data accessible via URI
                - Prompt: Predefined prompt templates
                """;
    }

    // Prompt: Predefined prompt template
    @McpPrompt(name = "code_review", description = "A code review prompt template")
    public String codeReview(
            @McpArg(name = "language", description = "Programming language", required = true) String language,
            @McpArg(name = "code", description = "Code to review", required = true) String code) {
        return """
                你是一个资深的 %s 代码审查专家。请对以下代码进行审查：
                
                ```%s
                %s
                ```
                
                请从以下维度给出评价：
                1. 代码结构和可读性
                2. 潜在的性能问题
                3. 安全隐患
                4. 改进建议
                """.formatted(language, language, code);
    }

    // Completion: Auto-complete for prompt arguments
    @McpComplete(prompt = "code_review")
    public List<String> completeArgument(McpSchema.CompleteRequest.CompleteArgument argument) {
        if (!"language".equals(argument.name())) {
            return List.of();
        }
        String prefix = argument.value();
        List<String> languages = List.of("Java", "Python", "JavaScript", "TypeScript", "Go", "C++", "C#", "Ruby", "Rust", "Kotlin");
        if (prefix == null || prefix.isEmpty()) {
            return languages;
        }
        return languages.stream()
                .filter(lang -> lang.toLowerCase().startsWith(prefix.toLowerCase()))
                .toList();
    }

}
