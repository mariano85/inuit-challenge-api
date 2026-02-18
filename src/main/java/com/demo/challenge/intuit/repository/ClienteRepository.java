package com.demo.challenge.intuit.repository;

import com.demo.challenge.intuit.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    
    Optional<Cliente> findById(Long id);
    
    List<Cliente> findAll();
    
    @Query("SELECT c FROM Cliente c WHERE UPPER(c.nombre) LIKE UPPER(CONCAT('%', :nombre, '%')) OR UPPER(c.apellido) LIKE UPPER(CONCAT('%', :nombre, '%'))")
    List<Cliente> findByNombreContaining(@Param("nombre") String nombre);
    
    boolean existsByCuit(String cuit);
    
    boolean existsByEmail(String email);
    
    Optional<Cliente> findByCuit(String cuit);
    
    Optional<Cliente> findByEmail(String email);
}

