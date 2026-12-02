package com.pegasus.bar.config;

import com.pegasus.bar.model.Funcionario;
import com.pegasus.bar.repository.FuncionarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/plugins/**", "/dist/**", "/images/**")
                        .permitAll()
                        .requestMatchers("/financeiro/**").hasAnyRole("ADMIN", "CAIXA")
                        .requestMatchers("/funcionarios/**").hasRole("ADMIN") // Apenas ADMIN gerencia funcionários
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/comandas", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cria o primeiro administrador automaticamente se não existir nenhum
    // funcionário
    @Bean
    public CommandLineRunner criarAdminInicial(FuncionarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() == 0) {
                Funcionario admin = new Funcionario();
                admin.setNome("Administrador");
                admin.setLogin("admin"); // <-- Campo obrigatório que estava null
                admin.setCpf("123");
                admin.setEmail("admin@bar.com");
                admin.setSenha(encoder.encode("123456"));
                admin.setCargo("ADMIN");
                admin.setAtivo(true);
                repo.save(admin);
            }
        };
    }
}