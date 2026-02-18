package com.demo.challenge.intuit.controller;

import com.demo.challenge.intuit.dto.ClienteDTO;
import com.demo.challenge.intuit.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
@Tag(name = "Clientes", description = "API para la gestión de clientes (ABM)")
@RequiredArgsConstructor
public class ClienteController {
    
    private final ClienteService clienteService;
    
    /**
     * GET /api/clientes
     * Obtiene todos los clientes
     */
    @Operation(
            summary = "Obtener todos los clientes",
            description = "Retorna una lista con todos los clientes registrados en el sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de clientes obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class)))
    })
    @GetMapping
    public ResponseEntity<List<ClienteDTO>> getAll() {
        List<ClienteDTO> clientes = clienteService.getAll();
        return ResponseEntity.ok(clientes);
    }
    
    /**
     * GET /api/clientes/{id}
     * Obtiene un cliente por su ID
     */
    @Operation(
            summary = "Obtener cliente por ID",
            description = "Retorna un cliente específico basado en su identificador único"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> getById(
            @Parameter(description = "ID del cliente a buscar", required = true)
            @PathVariable Long id) {
        Optional<ClienteDTO> cliente = clienteService.getById(id);
        return cliente.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * GET /api/clientes/search?q={nombre}
     * Busca clientes por nombre usando el stored procedure
     */
    @Operation(
            summary = "Buscar clientes por nombre",
            description = "Busca clientes por nombre o apellido utilizando un stored procedure. " +
                         "La búsqueda es case-insensitive y busca coincidencias parciales."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<List<ClienteDTO>> search(
            @Parameter(description = "Nombre o apellido a buscar", required = true, example = "Juan")
            @RequestParam String q) {
        List<ClienteDTO> clientes = clienteService.search(q);
        return ResponseEntity.ok(clientes);
    }
    
    /**
     * POST /api/clientes
     * Inserta un nuevo cliente
     */
    @Operation(
            summary = "Crear un nuevo cliente",
            description = "Crea un nuevo cliente en el sistema. El CUIT y email deben ser únicos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o cliente ya existe")
    })
    @PostMapping
    public ResponseEntity<?> insert(
            @Parameter(description = "Datos del cliente a crear", required = true)
            @Valid @RequestBody ClienteDTO clienteDTO) {
        try {
            ClienteDTO createdCliente = clienteService.insert(clienteDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCliente);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    /**
     * PUT /api/clientes/{id}
     * Actualiza un cliente existente
     */
    @Operation(
            summary = "Actualizar un cliente existente",
            description = "Actualiza los datos de un cliente existente. El CUIT y email deben ser únicos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID del cliente a actualizar", required = true)
            @PathVariable Long id,
            @Parameter(description = "Datos actualizados del cliente", required = true)
            @Valid @RequestBody ClienteDTO clienteDTO) {
        try {
            Optional<ClienteDTO> updatedCliente = clienteService.update(id, clienteDTO);
            return updatedCliente.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }
    
    /**
     * DELETE /api/clientes/{id}
     * Elimina un cliente por su ID
     */
    @Operation(
            summary = "Eliminar un cliente",
            description = "Elimina un cliente del sistema basado en su identificador único"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cliente eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID del cliente a eliminar", required = true)
            @PathVariable Long id) {
        boolean deleted = clienteService.delete(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Clase interna para respuestas de error
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorResponse {
        private String message;
    }
}

