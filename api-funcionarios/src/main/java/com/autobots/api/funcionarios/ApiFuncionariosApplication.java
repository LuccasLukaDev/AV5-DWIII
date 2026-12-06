package com.autobots.api.funcionarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

import com.autobots.comum.seguranca.HabilitarAutomanager;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@HabilitarAutomanager
public class ApiFuncionariosApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiFuncionariosApplication.class, args);
	}
}
