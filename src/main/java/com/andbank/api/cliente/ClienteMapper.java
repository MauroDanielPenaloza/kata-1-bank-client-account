package com.andbank.api.cliente;

import com.andbank.api.cliente.dto.ClienteRequest;
import com.andbank.api.cliente.dto.ClienteResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Conversion entre entidad y DTOs.
 * CONVENCION DEL PROYECTO: el mapeo vive aca, no disperso en el service ni en el controller.
 */
@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequest request) {
        Cliente cliente = new Cliente();
        cliente.setNombre(request.getNombre());
        cliente.setApellido(request.getApellido());
        cliente.setEmail(request.getEmail());
        cliente.setDocumento(request.getDocumento());
        cliente.setActivo(true);
        cliente.setFechaAlta(LocalDate.now());
        return cliente;
    }

    public void updateEntity(Cliente cliente, ClienteRequest request) {
        cliente.setNombre(request.getNombre());
        cliente.setApellido(request.getApellido());
        cliente.setEmail(request.getEmail());
        cliente.setDocumento(request.getDocumento());
    }

    public ClienteResponse toResponse(Cliente cliente) {
        ClienteResponse response = new ClienteResponse();
        response.setId(cliente.getId());
        response.setNombre(cliente.getNombre());
        response.setApellido(cliente.getApellido());
        response.setEmail(cliente.getEmail());
        response.setDocumento(cliente.getDocumento());
        response.setActivo(cliente.isActivo());
        response.setFechaAlta(cliente.getFechaAlta());
        return response;
    }
}
