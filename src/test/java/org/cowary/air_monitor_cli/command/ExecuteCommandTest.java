package org.cowary.air_monitor_cli.command;

import org.cowary.air_monitor_cli.model.ExecutionCommandRq;
import org.cowary.air_monitor_cli.service.CommandService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExecuteCommandTest {

    @Mock
    private CommandService commandService;

    @InjectMocks
    private ExecuteCommand executeCommand;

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
    void run_shouldExecuteCommandWithAgent() {
        // Arrange
        String command = "ls -la";
        String agentName = "TestAgent";
        String expectedResponse = "Command executed successfully";

        CommandLine cmd = new CommandLine(executeCommand);
        cmd.parseArgs("-c", command, "-a", agentName);

        when(commandService.sendCommand(any(ExecutionCommandRq.class))).thenReturn(expectedResponse);

        // Act
        executeCommand.run();

        // Assert
        ArgumentCaptor<ExecutionCommandRq> captor = ArgumentCaptor.forClass(ExecutionCommandRq.class);
        verify(commandService, times(1)).sendCommand(captor.capture());

        ExecutionCommandRq capturedRq = captor.getValue();
        assertThat(capturedRq.getCommand()).isEqualTo(command);
        assertThat(capturedRq.getAgentName()).isEqualTo(agentName);

        assertThat(outputStream.toString()).contains(expectedResponse);
    }

    @Test
    void run_shouldExecuteCommandWithoutAgent() {
        // Arrange
        String command = "df -h";
        String expectedResponse = "Command executed successfully";

        CommandLine cmd = new CommandLine(executeCommand);
        cmd.parseArgs("-c", command);

        when(commandService.sendCommand(any(ExecutionCommandRq.class))).thenReturn(expectedResponse);

        // Act
        executeCommand.run();

        // Assert
        ArgumentCaptor<ExecutionCommandRq> captor = ArgumentCaptor.forClass(ExecutionCommandRq.class);
        verify(commandService, times(1)).sendCommand(captor.capture());

        ExecutionCommandRq capturedRq = captor.getValue();
        assertThat(capturedRq.getCommand()).isEqualTo(command);
        assertThat(capturedRq.getAgentName()).isNull();

        assertThat(outputStream.toString()).contains(expectedResponse);
    }

    @Test
    void run_shouldHandleException() {
        // Arrange
        String command = "invalid-command";
        String errorMessage = "Failed to send command: 500";

        CommandLine cmd = new CommandLine(executeCommand);
        cmd.parseArgs("-c", command);

        when(commandService.sendCommand(any(ExecutionCommandRq.class)))
                .thenThrow(new RuntimeException(errorMessage));

        // Act
        executeCommand.run();

        // Assert
        assertThat(outputStream.toString()).contains("Error: " + errorMessage);
        verify(commandService, times(1)).sendCommand(any(ExecutionCommandRq.class));
    }
}
