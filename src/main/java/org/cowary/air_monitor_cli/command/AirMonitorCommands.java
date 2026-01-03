package org.cowary.air_monitor_cli.command;

import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.jline.reader.LineReader;
import picocli.CommandLine.Command;

import java.io.PrintWriter;

@Singleton
@Slf4j
@Command(name = "air-monitor", mixinStandardHelpOptions = true, version = "0.0.1-SNAPSHOT",
        description = "Air Monitor commands",
        subcommands = {
                ListAgentsCommand.class,
                RegisterAgentCommand.class,
                ListCommandsCommand.class,
                ExecuteCommand.class,
                ExecuteWithAiCommand.class,
                RunInteractiveCommand.class,
                TableCommand.class
        })
public class AirMonitorCommands implements Runnable {

    PrintWriter out;

    public AirMonitorCommands() {}

    public void setReader(LineReader reader){
        out = reader.getTerminal().writer();
    }

    @Override
    public void run() {
        System.out.println("Use --help to see available subcommands");
    }
}