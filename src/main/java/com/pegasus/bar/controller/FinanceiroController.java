package com.pegasus.bar.controller;

import com.pegasus.bar.model.*;
import com.pegasus.bar.service.FinanceiroService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/financeiro")
public class FinanceiroController {

    private final FinanceiroService financeiroService;

    public FinanceiroController(FinanceiroService financeiroService) {
        this.financeiroService = financeiroService;
    }

    @GetMapping
    public String painel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Model model) {

        LocalDate dataInicio = (inicio != null) ? inicio : LocalDate.now();
        LocalDate dataFim = (fim != null) ? fim : LocalDate.now();

        BigDecimal entradas = financeiroService.totalEntradas(dataInicio, dataFim);
        BigDecimal saidas = financeiroService.totalSaidas(dataInicio, dataFim);
        BigDecimal saldo = entradas.subtract(saidas);

        model.addAttribute("movimentacoes", financeiroService.listarPorPeriodo(dataInicio, dataFim));
        model.addAttribute("entradas", entradas);
        model.addAttribute("saidas", saidas);
        model.addAttribute("saldo", saldo);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("novaMovimentacao", new MovimentacaoFinanceira());

        return "financeiro/painel";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute MovimentacaoFinanceira movimentacao,
                         @AuthenticationPrincipal Funcionario usuarioLogado) {
        financeiroService.salvarLancamentoManual(movimentacao, usuarioLogado);
        return "redirect:/financeiro";
    }
}