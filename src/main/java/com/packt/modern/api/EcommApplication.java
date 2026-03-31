package com.packt.modern.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.packt.modern.api"})
@EntityScan(basePackages = {"com.packt.modern.api.entity", "com.packt.modern.api.model"})
@EnableJpaRepositories(basePackages = {"com.packt.modern.api.repository"})
public class EcommApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommApplication.class, args);
	}

}
