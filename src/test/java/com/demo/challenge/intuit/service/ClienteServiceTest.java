package com.demo.challenge.intuit.service;

import com.demo.challenge.intuit.dto.ClienteDTO;
import com.demo.challenge.intuit.entity.Cliente;
import com.demo.challenge.intuit.repository.ClienteRepository;
import com.demo.challenge.intuit.repository.ClienteStoredProcedureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService Tests")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteStoredProcedureRepository storedProcedureRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;
    private ClienteDTO clienteDTO;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Juan");
        cliente.setApellido("Pérez");
        cliente.setRazonSocial("JP Servicios SRL");
        cliente.setCuit("20-12345678-9");
        cliente.setFechaNacimiento(LocalDate.of(1985, 6, 15));
        cliente.setTelefonoCelular("1165874210");
        cliente.setEmail("juan.perez@example.com");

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
    @DisplayName("Should get all clientes")
    void testGetAll() {
        // Given
        Cliente cliente2 = new Cliente();
        cliente2.setId(2L);
        cliente2.setNombre("María");
        cliente2.setApellido("Gómez");
        cliente2.setRazonSocial("MG Soluciones");
        cliente2.setCuit("27-23456789-0");
        cliente2.setFechaNacimiento(LocalDate.of(1990, 9, 21));
        cliente2.setTelefonoCelular("1165874221");
        cliente2.setEmail("maria.gomez@example.com");

        when(clienteRepository.findAll()).thenReturn(Arrays.asList(cliente, cliente2));

        // When
        List<ClienteDTO> result = clienteService.getAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Juan", result.get(0).getNombre());
        assertEquals("María", result.get(1).getNombre());
        verify(clienteRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get cliente by id when exists")
    void testGetById_WhenExists() {
        // Given
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        // When
        Optional<ClienteDTO> result = clienteService.getById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Juan", result.get().getNombre());
        assertEquals("Pérez", result.get().getApellido());
        verify(clienteRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when cliente not found")
    void testGetById_WhenNotExists() {
        // Given
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<ClienteDTO> result = clienteService.getById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(clienteRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should search clientes by name using stored procedure")
    void testSearch_WithName() {
        // Given
        Cliente cliente2 = new Cliente();
        cliente2.setId(2L);
        cliente2.setNombre("Juan Carlos");
        cliente2.setApellido("López");
        cliente2.setRazonSocial("CL Construcciones");
        cliente2.setCuit("23-34567890-1");
        cliente2.setFechaNacimiento(LocalDate.of(1978, 1, 10));
        cliente2.setTelefonoCelular("1165874332");
        cliente2.setEmail("carlos.lopez@example.com");

        when(storedProcedureRepository.searchClientesByNameUsingStoredProcedure("Juan"))
                .thenReturn(Arrays.asList(cliente, cliente2));

        // When
        List<ClienteDTO> result = clienteService.search("Juan");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(storedProcedureRepository, times(1)).searchClientesByNameUsingStoredProcedure("Juan");
    }

    @Test
    @DisplayName("Should return all clientes when search is empty")
    void testSearch_WithEmptyName() {
        // Given
        when(clienteRepository.findAll()).thenReturn(Arrays.asList(cliente));

        // When
        List<ClienteDTO> result = clienteService.search("");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(clienteRepository, times(1)).findAll();
        verify(storedProcedureRepository, never()).searchClientesByNameUsingStoredProcedure(anyString());
    }

    @Test
    @DisplayName("Should return all clientes when search is null")
    void testSearch_WithNullName() {
        // Given
        when(clienteRepository.findAll()).thenReturn(Arrays.asList(cliente));

        // When
        List<ClienteDTO> result = clienteService.search(null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(clienteRepository, times(1)).findAll();
        verify(storedProcedureRepository, never()).searchClientesByNameUsingStoredProcedure(anyString());
    }

    @Test
    @DisplayName("Should insert cliente successfully")
    void testInsert_Success() {
        // Given
        ClienteDTO newClienteDTO = new ClienteDTO();
        newClienteDTO.setNombre("Nuevo");
        newClienteDTO.setApellido("Cliente");
        newClienteDTO.setRazonSocial("NC Empresa");
        newClienteDTO.setCuit("20-99999999-9");
        newClienteDTO.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        newClienteDTO.setTelefonoCelular("1165879999");
        newClienteDTO.setEmail("nuevo@example.com");

        Cliente newCliente = new Cliente();
        newCliente.setId(2L);
        newCliente.setNombre("Nuevo");
        newCliente.setApellido("Cliente");
        newCliente.setRazonSocial("NC Empresa");
        newCliente.setCuit("20-99999999-9");
        newCliente.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        newCliente.setTelefonoCelular("1165879999");
        newCliente.setEmail("nuevo@example.com");

        when(clienteRepository.existsByCuit("20-99999999-9")).thenReturn(false);
        when(clienteRepository.existsByEmail("nuevo@example.com")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(newCliente);

        // When
        ClienteDTO result = clienteService.insert(newClienteDTO);

        // Then
        assertNotNull(result);
        assertEquals("Nuevo", result.getNombre());
        verify(clienteRepository, times(1)).existsByCuit("20-99999999-9");
        verify(clienteRepository, times(1)).existsByEmail("nuevo@example.com");
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Should throw exception when inserting cliente with duplicate CUIT")
    void testInsert_WithDuplicateCuit() {
        // Given
        when(clienteRepository.existsByCuit("20-12345678-9")).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clienteService.insert(clienteDTO);
        });

        assertEquals("Ya existe un cliente con el CUIT: 20-12345678-9", exception.getMessage());
        verify(clienteRepository, times(1)).existsByCuit("20-12345678-9");
        verify(clienteRepository, never()).existsByEmail(anyString());
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Should throw exception when inserting cliente with duplicate email")
    void testInsert_WithDuplicateEmail() {
        // Given
        when(clienteRepository.existsByCuit("20-12345678-9")).thenReturn(false);
        when(clienteRepository.existsByEmail("juan.perez@example.com")).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clienteService.insert(clienteDTO);
        });

        assertEquals("Ya existe un cliente con el email: juan.perez@example.com", exception.getMessage());
        verify(clienteRepository, times(1)).existsByCuit("20-12345678-9");
        verify(clienteRepository, times(1)).existsByEmail("juan.perez@example.com");
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Should update cliente successfully")
    void testUpdate_Success() {
        // Given
        ClienteDTO updatedDTO = new ClienteDTO();
        updatedDTO.setNombre("Juan Updated");
        updatedDTO.setApellido("Pérez");
        updatedDTO.setRazonSocial("JP Servicios SRL Updated");
        updatedDTO.setCuit("20-12345678-9");
        updatedDTO.setFechaNacimiento(LocalDate.of(1985, 6, 15));
        updatedDTO.setTelefonoCelular("1165874210");
        updatedDTO.setEmail("juan.perez@example.com");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        // When
        Optional<ClienteDTO> result = clienteService.update(1L, updatedDTO);

        // Then
        assertTrue(result.isPresent());
        verify(clienteRepository, times(1)).findById(1L);
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Should throw exception when updating with duplicate CUIT")
    void testUpdate_WithDuplicateCuit() {
        // Given
        ClienteDTO updatedDTO = new ClienteDTO();
        updatedDTO.setCuit("20-99999999-9");
        updatedDTO.setEmail("juan.perez@example.com");

        Cliente existingCliente = new Cliente();
        existingCliente.setId(1L);
        existingCliente.setCuit("20-12345678-9");
        existingCliente.setEmail("juan.perez@example.com");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existingCliente));
        when(clienteRepository.existsByCuit("20-99999999-9")).thenReturn(true);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            clienteService.update(1L, updatedDTO);
        });

        verify(clienteRepository, times(1)).findById(1L);
        verify(clienteRepository, times(1)).existsByCuit("20-99999999-9");
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Should return empty when updating non-existent cliente")
    void testUpdate_WhenNotExists() {
        // Given
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<ClienteDTO> result = clienteService.update(999L, clienteDTO);

        // Then
        assertFalse(result.isPresent());
        verify(clienteRepository, times(1)).findById(999L);
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Should delete cliente successfully")
    void testDelete_Success() {
        // Given
        when(clienteRepository.existsById(1L)).thenReturn(true);
        doNothing().when(clienteRepository).deleteById(1L);

        // When
        boolean result = clienteService.delete(1L);

        // Then
        assertTrue(result);
        verify(clienteRepository, times(1)).existsById(1L);
        verify(clienteRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should return false when deleting non-existent cliente")
    void testDelete_WhenNotExists() {
        // Given
        when(clienteRepository.existsById(999L)).thenReturn(false);

        // When
        boolean result = clienteService.delete(999L);

        // Then
        assertFalse(result);
        verify(clienteRepository, times(1)).existsById(999L);
        verify(clienteRepository, never()).deleteById(anyLong());
    }
}

