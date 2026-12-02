package com.pegasus.bar.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.pegasus.bar.model.Comanda;
import com.pegasus.bar.model.ItemComanda;
import com.pegasus.bar.model.Produto;
import com.pegasus.bar.model.StatusComanda;
import com.pegasus.bar.repository.ComandaRepository;
import com.pegasus.bar.repository.ProdutoRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComandaService {

    private final ComandaRepository comandaRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional
    public void adicionarItem(Long comandaId, Long produtoId, Integer quantidade) {
        Comanda comanda = comandaRepository.findById(comandaId)
                .orElseThrow(() -> new RuntimeException("Comanda não encontrada"));
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        if (produto.getEstoque() < quantidade) {
            throw new RuntimeException("Estoque insuficiente!");
        }

        // Baixa no estoque
        produto.setEstoque(produto.getEstoque() - quantidade);
        produtoRepository.save(produto);

        // Adiciona item à comanda
        ItemComanda item = new ItemComanda();
        item.setComanda(comanda);
        item.setProduto(produto);
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(produto.getPreco());

        comanda.getItens().add(item);
        comandaRepository.save(comanda);
    }

    @Transactional
    public Comanda fecharComanda(Long comandaId) {
        Comanda comanda = comandaRepository.findById(comandaId).orElseThrow();
        comanda.setStatus(StatusComanda.PAGA);
        comanda.setDataFechamento(LocalDateTime.now());
        return comandaRepository.save(comanda);
    }

    @Transactional
    public void removerItem(Long comandaId, Long itemId) {
        Comanda comanda = comandaRepository.findById(comandaId).orElseThrow();
        ItemComanda item = comanda.getItens().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item não encontrado"));

        // Devolve a quantidade ao estoque do produto
        Produto produto = item.getProduto();
        produto.setEstoque(produto.getEstoque() + item.getQuantidade());
        produtoRepository.save(produto);

        comanda.getItens().remove(item);
        comandaRepository.save(comanda);
    }
    
    public Comanda buscarPorId(Long id) {
        Comanda comanda = comandaRepository.findById(id).orElseThrow();
        return comanda;
    }
}
