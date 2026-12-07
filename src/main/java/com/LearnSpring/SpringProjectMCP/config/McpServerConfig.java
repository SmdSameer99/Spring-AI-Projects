package com.LearnSpring.SpringProjectMCP.config;

import com.LearnSpring.SpringProjectMCP.tool.LearningTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Step 6: Registers our @Tool methods (LearningTools) with the Spring AI MCP Server
 * so external MCP clients (MCP Inspector, IDEs, Claude Desktop, or Spring AI MCP clients)
 * can discover and invoke them over http://localhost:8080/sse.
 */
@Configuration
public class McpServerConfig {

    @Bean
    public ToolCallbackProvider learningToolCallbackProvider(LearningTools learningTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(learningTools)
                .build();
    }
}

