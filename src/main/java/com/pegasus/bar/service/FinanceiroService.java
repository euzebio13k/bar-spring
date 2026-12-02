package com.pegasus.bar.service;

import com.pegasus.bar.model.*;
import com.pegasus.bar.repository.MovimentacaoFinanceiraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service
public class FinanceiroService {

    private final MovimentacaoFinanceiraRepository repository;

    public FinanceiroService(MovimentacaoFinanceiraRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void registrarEntradaComanda(Comanda comanda, String formaPagamento, Funcionario responsavel) {
        MovimentacaoFinanceira mov = new MovimentacaoFinanceira();
        mov.setDescricao("Fechamento Comanda #" + comanda.getId());
        mov.setTipo("ENTRADA");
        mov.setFormaPagamento(formaPagamento != null ? formaPagamento : "DINHEIRO");
        mov.setValor(comanda.getValorTotal());
        mov.setComanda(comanda);
        mov.setResponsavel(responsavel);
        mov.setDataHora(LocalDateTime.now());
        repository.save(mov);
    }

    @Transactional
    public void salvarLancamentoManual(MovimentacaoFinanceira mov, Funcionario responsavel) {
        mov.setResponsavel(responsavel);
        if (mov.getDataHora() == null) {
            mov.setDataHora(LocalDateTime.now());
        }
        repository.save(mov);
    }

    public List<MovimentacaoFinanceira> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return repository.findByDataHoraBetweenOrderByDataHoraDesc(
            inicio.atStartOfDay(),
            fim.atTime(LocalTime.MAX)
        );
    }

    public BigDecimal totalEntradas(LocalDate inicio, LocalDate fim) {
        return repository.somarPorTipoEPeriodo("ENTRADA", inicio.atStartOfDay(), fim.atTime(LocalTime.MAX));
    }

    public BigDecimal totalSaidas(LocalDate inicio, LocalDate fim) {
        return repository.somarPorTipoEPeriodo("SAIDA", inicio.atStartOfDay(), fim.atTime(LocalTime.MAX));
    }
}