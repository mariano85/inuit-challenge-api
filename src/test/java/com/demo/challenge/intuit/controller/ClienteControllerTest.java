package com.demo.challenge.intuit.controller;

import com.demo.challenge.intuit.dto.ClienteDTO;
import com.demo.challenge.intuit.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
@DisplayName("ClienteController Tests")
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClienteService clienteService;

    @Autowired
    private ObjectMapper objectMapper;

    private ClienteDTO clienteDTO;

    @BeforeEach
    void setUp() {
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
    @DisplayName("GET /api/clientes - Should return all clientes")
    void testGetAll() throws Exception {
        // Given
        ClienteDTO cliente2 = new ClienteDTO();
        cliente2.setId(2L);
        cliente2.setNombre("María");
        cliente2.setApellido("Gómez");
        cliente2.setRazonSocial("MG Soluciones");
        cliente2.setCuit("27-23456789-0");
        cliente2.setFechaNacimiento(LocalDate.of(1990, 9, 21));
        cliente2.setTelefonoCelular("1165874221");
        cliente2.setEmail("maria.gomez@example.com");

        List<ClienteDTO> clientes = Arrays.asList(clienteDTO, cliente2);
        when(clienteService.getAll()).thenReturn(clientes);

        // When & Then
        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Juan"))
                .andExpect(jsonPath("$[1].nombre").value("María"));

        verify(clienteService, times(1)).getAll();
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - Should return cliente when exists")
    void testGetById_WhenExists() throws Exception {
        // Given
        when(clienteService.getById(1L)).thenReturn(Optional.of(clienteDTO));

        // When & Then
        mockMvc.perform(get("/api/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellido").value("Pérez"));

        verify(clienteService, times(1)).getById(1L);
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - Should return 404 when not found")
    void testGetById_WhenNotExists() throws Exception {
        // Given
        when(clienteService.getById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/clientes/999"))
                .andExpect(status().isNotFound());

        verify(clienteService, times(1)).getById(999L);
    }

    @Test
    @DisplayName("GET /api/clientes/search?q=Juan - Should return search results")
    void testSearch() throws Exception {
        // Given
        List<ClienteDTO> results = Arrays.asList(clienteDTO);
        when(clienteService.search("Juan")).thenReturn(results);

        // When & Then
        mockMvc.perform(get("/api/clientes/search")
                .param("q", "Juan"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Juan"));

        verify(clienteService, times(1)).search("Juan");
    }

    @Test
    @DisplayName("POST /api/clientes - Should create cliente successfully")
    void testInsert_Success() throws Exception {
        // Given
        ClienteDTO newClienteDTO = new ClienteDTO();
        newClienteDTO.setNombre("Nuevo");
        newClienteDTO.setApellido("Cliente");
        newClienteDTO.setRazonSocial("NC Empresa");
        newClienteDTO.setCuit("20-99999999-9");
        newClienteDTO.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        newClienteDTO.setTelefonoCelular("1165879999");
        newClienteDTO.setEmail("nuevo@example.com");

        ClienteDTO createdCliente = new ClienteDTO();
        createdCliente.setId(2L);
        createdCliente.setNombre("Nuevo");
        createdCliente.setApellido("Cliente");
        createdCliente.setRazonSocial("NC Empresa");
        createdCliente.setCuit("20-99999999-9");
        createdCliente.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        createdCliente.setTelefonoCelular("1165879999");
        createdCliente.setEmail("nuevo@example.com");

        when(clienteService.insert(any(ClienteDTO.class))).thenReturn(createdCliente);

        // When & Then
        mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newClienteDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nombre").value("Nuevo"));

        verify(clienteService, times(1)).insert(any(ClienteDTO.class));
    }

    @Test
    @DisplayName("POST /api/clientes - Should return 400 when validation fails")
    void testInsert_ValidationError() throws Exception {
        // Given
        ClienteDTO invalidCliente = new ClienteDTO();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidCliente)))
                .andExpect(status().isBadRequest());

        verify(clienteService, never()).insert(any(ClienteDTO.class));
    }

    @Test
    @DisplayName("POST /api/clientes - Should return 400 when duplicate CUIT")
    void testInsert_DuplicateCuit() throws Exception {
        // Given
        when(clienteService.insert(any(ClienteDTO.class)))
                .thenThrow(new IllegalArgumentException("Ya existe un cliente con el CUIT: 20-12345678-9"));

        // When & Then
        mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ya existe un cliente con el CUIT: 20-12345678-9"));

        verify(clienteService, times(1)).insert(any(ClienteDTO.class));
    }

    @Test
    @DisplayName("PUT /api/clientes/{id} - Should update cliente successfully")
    void testUpdate_Success() throws Exception {
        // Given
        ClienteDTO updatedDTO = new ClienteDTO();
        updatedDTO.setNombre("Juan Updated");
        updatedDTO.setApellido("Pérez");
        updatedDTO.setRazonSocial("JP Servicios SRL Updated");
        updatedDTO.setCuit("20-12345678-9");
        updatedDTO.setFechaNacimiento(LocalDate.of(1985, 6, 15));
        updatedDTO.setTelefonoCelular("1165874210");
        updatedDTO.setEmail("juan.perez@example.com");

        ClienteDTO updatedCliente = new ClienteDTO();
        updatedCliente.setId(1L);
        updatedCliente.setNombre("Juan Updated");
        updatedCliente.setApellido("Pérez");
        updatedCliente.setRazonSocial("JP Servicios SRL Updated");
        updatedCliente.setCuit("20-12345678-9");
        updatedCliente.setFechaNacimiento(LocalDate.of(1985, 6, 15));
        updatedCliente.setTelefonoCelular("1165874210");
        updatedCliente.setEmail("juan.perez@example.com");

        when(clienteService.update(1L, updatedDTO)).thenReturn(Optional.of(updatedCliente));

        // When & Then
        mockMvc.perform(put("/api/clientes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nombre").value("Juan Updated"));

        verify(clienteService, times(1)).update(1L, updatedDTO);
    }

    @Test
    @DisplayName("PUT /api/clientes/{id} - Should return 404 when cliente not found")
    void testUpdate_WhenNotExists() throws Exception {
        // Given
        when(clienteService.update(eq(999L), any(ClienteDTO.class))).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(put("/api/clientes/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteDTO)))
                .andExpect(status().isNotFound());

        verify(clienteService, times(1)).update(eq(999L), any(ClienteDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/clientes/{id} - Should delete cliente successfully")
    void testDelete_Success() throws Exception {
        // Given
        when(clienteService.delete(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/clientes/1"))
                .andExpect(status().isNoContent());

        verify(clienteService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("DELETE /api/clientes/{id} - Should return 404 when cliente not found")
    void testDelete_WhenNotExists() throws Exception {
        // Given
        when(clienteService.delete(999L)).thenReturn(false);

        // When & Then
        mockMvc.perform(delete("/api/clientes/999"))
                .andExpect(status().isNotFound());

        verify(clienteService, times(1)).delete(999L);
    }
}

