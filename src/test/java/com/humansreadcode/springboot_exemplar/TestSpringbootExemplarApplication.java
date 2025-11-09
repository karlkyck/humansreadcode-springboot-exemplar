package com.humansreadcode.springboot_exemplar;

import org.springframework.boot.SpringApplication;

public class TestSpringbootExemplarApplication {

	public static void main(String[] args) {
		SpringApplication.from(SpringbootExemplarApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
