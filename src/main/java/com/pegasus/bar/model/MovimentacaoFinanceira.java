package com.pegasus.bar.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data 
@Table(name = "movimentacoes_financeiras")
public class MovimentacaoFinanceira {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private String tipo; // "ENTRADA" ou "SAIDA"

    @Column(nullable = false)
    private String formaPagamento; // "DINHEIRO", "PIX", "CREDITO", "DEBITO"

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "funcionario_id")
    private Funcionario responsavel;

    @OneToOne
    @JoinColumn(name = "comanda_id")
    private Comanda comanda; // Preenchido automaticamente quando vem do fechamento de comanda

    // Getters e Setters
}