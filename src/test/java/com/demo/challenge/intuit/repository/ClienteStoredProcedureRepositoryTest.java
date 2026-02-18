package com.demo.challenge.intuit.repository;

import com.demo.challenge.intuit.entity.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteStoredProcedureRepository Tests")
class ClienteStoredProcedureRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private ClienteStoredProcedureRepository repository;

    private Cliente cliente;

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
    }

    @Test
    @DisplayName("Should search clientes by name using direct query")
    void testSearchClientesByName() {
        // Given
        when(entityManager.createNativeQuery(anyString(), eq(Cliente.class))).thenReturn(query);
        when(query.setParameter(anyString(), anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(Arrays.asList(cliente));

        // When
        List<Cliente> result = repository.searchClientesByName("Juan");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Juan", result.get(0).getNombre());
        verify(entityManager, times(1)).createNativeQuery(anyString(), eq(Cliente.class));
        verify(query, times(1)).setParameter(eq("pattern"), eq("%Juan%"));
        verify(query, times(1)).getResultList();
    }

    @Test
    @DisplayName("Should search clientes by name using stored procedure successfully")
    void testSearchClientesByNameUsingStoredProcedure_Success() {
        // Given
        when(entityManager.createNativeQuery(anyString(), eq(Cliente.class))).thenReturn(query);
        when(query.setParameter(anyInt(), anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(Arrays.asList(cliente));

        // When
        List<Cliente> result = repository.searchClientesByNameUsingStoredProcedure("Juan");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Juan", result.get(0).getNombre());
        verify(entityManager, times(1)).createNativeQuery(eq("CALL SP_SEARCH_CLIENTES_BY_NAME(?)"), eq(Cliente.class));
        verify(query, times(1)).setParameter(eq(1), eq("Juan"));
        verify(query, times(1)).getResultList();
    }

    @Test
    @DisplayName("Should fallback to direct query when stored procedure fails")
    void testSearchClientesByNameUsingStoredProcedure_Fallback() {
        // Given
        when(entityManager.createNativeQuery(eq("CALL SP_SEARCH_CLIENTES_BY_NAME(?)"), eq(Cliente.class)))
                .thenThrow(new RuntimeException("Stored procedure not found"));
        
        Query fallbackQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(Cliente.class)))
                .thenReturn(fallbackQuery);
        when(fallbackQuery.setParameter(anyString(), anyString())).thenReturn(fallbackQuery);
        when(fallbackQuery.getResultList()).thenReturn(Arrays.asList(cliente));

        // When
        List<Cliente> result = repository.searchClientesByNameUsingStoredProcedure("Juan");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Juan", result.get(0).getNombre());
        // Verify fallback was called (second call after stored procedure failed)
        verify(entityManager, times(2)).createNativeQuery(anyString(), eq(Cliente.class));
    }

    @Test
    @DisplayName("Should return empty list when no results found")
    void testSearchClientesByName_NoResults() {
        // Given
        when(entityManager.createNativeQuery(anyString(), eq(Cliente.class))).thenReturn(query);
        when(query.setParameter(anyString(), anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());

        // When
        List<Cliente> result = repository.searchClientesByName("NonExistent");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(query, times(1)).getResultList();
    }
}

