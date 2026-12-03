package com.pegasus.bar.controller;

import java.time.LocalDateTime;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pegasus.bar.model.Comanda;
import com.pegasus.bar.model.Funcionario;
import com.pegasus.bar.model.StatusComanda;
import com.pegasus.bar.repository.ComandaRepository;
import com.pegasus.bar.repository.ProdutoRepository;
import com.pegasus.bar.service.ComandaService;
import com.pegasus.bar.service.FinanceiroService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/comandas")
@RequiredArgsConstructor
public class ComandaController {

    private final ComandaRepository comandaRepository;
    private final ProdutoRepository produtoRepository;
    private final ComandaService comandaService;
    private final FinanceiroService financeiroService;

    @GetMapping("/home")
    public String home(Model model) {
        return "template"; // template.html
    }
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
    public String fecharComanda(@PathVariable Long id,
                                @RequestParam(defaultValue = "DINHEIRO") String formaPagamento,
                                @AuthenticationPrincipal Funcionario usuarioLogado) {
        // 1. Fecha a comanda, calcula total e atualiza status/dataFechamento
        Comanda comandaFechada = comandaService.fecharComanda(id);

        // 2. Lança automaticamente como ENTRADA no módulo financeiro
        financeiroService.registrarEntradaComanda(comandaFechada, formaPagamento, usuarioLogado);

        // 3. Redireciona para o cupom imprimível passando a forma de pagamento escolhida
        return "redirect:/comandas/" + id + "/cupom?pagamento=" + formaPagamento;
    }

    @GetMapping("/{id}/cupom")
    public String imprimirCupom(@PathVariable Long id,
                                @RequestParam(required = false, defaultValue = "DINHEIRO") String pagamento,
                                Model model) {
        Comanda comanda = comandaService.buscarPorId(id);
        model.addAttribute("comanda", comanda);
        model.addAttribute("formaPagamento", pagamento);
        return "comandas/cupom";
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

}