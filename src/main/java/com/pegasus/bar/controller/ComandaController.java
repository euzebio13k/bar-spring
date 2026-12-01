package com.pegasus.bar.controller;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pegasus.bar.model.Comanda;
import com.pegasus.bar.model.StatusComanda;
import com.pegasus.bar.repository.ComandaRepository;
import com.pegasus.bar.repository.ProdutoRepository;
import com.pegasus.bar.service.ComandaService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/comandas")
@RequiredArgsConstructor
public class ComandaController {

    private final ComandaRepository comandaRepository;
    private final ProdutoRepository produtoRepository;
    private final ComandaService comandaService;

    // Tela principal com o mapa de mesas/comandas abertas
    @GetMapping
    public String listarComandas(Model model) {
        model.addAttribute("comandasAbertas", comandaRepository.findByStatus(StatusComanda.ABERTA));
        return "comandas/painel"; // templates/comandas/painel.html
    }

    // Tela de detalhes da comanda para lançar pedidos
    @GetMapping("/{id}")
    public String detalhesComanda(@PathVariable Long id, Model model) {
        model.addAttribute("comanda", comandaRepository.findById(id).orElseThrow());
        model.addAttribute("produtos", produtoRepository.findAll());
        return "comandas/detalhes";
    }

    @PostMapping("/{id}/adicionar-item")
    public String adicionarItem(@PathVariable Long id, @RequestParam Long produtoId, @RequestParam Integer quantidade) {
        comandaService.adicionarItem(id, produtoId, quantidade);
        return "redirect:/comandas/" + id;
    }

    @PostMapping("/{id}/fechar")
    public String fecharComanda(@PathVariable Long id) {
        comandaService.fecharComanda(id);
        return "redirect:/comandas/" + id + "/cupom";
    }

    @PostMapping("/abrir")
    public String abrirComanda(@RequestParam String identificador) {
        Comanda novaComanda = new Comanda();
        novaComanda.setIdentificador(identificador.trim());
        novaComanda.setStatus(StatusComanda.ABERTA);
        novaComanda.setDataAbertura(LocalDateTime.now());

        Comanda comandaSalva = comandaRepository.save(novaComanda);

        // Redireciona de volta para o painel (ou use "redirect:/comandas/" +
        // comandaSalva.getId() para ir direto aos pedidos)
        return "redirect:/comandas";
    }

    @GetMapping("/{id}/cupom")
    public String imprimirCupom(@PathVariable Long id, Model model) {
        Comanda comanda = comandaService.buscarPorId(id); // Garanta que traga os itens carregados
        model.addAttribute("comanda", comanda);
        return "comandas/cupom";
    }
}