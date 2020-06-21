package pl.gut.mateusz.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dao.Role;
import pl.gut.mateusz.repository.EmployeeRepository;
import pl.gut.mateusz.repository.RoleRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

@Configuration
public class AppConfig {

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    RestTemplate restTemplate(){
        return new RestTemplate();
    }

    @Bean
    public CommandLineRunner commandLineRunner(RoleRepository roleRepository, EmployeeRepository employeeRepository){

        return args -> {

            Optional<Role> optionalRoleUser = roleRepository.findByName("ROLE_CUSTOMER");
            if (optionalRoleUser.isEmpty()) {
                roleRepository.save(
                        Role.builder()
                                .name("ROLE_CUSTOMER")
                                .build());
            }

            Optional<Role> optionalRoleEmployee = roleRepository.findByName("ROLE_EMPLOYEE");
            if (optionalRoleEmployee.isEmpty()) {
                roleRepository.save(
                        Role.builder()
                                .name("ROLE_EMPLOYEE")
                                .build());
            }

            Optional<Role> optionalRoleSeller = roleRepository.findByName("ROLE_SELLER");
            if (optionalRoleSeller.isEmpty()) {
                roleRepository.save(
                        Role.builder()
                                .name("ROLE_SELLER")
                                .build());
            }

            Optional<Role> optionalRoleManager = roleRepository.findByName("ROLE_MANAGER");
            if (optionalRoleSeller.isEmpty()) {
                roleRepository.save(
                        Role.builder()
                                .name("ROLE_MANAGER")
                                .build());
            }

            Optional<Role> optionalRoleAdmin = roleRepository.findByName("ROLE_ADMIN");
            if (optionalRoleSeller.isEmpty()) {
                roleRepository.save(
                        Role.builder()
                                .name("ROLE_ADMIN")
                                .build());
            }

          /*  Optional<Employee> optionalAdmin = employeeRepository.findByEmailAndDeleted("admin@gmail.com", false);
            if (optionalAdmin.isEmpty()) {
                Employee em = Employee.builder()
                        .email("admin@gmail.com")
                        .password(passwordEncoder().encode("admin"))
                        .birthDate(LocalDate.of(1990,1,1))
                        .blocked(false)
                        .activatedByManager(true)
                        .roles(Collections.singleton(optionalRoleAdmin.get()))
                        .build();

                employeeRepository.save(em);
            }*/
        };
    }
}
