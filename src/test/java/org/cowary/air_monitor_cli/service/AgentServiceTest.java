package org.cowary.air_monitor_cli.service;

import io.micronaut.http.client.exceptions.HttpClientResponseException;
import org.cowary.air_monitor_cli.api.AgentControllerApi;
import org.cowary.air_monitor_cli.model.RegisterDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    @Mock
    private AgentControllerApi agentControllerApi;

    @InjectMocks
    private AgentService agentService;

    private RegisterDto registerDto;

    @BeforeEach
    void setUp() {
        registerDto = new RegisterDto();
        registerDto.setName("TestAgent");
        registerDto.setIpAddress("192.168.1.100");
        registerDto.setPort(8080);
    }

    @Test
    void registerAgent_shouldReturnResponse() {
        // Arrange
        String expectedResponse = "Agent registered successfully";
        when(agentControllerApi.register(registerDto)).thenReturn(expectedResponse);

        // Act
        String result = agentService.registerAgent(registerDto);

        // Assert
        assertThat(result).isEqualTo(expectedResponse);
        verify(agentControllerApi, times(1)).register(registerDto);
    }

    @Test
    void registerAgent_shouldThrowRuntimeExceptionOnHttpClientError() {
        // Arrange
        HttpClientResponseException exception = mock(HttpClientResponseException.class);
        when(exception.getStatus()).thenReturn(io.micronaut.http.HttpStatus.BAD_REQUEST);
        when(agentControllerApi.register(registerDto)).thenThrow(exception);

        // Act & Assert
        assertThatThrownBy(() -> agentService.registerAgent(registerDto))
                .isInstanceOf(RuntimeException.class);
        verify(agentControllerApi, times(1)).register(registerDto);
    }

    @Test
    void registerAgent_shouldThrowRuntimeExceptionOnGenericError() {
        // Arrange
        when(agentControllerApi.register(registerDto)).thenThrow(new RuntimeException("Network error"));

        // Act & Assert
        assertThatThrownBy(() -> agentService.registerAgent(registerDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to register agent");
        verify(agentControllerApi, times(1)).register(registerDto);
    }

    @Test
    void listAgents_shouldReturnResponse() {
        // Arrange
        String expectedResponse = "Agent1\nAgent2\nAgent3";
        when(agentControllerApi.callList()).thenReturn(expectedResponse);

        // Act
        String result = agentService.listAgents();

        // Assert
        assertThat(result).isEqualTo(expectedResponse);
        verify(agentControllerApi, times(1)).callList();
    }

    @Test
    void listAgents_shouldThrowRuntimeExceptionOnHttpClientError() {
        // Arrange
        HttpClientResponseException exception = mock(HttpClientResponseException.class);
        when(exception.getStatus()).thenReturn(io.micronaut.http.HttpStatus.INTERNAL_SERVER_ERROR);
        when(agentControllerApi.callList()).thenThrow(exception);

        // Act & Assert
        assertThatThrownBy(() -> agentService.listAgents())
                .isInstanceOf(RuntimeException.class);
        verify(agentControllerApi, times(1)).callList();
    }

    @Test
    void getListAgents_shouldReturnList() {
        // Arrange
        String expectedResponse = "Agent1\nAgent2\nAgent3";
        when(agentControllerApi.callList()).thenReturn(expectedResponse);

        // Act
        var result = agentService.getListAgents();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(expectedResponse);
        verify(agentControllerApi, times(1)).callList();
    }
}
