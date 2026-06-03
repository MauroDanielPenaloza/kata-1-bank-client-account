package com.andbank.api.cuenta;

import com.andbank.api.cuenta.dto.CuentaRequest;
import com.andbank.api.cuenta.dto.CuentaResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Conversion entre entidad y DTOs.
 * CONVENCION DEL PROYECTO: el mapeo vive aca, no disperso en el service ni en el controller.
 */
@Component
public class CuentaMapper {

    public Cuenta toEntity(Long clienteId, CuentaRequest request) {
        Cuenta cuenta = new Cuenta();
        cuenta.setClienteId(clienteId);
        cuenta.setTipo(request.getTipo());
        cuenta.setMoneda(request.getMoneda());
        cuenta.setSaldo(BigDecimal.ZERO);
        cuenta.setActiva(true);
        cuenta.setFechaApertura(LocalDate.now());
        cuenta.setNumeroCuenta(generarNumeroCuenta(clienteId));
        return cuenta;
    }

    public CuentaResponse toResponse(Cuenta cuenta) {
        CuentaResponse response = new CuentaResponse();
        response.setId(cuenta.getId());
        response.setClienteId(cuenta.getClienteId());
        response.setNumeroCuenta(cuenta.getNumeroCuenta());
        response.setTipo(cuenta.getTipo());
        response.setMoneda(cuenta.getMoneda());
        response.setSaldo(cuenta.getSaldo());
        response.setActiva(cuenta.isActiva());
        response.setFechaApertura(cuenta.getFechaApertura());
        return response;
    }

    private String generarNumeroCuenta(Long clienteId) {
        String numero = "ACC-" + clienteId + "-" + System.currentTimeMillis();
        if (numero.length() > 30) {
            return numero.substring(0, 30);
        }
        return numero;
    }
}
