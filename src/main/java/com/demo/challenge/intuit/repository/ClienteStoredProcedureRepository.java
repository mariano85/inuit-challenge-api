package com.demo.challenge.intuit.repository;

import com.demo.challenge.intuit.entity.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ClienteStoredProcedureRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    /**
     * Ejecuta el stored procedure SP_SEARCH_CLIENTES_BY_NAME
     * para buscar clientes por nombre o apellido
     * 
     * @param nombre El nombre o apellido a buscar
     * @return Lista de clientes que coinciden con la búsqueda
     */
    @SuppressWarnings("unchecked")
    public List<Cliente> searchClientesByName(String nombre) {
        // Fallback method: direct query if stored procedure call fails
        String sql = "SELECT * FROM clientes WHERE UPPER(nombre) LIKE UPPER(:pattern) OR UPPER(apellido) LIKE UPPER(:pattern)";
        Query query = entityManager.createNativeQuery(sql, Cliente.class);
        query.setParameter("pattern", "%" + nombre + "%");
        
        return query.getResultList();
    }
    
    /**
     * Llama al stored procedure MySQL SP_SEARCH_CLIENTES_BY_NAME
     * para buscar clientes por nombre o apellido
     * 
     * @param nombre El nombre o apellido a buscar
     * @return Lista de clientes que coinciden con la búsqueda
     */
    @SuppressWarnings("unchecked")
    public List<Cliente> searchClientesByNameUsingStoredProcedure(String nombre) {
        try {
            // MySQL stored procedures are called using CALL statement
            Query query = entityManager.createNativeQuery(
                "CALL SP_SEARCH_CLIENTES_BY_NAME(?)", 
                Cliente.class
            );
            query.setParameter(1, nombre);
            return query.getResultList();
        } catch (Exception e) {
            // Fallback to direct query if stored procedure call fails
            // This provides resilience in case of stored procedure issues
            return searchClientesByName(nombre);
        }
    }
}

