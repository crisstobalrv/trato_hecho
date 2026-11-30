package com.tratohecho.cotizaciones.controller;

import com.tratohecho.cotizaciones.model.Cotizacion;
import com.tratohecho.cotizaciones.repository.CotizacionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
@CrossOrigin(origins = "*")
public class CotizacionController {

    private final CotizacionRepository repository;

    public CotizacionController(CotizacionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Cotizacion> listarCotizaciones() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cotizacion> obtenerPorId(@PathVariable Integer id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Cotizacion crearCotizacion(@RequestBody Cotizacion cotizacion) {
        return repository.save(cotizacion);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cotizacion> actualizarCotizacion(@PathVariable Integer id, @RequestBody Cotizacion datos) {
        return repository.findById(id)
                .map(existente -> {
                    existente.setClienteRut(datos.getClienteRut());
                    existente.setFecha(datos.getFecha());
                    existente.setMoneda(datos.getMoneda());
                    existente.setSubtotal(datos.getSubtotal());
                    existente.setImpuesto(datos.getImpuesto());
                    existente.setTotal(datos.getTotal());
                    existente.setEstado(datos.getEstado());
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCotizacion(@PathVariable Integer id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}