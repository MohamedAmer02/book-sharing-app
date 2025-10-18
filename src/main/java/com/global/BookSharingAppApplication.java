package com.global;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

import com.global.role.Role;
import com.global.role.RoleRepository;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableAsync
public class BookSharingAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookSharingAppApplication.class, args);
	}
	@Bean
	public CommandLineRunner runner(RoleRepository roleRepository) {
	    return args -> {
	        if (roleRepository.findByName("USER").isEmpty()) {
	            roleRepository.save(Role.builder()
	                .name("USER")
	                .build());
	        }
	    };
	}

}
