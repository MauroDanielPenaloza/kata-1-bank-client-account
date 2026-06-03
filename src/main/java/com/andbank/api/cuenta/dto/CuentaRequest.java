package com.andbank.api.cuenta.dto;

import com.andbank.api.cuenta.Moneda;
import com.andbank.api.cuenta.TipoCuenta;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de entrada. CONVENCION DEL PROYECTO: la validacion se declara aca con Bean Validation
 * y mensajes en espanol; el controller solo agrega @Valid.
 */
public class CuentaRequest {

    @NotNull(message = "El tipo de cuenta es obligatorio")
    private TipoCuenta tipo;

    @NotNull(message = "La moneda es obligatoria")
    private Moneda moneda;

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
}
