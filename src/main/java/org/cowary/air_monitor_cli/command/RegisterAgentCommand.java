package org.cowary.air_monitor_cli.command;

import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.cowary.air_monitor_cli.model.RegisterDto;
import org.cowary.air_monitor_cli.service.AgentService;
import org.slf4j.MDC;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Slf4j
@Command(name = "register-agent", description = "Register a new agent")
public class RegisterAgentCommand implements Runnable {

    @Inject
    private AgentService agentService;

    @Option(names = {"-n", "--name"}, description = "Agent name", required = true)
    private String name;

    @Option(names = {"-i", "--ip"}, description = "Agent IP address")
    private String ipAddress;

    @Option(names = {"-p", "--port"}, description = "Agent port")
    private Integer port;

    @Override
    public void run() {
        MDC.put("command", "register-agent");
        MDC.put("agentName", name);
        try {
            log.info("Executing register-agent command for agent: {}", name);
            RegisterDto registerDto = new RegisterDto();
            registerDto.setName(name);
            registerDto.setIpAddress(ipAddress);
            registerDto.setPort(port);

            String result = agentService.registerAgent(registerDto);
            System.out.println(result);
            log.info("register-agent command completed successfully for agent: {}", name);
        } catch (Exception e) {
            log.error("Error registering agent", e);
            System.out.println("Error: " + e.getMessage());
        } finally {
            MDC.clear();
        }
    }
}
