package com.andbank.api.cuenta;

import com.andbank.api.cuenta.dto.CuentaRequest;
import com.andbank.api.cuenta.dto.CuentaResponse;

import java.util.List;

/**
 * CONVENCION DEL PROYECTO: la logica vive detras de una interfaz de service + su Impl.
 * El controller depende de la interfaz, nunca de la implementacion.
 */
public interface CuentaService {

    List<CuentaResponse> listarPorCliente(Long clienteId);

    CuentaResponse obtenerPorId(Long id);

    CuentaResponse abrir(Long clienteId, CuentaRequest request);
}
