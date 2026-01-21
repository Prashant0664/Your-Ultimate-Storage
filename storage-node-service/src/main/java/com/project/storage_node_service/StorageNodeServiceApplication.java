package com.project.storage_node_service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class StorageNodeServiceApplication {

	public static void main(String[] args) {
		System.out.println("PRINTING THE STATEMENTS FOR YOU!!!");
		SpringApplication.run(StorageNodeServiceApplication.class, args);
	}

	@Bean
	public CommandLineRunner commandLineRunner(){
		return runner->{
			System.out.println("PRINTING THE STATEMENTS FOR YOU!!!");
			System.out.println("PRINTING THE STATEMENTS FOR YOU!!!");
		};
	}
}
