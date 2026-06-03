package com.andbank.api.cliente;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * CONVENCION DEL PROYECTO: acceso a datos via Spring Data JPA. Sin SQL a mano en el service.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByEmail(String email);

    boolean existsByDocumento(String documento);

    Optional<Cliente> findByDocumento(String documento);
}
