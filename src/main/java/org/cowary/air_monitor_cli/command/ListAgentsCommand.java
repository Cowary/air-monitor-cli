package org.cowary.air_monitor_cli.command;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.cowary.air_monitor_cli.service.AgentService;
import org.slf4j.MDC;
import picocli.CommandLine.Command;

@Singleton
@Slf4j
@Command(name = "list-agents", description = "List all registered agents")
public class ListAgentsCommand implements Runnable {

    @Inject
    private AgentService agentService;

    @Override
    public void run() {
        MDC.put("command", "list-agents");
        try {
            log.info("Executing list-agents command");
            String result = agentService.listAgents();
            System.out.println(result);
            log.info("list-agents command completed successfully");
        } catch (Exception e) {
            log.error("Error listing agents", e);
            System.out.println("Error: " + e.getMessage());
        } finally {
            MDC.clear();
        }
    }
}
