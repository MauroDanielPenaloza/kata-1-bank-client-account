package com.andbank.api.cliente;

import com.andbank.api.cliente.dto.ClienteRequest;
import com.andbank.api.cliente.dto.ClienteResponse;

import java.util.List;

/**
 * CONVENCION DEL PROYECTO: la logica vive detras de una interfaz de service + su Impl.
 * El controller depende de la interfaz, nunca de la implementacion.
 */
public interface ClienteService {

    List<ClienteResponse> listar();

    ClienteResponse obtenerPorId(Long id);

    ClienteResponse crear(ClienteRequest request);

    ClienteResponse actualizar(Long id, ClienteRequest request);

    void eliminar(Long id);
}
