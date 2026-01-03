package org.cowary.air_monitor_cli.service;

import io.micronaut.http.client.exceptions.HttpClientResponseException;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.cowary.air_monitor_cli.api.CommandControllerApi;
import org.cowary.air_monitor_cli.model.*;

import java.util.List;

@Slf4j
@Singleton
public class CommandService {

    private final CommandControllerApi commandControllerApi;

    public CommandService(CommandControllerApi commandControllerApi) {
        this.commandControllerApi = commandControllerApi;
    }

    public ApiRsCommandRs addCommand(CommandRq commandRq) {
        log.info("Adding command: {}", commandRq);
        try {
            ApiRsCommandRs response = commandControllerApi.addCommand(commandRq);
            log.info("Command added successfully. Response: {}", response);
            return response;
        } catch (HttpClientResponseException e) {
            log.error("Client error while adding command. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to add command: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while adding command", e);
            throw new RuntimeException("Failed to add command", e);
        }
    }

    public ApiRsCommandListRs listCommands() {
        log.info("Listing all commands");
        try {
            ApiRsCommandListRs response = commandControllerApi.listCommands();
            log.info("Commands listed successfully. Response: {}", response);
            return response;
        } catch (HttpClientResponseException e) {
            log.error("Client error while listing commands. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to list commands: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while listing commands", e);
            throw new RuntimeException("Failed to list commands", e);
        }
    }

    public List<String> getListCommands() {
        log.info("Listing all commands");
        try {
            var response = commandControllerApi.listCommands();
            log.info("Commands listed successfully. Response: {}", response);
            return response.getData()
                    .getCommands()
                    .stream()
                    .map(CommandRs::getName)
                    .toList();
        } catch (HttpClientResponseException e) {
            log.error("Client error while listing commands. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to list commands: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while listing commands", e);
            throw new RuntimeException("Failed to list commands", e);
        }
    }


    public String sendCommand(ExecutionCommandRq executionCommandRq) {
        log.info("Sending command: {}", executionCommandRq);
        try {
            String response = commandControllerApi.sendCommand(executionCommandRq);
            log.info("Command sent successfully. Response: {}", response);
            return response;
        } catch (HttpClientResponseException e) {
            log.error("Client error while sending command. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to send command: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while sending command", e);
            throw new RuntimeException("Failed to send command", e);
        }
    }

    public String sendCommandWithAiAnalyze(ExecutionCommandRq executionCommandRq) {
        log.info("Sending command with AI analysis: {}", executionCommandRq);
        try {
            String response = commandControllerApi.sendCommandWithAiAnalyze(executionCommandRq);
            log.info("Command sent with AI analysis successfully. Response: {}", response);
            return response;
        } catch (HttpClientResponseException e) {
            log.error("Client error while sending command with AI analysis. Status: {}, Body: {}",
                    e.getStatus(), e.getResponse().getBody(String.class), e);
            throw new RuntimeException("Failed to send command with AI analysis: " + e.getStatus(), e);
        } catch (Exception e) {
            log.error("Error while sending command with AI analysis", e);
            throw new RuntimeException("Failed to send command with AI analysis", e);
        }
    }
}