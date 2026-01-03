package org.cowary.air_monitor_cli.command;

import jakarta.inject.Singleton;
import org.cowary.air_monitor_cli.service.AgentService;
import org.cowary.air_monitor_cli.service.CommandService;
import org.jline.reader.LineReader;
import picocli.CommandLine.Command;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

@Command(name = "run", description = "Run command interactively", mixinStandardHelpOptions = true)
@Singleton
public class RunInteractiveCommand implements Callable<Integer> {

    private final CommandService commandService;
    private final AgentService agentService;
    private final LineReader lineReader;

    public RunInteractiveCommand(
            CommandService commandService,
            AgentService agentService,
            LineReader lineReader
    ) {
        this.commandService = commandService;
        this.agentService = agentService;
        this.lineReader = lineReader;
    }

    @Override
    public Integer call() throws Exception {
        return runInteractiveWorkflow();
    }

    private int runInteractiveWorkflow() throws Exception {
        System.out.println("Starting interactive command execution...");

        // Шаг 1: Выбор команды
        var selectedCommand = selectCommand();
        if (selectedCommand == null) {
            System.out.println("No command selected. Exiting.");
            return 1;
        }

        System.out.println("Selected command: " + selectedCommand);

        // Шаг 2: Выбор агентов
        List<String> selectedAgents = selectAgents();
        if (selectedAgents.isEmpty()) {
            System.out.println("No agents selected. Exiting.");
            return 1;
        }

        System.out.println("Selected agents: " + selectedAgents.stream()
//                .map(AgentDto::getName)
                .collect(Collectors.joining(", ")));

        // Шаг 3: Подтверждение и выполнение
        if (!confirmExecution(selectedCommand, selectedAgents)) {
            System.out.println("Execution cancelled.");
            return 0;
        }

        // Шаг 4: Выполнение команды
        String result = executeCommand(selectedCommand, selectedAgents);
        displayResult(result);

        return 0;
    }

    private String selectCommand() throws IOException {
        System.out.println("\nAvailable commands:");
        List<String> commands = commandService.getListCommands();

        if (commands.isEmpty()) {
            System.out.println("No commands available");
            return null;
        }

        // Выводим список команд с нумерацией
        Map<Integer, String> commandMap = new HashMap<>();
        for (int i = 0; i < commands.size(); i++) {
            String cmd = commands.get(i);
            System.out.printf("%2d) %s\n", i + 1, cmd);
            commandMap.put(i + 1, cmd);
        }

        // Запрашиваем выбор
        while (true) {
            String input = lineReader.readLine("\nSelect command number (or 'q' to quit): ");
            if (input == null || "q".equalsIgnoreCase(input.trim())) {
                return null;
            }

            try {
                int choice = Integer.parseInt(input.trim());
                if (commandMap.containsKey(choice)) {
                    return commandMap.get(choice);
                } else {
                    System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private List<String> selectAgents() throws IOException {
        System.out.println("\nAvailable agents:");
        List<String> agents = agentService.getListAgents();

        if (agents.isEmpty()) {
            System.out.println("No agents available");
            return Collections.emptyList();
        }

        // Выводим список агентов с нумерацией
        Map<Integer, String> agentMap = new HashMap<>();
        for (int i = 0; i < agents.size(); i++) {
            String agent = agents.get(i);
            System.out.printf("%2d) %s\n", i + 1, agent);
            agentMap.put(i + 1, agent);
        }

        System.out.println("\nEnter agent numbers separated by commas (e.g., '1,3,5')");
        System.out.println("Or enter 'all' to select all agents");
        System.out.println("Or 'q' to quit");

        while (true) {
            String input = lineReader.readLine("\nSelect agents: ");
            if (input == null || "q".equalsIgnoreCase(input.trim())) {
                return Collections.emptyList();
            }

            if ("all".equalsIgnoreCase(input.trim())) {
                return new ArrayList<>(agentMap.values());
            }

            try {
                List<String> selected = new ArrayList<>();
                String[] choices = input.split(",");

                for (String choiceStr : choices) {
                    int choice = Integer.parseInt(choiceStr.trim());
                    if (agentMap.containsKey(choice)) {
                        selected.add(agentMap.get(choice));
                    } else {
                        System.out.println("Invalid agent number: " + choice);
                    }
                }

                if (!selected.isEmpty()) {
                    return selected;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input format. Please use numbers separated by commas.");
            }
        }
    }

    private boolean confirmExecution(String command, List<String> agents) throws IOException {
        System.out.println("\nExecution summary:");
        System.out.println("Command: " + command);
        System.out.println("Agents: " + agents.size());
        System.out.println("Agent names: " + agents.stream()
                .collect(Collectors.joining(", ")));

        while (true) {
            String input = lineReader.readLine("\nConfirm execution? (y/n): ");
            if (input == null) {
                return false;
            }

            String choice = input.trim().toLowerCase();
            if ("y".equals(choice) || "yes".equals(choice)) {
                return true;
            } else if ("n".equals(choice) || "no".equals(choice)) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'");
        }
    }

    private String executeCommand(String command, List<String> agents) {
        System.out.println("\nExecuting command...");
        List<String> agentIds = agents.stream()
//                .map(String::getId)
                .collect(Collectors.toList());

        try {
            return "SUCCESS";
//            return agentService.executeCommand(command.getId(), agentIds);
        } catch (Exception e) {
            System.err.println("Execution failed: " + e.getMessage());
            throw e;
        }
    }

    private void displayResult(String result) {
        System.out.println("\nExecution result:");
        System.out.println("Message: " + result);

    }
}
