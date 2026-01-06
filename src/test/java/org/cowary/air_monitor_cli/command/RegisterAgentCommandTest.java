package org.cowary.air_monitor_cli.command;

import org.cowary.air_monitor_cli.model.RegisterDto;
import org.cowary.air_monitor_cli.service.AgentService;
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
class RegisterAgentCommandTest {

    @Mock
    private AgentService agentService;

    @InjectMocks
    private RegisterAgentCommand registerAgentCommand;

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
    void run_shouldRegisterAgentWithAllParameters() {
        // Arrange
        String name = "TestAgent";
        String ipAddress = "192.168.1.100";
        Integer port = 8080;
        String expectedResponse = "Agent registered successfully";

        CommandLine cmd = new CommandLine(registerAgentCommand);
        cmd.parseArgs("-n", name, "-i", ipAddress, "-p", String.valueOf(port));

        when(agentService.registerAgent(any(RegisterDto.class))).thenReturn(expectedResponse);

        // Act
        registerAgentCommand.run();

        // Assert
        ArgumentCaptor<RegisterDto> captor = ArgumentCaptor.forClass(RegisterDto.class);
        verify(agentService, times(1)).registerAgent(captor.capture());

        RegisterDto capturedDto = captor.getValue();
        assertThat(capturedDto.getName()).isEqualTo(name);
        assertThat(capturedDto.getIpAddress()).isEqualTo(ipAddress);
        assertThat(capturedDto.getPort()).isEqualTo(port);

        assertThat(outputStream.toString()).contains(expectedResponse);
    }

    @Test
    void run_shouldRegisterAgentWithOnlyName() {
        // Arrange
        String name = "TestAgent";
        String expectedResponse = "Agent registered successfully";

        CommandLine cmd = new CommandLine(registerAgentCommand);
        cmd.parseArgs("-n", name);

        when(agentService.registerAgent(any(RegisterDto.class))).thenReturn(expectedResponse);

        // Act
        registerAgentCommand.run();

        // Assert
        ArgumentCaptor<RegisterDto> captor = ArgumentCaptor.forClass(RegisterDto.class);
        verify(agentService, times(1)).registerAgent(captor.capture());

        RegisterDto capturedDto = captor.getValue();
        assertThat(capturedDto.getName()).isEqualTo(name);
        assertThat(capturedDto.getIpAddress()).isNull();
        assertThat(capturedDto.getPort()).isNull();

        assertThat(outputStream.toString()).contains(expectedResponse);
    }

    @Test
    void run_shouldHandleException() {
        // Arrange
        String name = "TestAgent";
        String errorMessage = "Failed to register agent: 400";

        CommandLine cmd = new CommandLine(registerAgentCommand);
        cmd.parseArgs("-n", name);

        when(agentService.registerAgent(any(RegisterDto.class)))
                .thenThrow(new RuntimeException(errorMessage));

        // Act
        registerAgentCommand.run();

        // Assert
        assertThat(outputStream.toString()).contains("Error: " + errorMessage);
        verify(agentService, times(1)).registerAgent(any(RegisterDto.class));
    }
}
