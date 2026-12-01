package com.pegasus.bar.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pegasus.bar.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long>{
    
}
