package com.demo.challenge.intuit.config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Helper class for H2 stored procedures.
 * This class provides static methods that can be called from H2 stored procedures.
 * 
 * H2 stored procedures using ALIAS require static methods that accept a Connection
 * as the first parameter and return a ResultSet.
 */
public class H2StoredProcedureHelper {
    
    /**
     * Searches clientes by name - this method is called by the H2 stored procedure
     * 
     * @param conn The database connection (provided by H2)
     * @param nombre The name or last name to search for
     * @return ResultSet containing matching clientes
     */
    public static ResultSet searchClientesByName(Connection conn, String nombre) throws SQLException {
        String sql = "SELECT * FROM clientes " +
                     "WHERE UPPER(nombre) LIKE UPPER(CONCAT('%', ?, '%')) " +
                     "   OR UPPER(apellido) LIKE UPPER(CONCAT('%', ?, '%'))";
        
        java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, nombre);
        stmt.setString(2, nombre);
        
        return stmt.executeQuery();
    }
}

