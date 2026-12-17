package com.logolling.logolling_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// La API autentica con JWT. Evitamos la cuenta temporal que Spring imprimiría en el arranque.
@SpringBootApplication(exclude = org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration.class)
public class LogollingApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogollingApiApplication.class, args);
	}

}
