package com.andbank.api.cuenta.dto;

import com.andbank.api.cuenta.Moneda;
import com.andbank.api.cuenta.TipoCuenta;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida. CONVENCION DEL PROYECTO: lo que la API expone, no la entidad.
 */
public class CuentaResponse {

    private Long id;
    private Long clienteId;
    private String numeroCuenta;
    private TipoCuenta tipo;
    private Moneda moneda;
    private BigDecimal saldo;
    private boolean activa;
    private LocalDate fechaApertura;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public TipoCuenta getTipo() {
        return tipo;
    }

    public void setTipo(TipoCuenta tipo) {
        this.tipo = tipo;
    }

    public Moneda getMoneda() {
        return moneda;
    }

    public void setMoneda(Moneda moneda) {
        this.moneda = moneda;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDate fechaApertura) {
        this.fechaApertura = fechaApertura;
    }
}
