package org.cowary.air_monitor_cli.service;

import io.micronaut.http.client.exceptions.HttpClientResponseException;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.cowary.air_monitor_cli.api.AgentControllerApi;
import org.cowary.air_monitor_cli.model.RegisterDto;

import java.util.List;

@Slf4j
@Singleton
public class AgentService {

    private final AgentControllerApi agentControllerApi;

    public AgentService(AgentControllerApi agentControllerApi) {
        this.agentControllerApi = agentControllerApi;
    }

    public String registerAgent(RegisterDto registerDto) {
        log.info("Registering agent: {}", registerDto);
        try {
            String response = agentControllerApi.register(registerDto);
            log.info("Agent registered successfully. Response: {}", response);
            return response;
        } catch (HttpClientResponseException e) {
            log.error("Client error while registering agent. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to register agent: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while registering agent", e);
            throw new RuntimeException("Failed to register agent", e);
        }
    }

    public String listAgents() {
        log.info("Listing all agents");
        try {
            String response = agentControllerApi.callList();
            log.info("Agents listed successfully. Response: {}", response);
            return response;
        } catch (HttpClientResponseException e) {
            log.error("Client error while listing agents. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to list agents: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while listing agents", e);
            throw new RuntimeException("Failed to list agents", e);
        }
    }

    public List<String> getListAgents() {
        log.info("Listing all agents");
        try {
            String response = agentControllerApi.callList();
            log.info("Agents listed successfully. Response: {}", response);
            return List.of(response);
        } catch (HttpClientResponseException e) {
            log.error("Client error while listing agents. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to list agents: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while listing agents", e);
            throw new RuntimeException("Failed to list agents", e);
        }
    }

}