package org.cowary.air_monitor_cli;

import io.micronaut.configuration.picocli.MicronautFactory;
import io.micronaut.context.ApplicationContext;
import io.micronaut.context.env.Environment;
import lombok.extern.slf4j.Slf4j;
import org.cowary.air_monitor_cli.command.AirMonitorCommands;
import org.jline.builtins.ConfigurationPath;
import org.jline.console.SystemRegistry;
import org.jline.console.impl.Builtins;
import org.jline.console.impl.SystemRegistryImpl;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import picocli.CommandLine;
import picocli.shell.jline3.PicocliCommands;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Supplier;

@Slf4j
public class AirMonitorCliApplication {

    public static void main(String[] args) {
        try (ApplicationContext context = ApplicationContext.run(Environment.CLI)) {
            log.debug("Air Monitor CLI application started");

            AirMonitorCommands commands = context.getBean(AirMonitorCommands.class);
            MicronautFactory micronautFactory = new MicronautFactory(context);
            CommandLine cmd = new CommandLine(commands, micronautFactory);
            PicocliCommands picocliCommands = new PicocliCommands(cmd);

            Terminal terminal = TerminalBuilder.builder()
                    .system(true)
                    .build();

            Supplier<Path> workDir = () -> Paths.get(System.getProperty("user.dir"));
            Builtins builtins = new Builtins(workDir, new ConfigurationPath(workDir.get(), workDir.get()), null);

            Parser parser = new DefaultParser();
            SystemRegistry systemRegistry = new SystemRegistryImpl(parser, terminal, workDir, null);
            systemRegistry.setCommandRegistries(builtins, picocliCommands);
            systemRegistry.register("help", picocliCommands);

            LineReader lineReader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .completer(systemRegistry.completer())
                    .parser(parser)
                    .variable(LineReader.LIST_MAX, 50)
                    .build();

            String line;
            while (true) {
                try {
                    String prompt = "air-monitor-cli> ";
                    line = lineReader.readLine(prompt, null, (MaskingCallback) null, null);
                    if (line == null || "exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line)) {
                        break;
                    }
                    line = line.trim();
                    if (line.isEmpty()) {
                        continue;
                    }
                    systemRegistry.cleanUp();
                    systemRegistry.execute(line);
                } catch (EndOfFileException e) {
                    System.out.println("Exiting...");
                    break;
                } catch (Exception e) {
                    log.error("Error while running command: {}", e.getMessage(), e);
                    System.err.println("Error: " + e.getMessage());
                }
            }
            log.debug("Air Monitor CLI application finished");
        } catch (IOException e) {
            log.error("Не удалось инициализировать терминал", e);
            throw new RuntimeException("Ошибка ввода-вывода при запуске CLI", e);
        }
    }
}
