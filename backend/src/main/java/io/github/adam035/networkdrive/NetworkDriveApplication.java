package io.github.adam035.networkdrive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class NetworkDriveApplication {

	public static void main(String[] args) {
		SpringApplication.run(NetworkDriveApplication.class, args);
	}

}
