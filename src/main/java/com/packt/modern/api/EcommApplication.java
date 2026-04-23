package com.packt.modern.api;

import com.packt.modern.openapi.api.CartApiDelegate;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = {
		"com.packt.modern.api",
		"com.packt.modern.openapi.api"
})
@Slf4j
public class EcommApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommApplication.class, args);
	}

	@Bean
	CommandLineRunner debug(ApplicationContext ctx) {
		return args ->
			log.debug(Arrays.toString(ctx.getBeanNamesForType(
					CartApiDelegate.class)));
	}
}
