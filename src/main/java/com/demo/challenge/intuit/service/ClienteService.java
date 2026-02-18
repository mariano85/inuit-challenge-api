package com.demo.challenge.intuit.service;

import com.demo.challenge.intuit.dto.ClienteDTO;
import com.demo.challenge.intuit.entity.Cliente;
import com.demo.challenge.intuit.repository.ClienteRepository;
import com.demo.challenge.intuit.repository.ClienteStoredProcedureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClienteService {
    
    private final ClienteRepository clienteRepository;
    private final ClienteStoredProcedureRepository storedProcedureRepository;
    
    @Autowired
    public ClienteService(ClienteRepository clienteRepository, 
                         ClienteStoredProcedureRepository storedProcedureRepository) {
        this.clienteRepository = clienteRepository;
        this.storedProcedureRepository = storedProcedureRepository;
    }
    
    /**
     * Obtiene todos los clientes
     */
    public List<ClienteDTO> getAll() {
        return clienteRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene un cliente por su ID
     */
    public Optional<ClienteDTO> getById(Long id) {
        return clienteRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    /**
     * Busca clientes por nombre usando el stored procedure
     */
    public List<ClienteDTO> search(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return getAll();
        }
        
        // Usa el stored procedure para buscar
        List<Cliente> clientes = storedProcedureRepository.searchClientesByNameUsingStoredProcedure(nombre.trim());
        
        return clientes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Inserta un nuevo cliente
     */
    public ClienteDTO insert(ClienteDTO clienteDTO) {
        // Validar que no exista un cliente con el mismo CUIT o email
        if (clienteRepository.existsByCuit(clienteDTO.getCuit())) {
            throw new IllegalArgumentException("Ya existe un cliente con el CUIT: " + clienteDTO.getCuit());
        }
        
        if (clienteRepository.existsByEmail(clienteDTO.getEmail())) {
            throw new IllegalArgumentException("Ya existe un cliente con el email: " + clienteDTO.getEmail());
        }
        
        Cliente cliente = convertToEntity(clienteDTO);
        Cliente savedCliente = clienteRepository.save(cliente);
        return convertToDTO(savedCliente);
    }
    
    /**
     * Actualiza un cliente existente
     */
    public Optional<ClienteDTO> update(Long id, ClienteDTO clienteDTO) {
        return clienteRepository.findById(id)
                .map(existingCliente -> {
                    // Validar que si se cambia el CUIT o email, no exista otro cliente con esos valores
                    if (!existingCliente.getCuit().equals(clienteDTO.getCuit()) && 
                        clienteRepository.existsByCuit(clienteDTO.getCuit())) {
                        throw new IllegalArgumentException("Ya existe otro cliente con el CUIT: " + clienteDTO.getCuit());
                    }
                    
                    if (!existingCliente.getEmail().equals(clienteDTO.getEmail()) && 
                        clienteRepository.existsByEmail(clienteDTO.getEmail())) {
                        throw new IllegalArgumentException("Ya existe otro cliente con el email: " + clienteDTO.getEmail());
                    }
                    
                    // Actualizar campos
                    existingCliente.setNombre(clienteDTO.getNombre());
                    existingCliente.setApellido(clienteDTO.getApellido());
                    existingCliente.setRazonSocial(clienteDTO.getRazonSocial());
                    existingCliente.setCuit(clienteDTO.getCuit());
                    existingCliente.setFechaNacimiento(clienteDTO.getFechaNacimiento());
                    existingCliente.setTelefonoCelular(clienteDTO.getTelefonoCelular());
                    existingCliente.setEmail(clienteDTO.getEmail());
                    
                    Cliente updatedCliente = clienteRepository.save(existingCliente);
                    return convertToDTO(updatedCliente);
                });
    }
    
    /**
     * Elimina un cliente por su ID
     */
    public boolean delete(Long id) {
        if (clienteRepository.existsById(id)) {
            clienteRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    /**
     * Convierte una entidad Cliente a DTO
     */
    private ClienteDTO convertToDTO(Cliente cliente) {
        return new ClienteDTO(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getRazonSocial(),
                cliente.getCuit(),
                cliente.getFechaNacimiento(),
                cliente.getTelefonoCelular(),
                cliente.getEmail()
        );
    }
    
    /**
     * Convierte un DTO a entidad Cliente
     */
    private Cliente convertToEntity(ClienteDTO clienteDTO) {
        Cliente cliente = new Cliente();
        cliente.setNombre(clienteDTO.getNombre());
        cliente.setApellido(clienteDTO.getApellido());
        cliente.setRazonSocial(clienteDTO.getRazonSocial());
        cliente.setCuit(clienteDTO.getCuit());
        cliente.setFechaNacimiento(clienteDTO.getFechaNacimiento());
        cliente.setTelefonoCelular(clienteDTO.getTelefonoCelular());
        cliente.setEmail(clienteDTO.getEmail());
        return cliente;
    }
}

