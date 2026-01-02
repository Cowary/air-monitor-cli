package org.cowary.air_monitor_cli.command;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.cowary.air_monitor_cli.model.ApiRsCommandListRs;
import org.cowary.air_monitor_cli.service.CommandService;
import org.slf4j.MDC;
import picocli.CommandLine.Command;

@Singleton
@Slf4j
@Command(name = "list-commands", description = "List all available commands")
public class ListCommandsCommand implements Runnable {

    @Inject
    private CommandService commandService;

    @Override
    public void run() {
        MDC.put("command", "list-commands");
        try {
            log.info("Executing list-commands command");
            ApiRsCommandListRs result = commandService.listCommands();
            if (result != null && result.getData() != null) {
                System.out.println("Commands:");
                result.getData().getCommands().forEach(cmd ->
                        System.out.printf("  - ID: %d, Name: %s, Command: %s%n",
                                cmd.getId(), cmd.getName(), cmd.getCommandText()));
                log.info("Found {} commands", result.getData().getCommands().size());
            } else {
                System.out.println("No commands found");
                log.info("No commands found");
            }
            log.info("list-commands command completed successfully");
        } catch (Exception e) {
            log.error("Error listing commands", e);
            System.out.println("Error: " + e.getMessage());
        } finally {
            MDC.clear();
        }
    }
}
