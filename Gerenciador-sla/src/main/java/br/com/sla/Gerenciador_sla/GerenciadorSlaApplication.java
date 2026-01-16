package br.com.sla.Gerenciador_sla;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class GerenciadorSlaApplication {

	public static void main(String[] args) {
		SpringApplication.run(GerenciadorSlaApplication.class, args);
	}

}
