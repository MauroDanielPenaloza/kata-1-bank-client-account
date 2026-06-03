package com.andbank.api.cuenta;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * CONVENCION DEL PROYECTO: acceso a datos via Spring Data JPA. Sin SQL a mano en el service.
 */
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    List<Cuenta> findByClienteId(Long clienteId);

    boolean existsByNumeroCuenta(String numeroCuenta);
}
