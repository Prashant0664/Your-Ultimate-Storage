package com.project.coordinator_service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableScheduling
@EnableDiscoveryClient
@EnableJpaRepositories(basePackages = "com.project.coordinator_service.Repository.MYSQL")
@EnableMongoRepositories(
		basePackages = "com.project.coordinator_service.Repository.MONGODB",
		mongoTemplateRef = "mongoTemplate"
)
public class CoordinatorServiceApplication {
	@Autowired  ConfigDebugger configDebugger;
	public static void main(String[] args) {
		SpringApplication.run(CoordinatorServiceApplication.class, args);
	}
	public CommandLineRunner commandLineRunner(){
		return runnner->{
			System.out.println("7654567ugfhbvn ");
			configDebugger.debugConfigs();
		};
	}
}
