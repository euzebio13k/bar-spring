package com.pegasus.bar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pegasus.bar.model.Comanda;
import com.pegasus.bar.model.StatusComanda;

public interface  ComandaRepository extends JpaRepository<Comanda, Long>{

    
    List<Comanda> findByStatus(StatusComanda status);
    
}
