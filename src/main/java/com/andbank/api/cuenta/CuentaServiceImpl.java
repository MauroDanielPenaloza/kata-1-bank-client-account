package com.andbank.api.cuenta;

import com.andbank.api.cliente.ClienteRepository;
import com.andbank.api.cuenta.dto.CuentaRequest;
import com.andbank.api.cuenta.dto.CuentaResponse;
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
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final CuentaMapper cuentaMapper;
    private final ClienteRepository clienteRepository;

    public CuentaServiceImpl(CuentaRepository cuentaRepository,
                            CuentaMapper cuentaMapper,
                            ClienteRepository clienteRepository) {
        this.cuentaRepository = cuentaRepository;
        this.cuentaMapper = cuentaMapper;
        this.clienteRepository = clienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponse> listarPorCliente(Long clienteId) {
        validarClienteExiste(clienteId);
        return cuentaRepository.findByClienteId(clienteId).stream()
                .map(cuentaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponse obtenerPorId(Long id) {
        Cuenta cuenta = buscarOFallar(id);
        return cuentaMapper.toResponse(cuenta);
    }

    @Override
    public CuentaResponse abrir(Long clienteId, CuentaRequest request) {
        validarClienteExiste(clienteId);
        Cuenta cuenta = cuentaMapper.toEntity(clienteId, request);
        if (cuentaRepository.existsByNumeroCuenta(cuenta.getNumeroCuenta())) {
            throw new BusinessException("Ya existe una cuenta con el numero " + cuenta.getNumeroCuenta());
        }
        return cuentaMapper.toResponse(cuentaRepository.save(cuenta));
    }

    private void validarClienteExiste(Long clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("No se encontro el cliente con id " + clienteId);
        }
    }

    private Cuenta buscarOFallar(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la cuenta con id " + id));
    }
}
