package com.demo.challenge.intuit.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ClienteDTO Validation Tests")
class ClienteDTOTest {

    private Validator validator;
    private ClienteDTO clienteDTO;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
        clienteDTO = new ClienteDTO();
        clienteDTO.setId(1L);
        clienteDTO.setNombre("Juan");
        clienteDTO.setApellido("Pérez");
        clienteDTO.setRazonSocial("JP Servicios SRL");
        clienteDTO.setCuit("20-12345678-9");
        clienteDTO.setFechaNacimiento(LocalDate.of(1985, 6, 15));
        clienteDTO.setTelefonoCelular("1165874210");
        clienteDTO.setEmail("juan.perez@example.com");
    }

    @Test
    @DisplayName("Should validate valid ClienteDTO")
    void testValidClienteDTO() {
        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Should fail validation when nombre is blank")
    void testValidation_BlankNombre() {
        // Given
        clienteDTO.setNombre("");

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("nombre")));
    }

    @Test
    @DisplayName("Should fail validation when nombre is null")
    void testValidation_NullNombre() {
        // Given
        clienteDTO.setNombre(null);

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("nombre")));
    }

    @Test
    @DisplayName("Should fail validation when nombre exceeds max length")
    void testValidation_NombreExceedsMaxLength() {
        // Given
        clienteDTO.setNombre("A".repeat(101));

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("nombre")));
    }

    @Test
    @DisplayName("Should fail validation when apellido is blank")
    void testValidation_BlankApellido() {
        // Given
        clienteDTO.setApellido("");

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("apellido")));
    }

    @Test
    @DisplayName("Should fail validation when email is invalid")
    void testValidation_InvalidEmail() {
        // Given
        clienteDTO.setEmail("invalid-email");

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("Should fail validation when email is blank")
    void testValidation_BlankEmail() {
        // Given
        clienteDTO.setEmail("");

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("Should fail validation when fechaNacimiento is null")
    void testValidation_NullFechaNacimiento() {
        // Given
        clienteDTO.setFechaNacimiento(null);

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("fechaNacimiento")));
    }

    @Test
    @DisplayName("Should fail validation when fechaNacimiento is in the future")
    void testValidation_FutureFechaNacimiento() {
        // Given
        clienteDTO.setFechaNacimiento(LocalDate.now().plusDays(1));

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("fechaNacimiento")));
    }

    @Test
    @DisplayName("Should fail validation when cuit is blank")
    void testValidation_BlankCuit() {
        // Given
        clienteDTO.setCuit("");

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("cuit")));
    }

    @Test
    @DisplayName("Should fail validation when razonSocial is blank")
    void testValidation_BlankRazonSocial() {
        // Given
        clienteDTO.setRazonSocial("");

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("razonSocial")));
    }

    @Test
    @DisplayName("Should fail validation when telefonoCelular is blank")
    void testValidation_BlankTelefonoCelular() {
        // Given
        clienteDTO.setTelefonoCelular("");

        // When
        Set<ConstraintViolation<ClienteDTO>> violations = validator.validate(clienteDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("telefonoCelular")));
    }

    @Test
    @DisplayName("Should test getters and setters")
    void testGettersAndSetters() {
        // Given
        ClienteDTO dto = new ClienteDTO();
        Long id = 1L;
        String nombre = "Test";
        LocalDate fecha = LocalDate.of(1990, 1, 1);

        // When
        dto.setId(id);
        dto.setNombre(nombre);
        dto.setFechaNacimiento(fecha);

        // Then
        assertEquals(id, dto.getId());
        assertEquals(nombre, dto.getNombre());
        assertEquals(fecha, dto.getFechaNacimiento());
    }

    @Test
    @DisplayName("Should test constructor with parameters")
    void testConstructor() {
        // When
        ClienteDTO dto = new ClienteDTO(
                1L, "Juan", "Pérez", "JP SRL",
                "20-12345678-9", LocalDate.of(1985, 6, 15),
                "1165874210", "juan@example.com"
        );

        // Then
        assertEquals(1L, dto.getId());
        assertEquals("Juan", dto.getNombre());
        assertEquals("Pérez", dto.getApellido());
        assertEquals("JP SRL", dto.getRazonSocial());
    }
}

