package com.pegasus.bar.controller;

import com.pegasus.bar.model.Funcionario;
import com.pegasus.bar.repository.FuncionarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class FuncionarioController {

    private final FuncionarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public FuncionarioController(FuncionarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/funcionarios")
    public String listar(Model model) {
        model.addAttribute("funcionarios", repository.findAll());
        model.addAttribute("funcionario", new Funcionario());
        return "funcionarios/listar";
    }

    @PostMapping("/funcionarios/salvar")
    public String salvar(@ModelAttribute Funcionario funcionario) {
        // Criptografa a senha antes de gravar no MariaDB
        funcionario.setSenha(passwordEncoder.encode(funcionario.getSenha()));
        repository.save(funcionario);
        return "redirect:/funcionarios";
    }
}