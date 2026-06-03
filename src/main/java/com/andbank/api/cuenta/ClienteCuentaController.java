package com.andbank.api.cuenta;

import com.andbank.api.common.ApiResponse;
import com.andbank.api.cuenta.dto.CuentaRequest;
import com.andbank.api.cuenta.dto.CuentaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CONVENCIONES DEL PROYECTO visibles aca:
 *  - Ruta base /api/clients/{clientId}/accounts.
 *  - El controller es FINO: solo delega al service y envuelve en ApiResponse.
 *  - Sin try/catch ni 404 a mano: eso lo maneja el GlobalExceptionHandler.
 *  - @Valid en el body para disparar la validacion declarada en el Request DTO.
 */
@RestController
@RequestMapping("/api/clients/{clientId}/accounts")
public class ClienteCuentaController {

    private final CuentaService cuentaService;

    public ClienteCuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping
    public ApiResponse<List<CuentaResponse>> listar(@PathVariable Long clientId) {
        return ApiResponse.ok(cuentaService.listarPorCliente(clientId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CuentaResponse>> abrir(@PathVariable Long clientId,
                                                               @Valid @RequestBody CuentaRequest request) {
        CuentaResponse creada = cuentaService.abrir(clientId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(creada, "Cuenta abierta correctamente"));
    }
}
