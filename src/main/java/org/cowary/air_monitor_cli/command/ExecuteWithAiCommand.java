package org.cowary.air_monitor_cli.command;

import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.cowary.air_monitor_cli.model.ExecutionCommandRq;
import org.cowary.air_monitor_cli.service.CommandService;
import org.slf4j.MDC;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Slf4j
@Command(name = "execute-ai", description = "Execute a shell command with AI analysis")
public class ExecuteWithAiCommand implements Runnable {

    @Inject
    private CommandService commandService;

    @Option(names = {"-c", "--command"}, description = "Command to execute", required = true)
    private String command;

    @Option(names = {"-a", "--agent"}, description = "Agent name")
    private String agentName;

    @Override
    public void run() {
        MDC.put("command", "execute-ai");
        MDC.put("shellCommand", command);
        if (agentName != null) {
            MDC.put("agentName", agentName);
        }
        try {
            log.info("Executing shell command with AI analysis: {} on agent: {}", command, agentName);
            ExecutionCommandRq executionCommandRq = new ExecutionCommandRq();
            executionCommandRq.setCommand(command);
            executionCommandRq.setAgentName(agentName);

            String result = commandService.sendCommandWithAiAnalyze(executionCommandRq);
            System.out.println(result);
            log.info("Shell command with AI analysis executed successfully");
        } catch (Exception e) {
            log.error("Error executing command with AI", e);
            System.out.println("Error: " + e.getMessage());
        } finally {
            MDC.clear();
        }
    }
}
