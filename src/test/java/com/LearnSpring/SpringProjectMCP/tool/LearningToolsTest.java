package com.LearnSpring.SpringProjectMCP.tool;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningToolsTest {

    private final LearningTools tools = new LearningTools();

    @Test
    void getCurrentDateTimeReturnsFormattedTimestamp() {
        String now = tools.getCurrentDateTime();
        assertFalse(now.isBlank());
        assertTrue(now.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void getLessonInfoReturnsKnownAndFallbackMessages() {
        assertTrue(tools.getLessonInfo(5).contains("Tool Calling"));
        assertTrue(tools.getLessonInfo(99).contains("Valid steps are 1 through 6"));
    }

    @Test
    void addNumbersComputesExactSum() {
        assertEquals(42, tools.addNumbers(17, 25));
    }
}

