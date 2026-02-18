package com.demo.challenge.intuit.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Statement;

/**
 * Componente que inicializa los stored procedures de MySQL y H2 después de que
 * el esquema de la base de datos haya sido creado.
 * 
 * Spring Boot SQL scripts no soportan DELIMITER, por lo que creamos
 * el stored procedure programáticamente usando una conexión directa.
 * 
 * Para MySQL: se crea un stored procedure SQL estándar.
 * Para H2: se crea un alias que mapea a un método Java estático.
 */
@Component
@Order(1)
public class DatabaseInitializationConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializationConfig.class);
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private DataSource dataSource;
    
    @PostConstruct
    public void initializeStoredProcedures() {
        try {
            // Detectar el tipo de base de datos
            try (Connection conn = dataSource.getConnection()) {
                DatabaseMetaData metaData = conn.getMetaData();
                String databaseProductName = metaData.getDatabaseProductName();
                
                if (databaseProductName.toUpperCase().contains("H2")) {
                    // Crear stored procedure para H2 usando ALIAS
                    createH2StoredProcedure(conn);
                } else {
                    // Crear stored procedure para MySQL
                    createMySQLStoredProcedure(conn);
                }
            }
        } catch (Exception e) {
            // Si el procedimiento ya existe o hay un error, lo registramos pero no fallamos
            // Esto permite que la aplicación inicie incluso si el procedimiento ya existe
            logger.warn("Nota: Stored procedure puede que ya exista o hubo un error menor: {}", e.getMessage());
        }
    }
    
    /**
     * Crea el stored procedure para H2 usando CREATE ALIAS
     */
    private void createH2StoredProcedure(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Eliminar el alias si ya existe
            try {
                stmt.execute("DROP ALIAS IF EXISTS SP_SEARCH_CLIENTES_BY_NAME");
            } catch (Exception e) {
                // Ignorar si no existe
            }
            
            // Crear el alias que mapea a la función Java
            // H2 requiere el nombre completo de la clase con el método
            // La sintaxis correcta es: CREATE ALIAS alias_name FOR "package.ClassName.methodName"
            String createAlias = 
                "CREATE ALIAS SP_SEARCH_CLIENTES_BY_NAME FOR " +
                "'com.demo.challenge.intuit.config.H2StoredProcedureHelper.searchClientesByName'";
            
            stmt.execute(createAlias);
            
            logger.info("Stored procedure SP_SEARCH_CLIENTES_BY_NAME creado exitosamente para H2");
        } catch (Exception e) {
            logger.error("Error al crear stored procedure para H2: {}", e.getMessage(), e);
            // No lanzar excepción, permitir que continúe con el fallback
            logger.warn("El stored procedure para H2 no se pudo crear, se usará el método de fallback");
        }
    }
    
    /**
     * Crea el stored procedure para MySQL
     */
    private void createMySQLStoredProcedure(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Eliminar el stored procedure si ya existe
            stmt.execute("DROP PROCEDURE IF EXISTS SP_SEARCH_CLIENTES_BY_NAME");
            
            // Crear el procedimiento como una sola sentencia
            // MySQL JDBC permite crear procedimientos sin DELIMITER si usamos
            // una conexión con allowMultiQueries=true (ya configurado en la URL)
            String createProcedure = 
                "CREATE PROCEDURE SP_SEARCH_CLIENTES_BY_NAME(IN p_nombre VARCHAR(100)) " +
                "BEGIN " +
                "SELECT * FROM clientes " +
                "WHERE UPPER(nombre) LIKE UPPER(CONCAT('%', p_nombre, '%')) " +
                "   OR UPPER(apellido) LIKE UPPER(CONCAT('%', p_nombre, '%')); " +
                "END";
            
            stmt.execute(createProcedure);
            
            logger.info("Stored procedure SP_SEARCH_CLIENTES_BY_NAME creado exitosamente para MySQL");
        } catch (Exception e) {
            logger.error("Error al crear stored procedure para MySQL: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear stored procedure para MySQL", e);
        }
    }
}

