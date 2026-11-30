package com.tratohecho.cotizaciones.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cotizaciones")
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String clienteRut;

    private String fecha;
    private String moneda;
    private Double subtotal;
    private Double impuesto;
    private Double total;
    private String estado;

    public Cotizacion() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getClienteRut() { return clienteRut; }
    public void setClienteRut(String clienteRut) { this.clienteRut = clienteRut; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getMoneda() { return moneda; }
    public void setMoneda(String moneda) { this.moneda = moneda; }

    public Double getSubtotal() { return subtotal; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }

    public Double getImpuesto() { return impuesto; }
    public void setImpuesto(Double impuesto) { this.impuesto = impuesto; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}