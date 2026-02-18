package com.demo.challenge.intuit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Schema(description = "DTO para la gestión de clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteDTO {
    
    @Schema(description = "ID único del cliente (generado automáticamente)", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    
    @Schema(description = "Nombre del cliente", example = "Juan", required = true)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;
    
    @Schema(description = "Apellido del cliente", example = "Pérez", required = true)
    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
    private String apellido;
    
    @Schema(description = "Razón social de la empresa", example = "JP Servicios SRL", required = true)
    @NotBlank(message = "La razón social es obligatoria")
    @Size(max = 150, message = "La razón social no puede exceder 150 caracteres")
    private String razonSocial;
    
    @Schema(description = "CUIT del cliente (debe ser único)", example = "20-12345678-9", required = true)
    @NotBlank(message = "El CUIT es obligatorio")
    @Size(max = 20, message = "El CUIT no puede exceder 20 caracteres")
    private String cuit;
    
    @Schema(description = "Fecha de nacimiento del cliente", example = "1985-06-15", required = true)
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser en el pasado")
    private LocalDate fechaNacimiento;
    
    @Schema(description = "Teléfono celular del cliente", example = "1165874210", required = true)
    @NotBlank(message = "El teléfono celular es obligatorio")
    @Size(max = 30, message = "El teléfono celular no puede exceder 30 caracteres")
    private String telefonoCelular;
    
    @Schema(description = "Email del cliente (debe ser único)", example = "juan.perez@example.com", required = true)
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    @Size(max = 150, message = "El email no puede exceder 150 caracteres")
    private String email;
}

