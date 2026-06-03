package com.andbank.api.cliente;

import com.andbank.api.cliente.dto.ClienteRequest;
import com.andbank.api.cliente.dto.ClienteResponse;
import com.andbank.api.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CONVENCIONES DEL PROYECTO visibles aca:
 *  - Ruta base /api/<recurso>.
 *  - El controller es FINO: solo delega al service y envuelve en ApiResponse.
 *  - Sin try/catch ni 404 a mano: eso lo maneja el GlobalExceptionHandler.
 *  - @Valid en el body para disparar la validacion declarada en el Request DTO.
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public ApiResponse<List<ClienteResponse>> listar() {
        return ApiResponse.ok(clienteService.listar());
    }

    @GetMapping("/{id}")
    public ApiResponse<ClienteResponse> obtener(@PathVariable Long id) {
        return ApiResponse.ok(clienteService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ClienteResponse>> crear(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse creado = clienteService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(creado, "Cliente creado correctamente"));
    }

    @PutMapping("/{id}")
    public ApiResponse<ClienteResponse> actualizar(@PathVariable Long id,
                                                   @Valid @RequestBody ClienteRequest request) {
        return ApiResponse.ok(clienteService.actualizar(id, request), "Cliente actualizado correctamente");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ApiResponse.ok(null, "Cliente eliminado correctamente");
    }
}
