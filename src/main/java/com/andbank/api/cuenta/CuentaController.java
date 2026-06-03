package com.andbank.api.cuenta;

import com.andbank.api.common.ApiResponse;
import com.andbank.api.cuenta.dto.CuentaResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CONVENCIONES DEL PROYECTO visibles aca:
 *  - Ruta base /api/accounts.
 *  - El controller es FINO: solo delega al service y envuelve en ApiResponse.
 *  - Sin try/catch ni 404 a mano: eso lo maneja el GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/accounts")
public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping("/{id}")
    public ApiResponse<CuentaResponse> obtener(@PathVariable Long id) {
        return ApiResponse.ok(cuentaService.obtenerPorId(id));
    }
}
