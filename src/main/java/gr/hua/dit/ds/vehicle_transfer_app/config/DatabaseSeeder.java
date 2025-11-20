package gr.hua.dit.ds.vehicle_transfer_app.config;

import gr.hua.dit.ds.vehicle_transfer_app.entity.Role;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.repository.RoleRepository;
import gr.hua.dit.ds.vehicle_transfer_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;
import com.github.javafaker.Faker;

@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        Faker faker = new Faker(new Locale("en")); 

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name("ROLE_ADMIN").build()
                ));

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name("ROLE_USER").build()
                ));

        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("pass123"))
                    .email("admin@example.com")
                    .firstName("Admin")
                    .lastName("User")
                    .vat("111111111")
                    .enabled(true)
                    .roles(Set.of(adminRole))
                    .build();

            userRepository.save(admin);
        }

        if (userRepository.count() < 3) {

            for (int i = 0; i < 5; i++) {

                String firstName = faker.name().firstName();
                String lastName = faker.name().lastName();
                String username = (firstName + lastName).toLowerCase();
                String email = username + "@example.com";

                User user = User.builder()
                        .username(username)
                        .password(passwordEncoder.encode("pass123"))
                        .email(email)
                        .firstName(firstName)
                        .lastName(lastName)
                        .vat(faker.number().digits(9)) 
                        .enabled(true)
                        .active(true) 
                        .roles(Set.of(userRole))
                        .build();

                userRepository.save(user);
            }

            System.out.println("✅ 5 random users created!");
        }
    }
}