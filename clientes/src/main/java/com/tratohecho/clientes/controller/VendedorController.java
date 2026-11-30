package com.tratohecho.clientes.controller;

import com.tratohecho.clientes.model.Vendedor;
import com.tratohecho.clientes.repository.VendedorRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendedores")
@CrossOrigin(origins = "*")
public class VendedorController {

    private final VendedorRepository repository;

    public VendedorController(VendedorRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Vendedor> listarVendedores() {
        return repository.findAll();
    }

    @PostMapping
    public Vendedor crearVendedor(@RequestBody Vendedor vendedor) {
        return repository.save(vendedor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vendedor> actualizarVendedor(@PathVariable Long id, @RequestBody Vendedor datos) {
        return repository.findById(id)
                .map(existente -> {
                    existente.setNombre(datos.getNombre());
                    existente.setCorreo(datos.getCorreo());
                    existente.setPassword(datos.getPassword());
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVendedor(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}