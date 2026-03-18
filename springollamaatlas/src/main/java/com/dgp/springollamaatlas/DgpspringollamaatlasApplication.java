package com.dgp.springollamaatlas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DgpspringollamaatlasApplication {

	public static void main(String[] args) {
		SpringApplication.run(DgpspringollamaatlasApplication.class, args);
	}

}