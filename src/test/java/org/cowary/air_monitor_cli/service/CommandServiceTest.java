package org.cowary.air_monitor_cli.service;

import io.micronaut.http.client.exceptions.HttpClientResponseException;
import org.cowary.air_monitor_cli.api.CommandControllerApi;
import org.cowary.air_monitor_cli.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandServiceTest {

    @Mock
    private CommandControllerApi commandControllerApi;

    @InjectMocks
    private CommandService commandService;

    private CommandRq commandRq;
    private ExecutionCommandRq executionCommandRq;

    @BeforeEach
    void setUp() {
        commandRq = new CommandRq();
        commandRq.setName("test-command");
        commandRq.setCommandText("ls -la");

        executionCommandRq = new ExecutionCommandRq();
        executionCommandRq.setCommand("df -h");
        executionCommandRq.setAgentName("TestAgent");
    }

    @Test
    void addCommand_shouldReturnResponse() {
        // Arrange
        ApiRsCommandRs expectedResponse = new ApiRsCommandRs();
        CommandRs commandRs = new CommandRs();
        commandRs.setName("test-command");
        expectedResponse.setData(commandRs);

        when(commandControllerApi.addCommand(commandRq)).thenReturn(expectedResponse);

        // Act
        ApiRsCommandRs result = commandService.addCommand(commandRq);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getData().getName()).isEqualTo("test-command");
        verify(commandControllerApi, times(1)).addCommand(commandRq);
    }

    @Test
    void addCommand_shouldThrowRuntimeExceptionOnHttpClientError() {
        // Arrange
        HttpClientResponseException exception = mock(HttpClientResponseException.class);
        when(exception.getStatus()).thenReturn(io.micronaut.http.HttpStatus.BAD_REQUEST);
        when(commandControllerApi.addCommand(commandRq)).thenThrow(exception);

        // Act & Assert
        assertThatThrownBy(() -> commandService.addCommand(commandRq))
                .isInstanceOf(RuntimeException.class);
        verify(commandControllerApi, times(1)).addCommand(commandRq);
    }

    @Test
    void listCommands_shouldReturnResponse() {
        // Arrange
        ApiRsCommandListRs expectedResponse = new ApiRsCommandListRs();
        CommandListRs data = new CommandListRs();
        CommandRs cmd1 = new CommandRs();
        cmd1.setName("cmd1");
        cmd1.setCommandText("ls");
        CommandRs cmd2 = new CommandRs();
        cmd2.setName("cmd2");
        cmd2.setCommandText("df");
        data.setCommands(List.of(cmd1, cmd2));
        expectedResponse.setData(data);

        when(commandControllerApi.listCommands()).thenReturn(expectedResponse);

        // Act
        ApiRsCommandListRs result = commandService.listCommands();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getData().getCommands()).hasSize(2);
        verify(commandControllerApi, times(1)).listCommands();
    }

    @Test
    void getListCommands_shouldReturnCommandNames() {
        // Arrange
        ApiRsCommandListRs response = new ApiRsCommandListRs();
        CommandListRs data = new CommandListRs();
        CommandRs cmd1 = new CommandRs();
        cmd1.setName("cmd1");
        cmd1.setCommandText("ls");
        CommandRs cmd2 = new CommandRs();
        cmd2.setName("cmd2");
        cmd2.setCommandText("df");
        data.setCommands(List.of(cmd1, cmd2));
        response.setData(data);

        when(commandControllerApi.listCommands()).thenReturn(response);

        // Act
        List<String> result = commandService.getListCommands();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly("cmd1", "cmd2");
        verify(commandControllerApi, times(1)).listCommands();
    }

    @Test
    void sendCommand_shouldReturnResponse() {
        // Arrange
        String expectedResponse = "Command executed successfully";
        when(commandControllerApi.sendCommand(executionCommandRq)).thenReturn(expectedResponse);

        // Act
        String result = commandService.sendCommand(executionCommandRq);

        // Assert
        assertThat(result).isEqualTo(expectedResponse);
        verify(commandControllerApi, times(1)).sendCommand(executionCommandRq);
    }

    @Test
    void sendCommand_shouldThrowRuntimeExceptionOnHttpClientError() {
        // Arrange
        HttpClientResponseException exception = mock(HttpClientResponseException.class);
        when(exception.getStatus()).thenReturn(io.micronaut.http.HttpStatus.INTERNAL_SERVER_ERROR);
        when(commandControllerApi.sendCommand(executionCommandRq)).thenThrow(exception);

        // Act & Assert
        assertThatThrownBy(() -> commandService.sendCommand(executionCommandRq))
                .isInstanceOf(RuntimeException.class);
        verify(commandControllerApi, times(1)).sendCommand(executionCommandRq);
    }

    @Test
    void sendCommandWithAiAnalyze_shouldReturnResponse() {
        // Arrange
        String expectedResponse = "AI analysis completed";
        when(commandControllerApi.sendCommandWithAiAnalyze(executionCommandRq)).thenReturn(expectedResponse);

        // Act
        String result = commandService.sendCommandWithAiAnalyze(executionCommandRq);

        // Assert
        assertThat(result).isEqualTo(expectedResponse);
        verify(commandControllerApi, times(1)).sendCommandWithAiAnalyze(executionCommandRq);
    }

    @Test
    void sendCommandWithAiAnalyze_shouldThrowRuntimeExceptionOnHttpClientError() {
        // Arrange
        HttpClientResponseException exception = mock(HttpClientResponseException.class);
        when(exception.getStatus()).thenReturn(io.micronaut.http.HttpStatus.SERVICE_UNAVAILABLE);
        when(commandControllerApi.sendCommandWithAiAnalyze(executionCommandRq)).thenThrow(exception);

        // Act & Assert
        assertThatThrownBy(() -> commandService.sendCommandWithAiAnalyze(executionCommandRq))
                .isInstanceOf(RuntimeException.class);
        verify(commandControllerApi, times(1)).sendCommandWithAiAnalyze(executionCommandRq);
    }
}
