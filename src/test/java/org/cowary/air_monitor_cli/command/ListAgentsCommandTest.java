package org.cowary.air_monitor_cli.command;

import org.cowary.air_monitor_cli.service.AgentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListAgentsCommandTest {

    @Mock
    private AgentService agentService;

    @InjectMocks
    private ListAgentsCommand listAgentsCommand;

    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outputStream));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void run_shouldPrintAgentsList() {
        // Arrange
        String expectedOutput = "Agent1\nAgent2\nAgent3";
        when(agentService.listAgents()).thenReturn(expectedOutput);

        // Act
        listAgentsCommand.run();

        // Assert
        assertThat(outputStream.toString()).contains(expectedOutput);
        verify(agentService, times(1)).listAgents();
    }

    @Test
    void run_shouldHandleException() {
        // Arrange
        String errorMessage = "Failed to list agents: 500";
        when(agentService.listAgents()).thenThrow(new RuntimeException(errorMessage));

        // Act
        listAgentsCommand.run();

        // Assert
        assertThat(outputStream.toString()).contains("Error: " + errorMessage);
        verify(agentService, times(1)).listAgents();
    }
}
