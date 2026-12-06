package com.autobots.api.catalogo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

import com.autobots.comum.seguranca.HabilitarAutomanager;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@HabilitarAutomanager
public class ApiCatalogoApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiCatalogoApplication.class, args);
	}
}
