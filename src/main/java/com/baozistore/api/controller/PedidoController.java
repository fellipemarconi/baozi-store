package com.baozistore.api.controller;

import com.baozistore.api.model.Cliente;
import com.baozistore.api.model.Pedido;
import com.baozistore.api.model.Produto;
import com.baozistore.api.repository.ClienteRepository;
import com.baozistore.api.repository.PedidoRepository;
import com.baozistore.api.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    // Corpo esperado: { "cliente": { "id": 1 }, "produto": { "id": 1 }, "quantidade": 3 }
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Pedido pedido) {
        if (pedido.getCliente() == null || pedido.getProduto() == null) {
            return ResponseEntity.badRequest().body("Informe cliente.id e produto.id");
        }

        Optional<Cliente> cliente = clienteRepository.findById(pedido.getCliente().getId());
        Optional<Produto> produto = produtoRepository.findById(pedido.getProduto().getId());

        if (cliente.isEmpty()) {
            return ResponseEntity.badRequest().body("Cliente informado nao existe");
        }
        if (produto.isEmpty()) {
            return ResponseEntity.badRequest().body("Produto informado nao existe");
        }

        Pedido novoPedido = new Pedido(cliente.get(), produto.get(), pedido.getQuantidade());
        Pedido salvo = pedidoRepository.save(novoPedido);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        pedidoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
