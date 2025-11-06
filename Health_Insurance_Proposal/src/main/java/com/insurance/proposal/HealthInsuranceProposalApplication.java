package com.insurance.proposal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;



@EnableJpaRepositories(basePackages = "com.insurance.proposal.repository")
@EntityScan(basePackages = {
        "com.commonModule.entities"  // <- Scan entities in CommonModule
})
@SpringBootApplication
public class HealthInsuranceProposalApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealthInsuranceProposalApplication.class, args);
	}
	
	



}
