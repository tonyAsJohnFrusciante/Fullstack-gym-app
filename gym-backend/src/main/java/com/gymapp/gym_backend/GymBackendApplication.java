package com.gymapp.gym_backend;

import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.entity.enums.Role;
import com.gymapp.gym_backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.TimeZone;

@EnableScheduling
@SpringBootApplication
public class GymBackendApplication {

	public static void main(String[] args) {
		// Set default timezone to Europe/Athens
		TimeZone.setDefault(TimeZone.getTimeZone("Europe/Athens"));
		SpringApplication.run(GymBackendApplication.class, args);
	}

	@Bean
	@Profile("!testcontainers")
	CommandLineRunner seedTemplate(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder
	) {
		return args -> {
			// Seed admin user
			if (userRepository.findByEmail("admin@gym.com").isEmpty()) {
				User admin = new User("Admin", "User", "admin@gym.com", null,
						passwordEncoder.encode("admin123"), Role.ADMIN);
				userRepository.save(admin);
			}
		};
	}

}
