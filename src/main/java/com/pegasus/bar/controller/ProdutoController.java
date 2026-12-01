package com.pegasus.bar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pegasus.bar.model.Produto;
import com.pegasus.bar.repository.ProdutoRepository;

import java.math.BigDecimal;

@Controller
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoRepository produtoRepository;

    @GetMapping
    public String listarProdutos(Model model) {
        model.addAttribute("produtos", produtoRepository.findAll());
        return "produtos/listar"; 
    }

    @PostMapping("/salvar")
    public String salvarProduto(@RequestParam(required = false) Long id,
                                @RequestParam String nome,
                                @RequestParam String categoria,
                                @RequestParam BigDecimal preco,
                                @RequestParam Integer estoque,
                                RedirectAttributes redirectAttributes) {
        Produto produto = (id != null)
                ? produtoRepository.findById(id).orElse(new Produto())
                : new Produto();

        produto.setNome(nome.trim());
        produto.setCategoria(categoria.trim());
        produto.setPreco(preco);
        produto.setEstoque(estoque);

        produtoRepository.save(produto);
        redirectAttributes.addFlashAttribute("sucesso",
                (id != null) ? "Produto atualizado com sucesso!" : "Produto cadastrado com sucesso!");
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/excluir")
    public String excluirProduto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            produtoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("sucesso", "Produto excluído com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro",
                    "Não é possível excluir este produto pois ele já possui lançamentos em comandas.");
        }
        return "redirect:/produtos";
    }
}