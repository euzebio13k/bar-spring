package com.pegasus.bar.model;

import jakarta.persistence.*;
import lombok.Data;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

@Entity
@Data 
public class Funcionario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String login; // Pode ser e-mail ou usuário


    @Column(nullable = false, unique = true)
    private String cpf; // Pode ser e-mail ou usuário

    @Column(nullable = false, unique = true)
    private String email; // Pode ser e-mail ou usuário

    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    private String cargo; // Ex: ADMIN, GARCOM, CAIXA

    private boolean ativo = true;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + this.cargo));
    }

    @Override
    public String getPassword() { return this.senha; }

    @Override
    public String getUsername() { return this.login; }

    @Override
    public boolean isEnabled() { return this.ativo; }

    // Getters e Setters (id, nome, login, senha, cargo, ativo)
}