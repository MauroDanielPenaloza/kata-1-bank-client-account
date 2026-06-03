package com.andbank.api.cliente;

import com.andbank.api.cliente.dto.ClienteRequest;
import com.andbank.api.cliente.dto.ClienteResponse;
import com.andbank.api.common.exception.BusinessException;
import com.andbank.api.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CONVENCION DEL PROYECTO: TODA la logica de negocio y las validaciones de negocio
 * (duplicados, reglas, etc.) viven en el service, NUNCA en el controller.
 */
@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteServiceImpl(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtenerPorId(Long id) {
        Cliente cliente = buscarOFallar(id);
        return clienteMapper.toResponse(cliente);
    }

    @Override
    public ClienteResponse crear(ClienteRequest request) {
        if (clienteRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Ya existe un cliente con el email " + request.getEmail());
        }
        if (clienteRepository.existsByDocumento(request.getDocumento())) {
            throw new BusinessException("Ya existe un cliente con el documento " + request.getDocumento());
        }
        Cliente cliente = clienteMapper.toEntity(request);
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Override
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarOFallar(id);
        clienteMapper.updateEntity(cliente, request);
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Override
    public void eliminar(Long id) {
        Cliente cliente = buscarOFallar(id);
        clienteRepository.delete(cliente);
    }

    private Cliente buscarOFallar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el cliente con id " + id));
    }
}
