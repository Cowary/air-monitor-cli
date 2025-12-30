package org.cowary.air_monitor_cli;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.shell.command.annotation.CommandScan;

@SpringBootApplication
@CommandScan
public class AirMonitorCliApplication {

	public static void main(String[] args) {
		SpringApplication.run(AirMonitorCliApplication.class, args);
	}

}
