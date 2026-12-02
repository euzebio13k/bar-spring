package com.pegasus.bar.repository;

import com.pegasus.bar.model.MovimentacaoFinanceira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface MovimentacaoFinanceiraRepository extends JpaRepository<MovimentacaoFinanceira, Long> {

    List<MovimentacaoFinanceira> findByDataHoraBetweenOrderByDataHoraDesc(LocalDateTime inicio, LocalDateTime fim);

    @Query("SELECT COALESCE(SUM(m.valor), 0) FROM MovimentacaoFinanceira m WHERE m.tipo = :tipo AND m.dataHora BETWEEN :inicio AND :fim")
    BigDecimal somarPorTipoEPeriodo(@Param("tipo") String tipo, @Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}