package com.autobots.api.clientes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

import com.autobots.comum.seguranca.HabilitarAutomanager;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@HabilitarAutomanager
public class ApiClientesApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiClientesApplication.class, args);
	}
}
