package com.LearnSpring.SpringProjectMCP.config;

import com.LearnSpring.SpringProjectMCP.tool.LearningTools;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McpServerConfigTest {

    @Test
    void learningToolCallbackProviderExposesAllTools() {
        McpServerConfig config = new McpServerConfig();
        ToolCallbackProvider provider = config.learningToolCallbackProvider(new LearningTools());

        List<String> toolNames = Arrays.stream(provider.getToolCallbacks())
                .map(cb -> cb.getToolDefinition().name())
                .toList();

        assertEquals(3, toolNames.size());
        assertTrue(toolNames.containsAll(List.of("getCurrentDateTime", "getLessonInfo", "addNumbers")));
    }
}

