package com.example.lumen.DAO;

import com.example.lumen.conexion.ConexionDB;
import com.example.lumen.interfaces.InterfaceDAOcliente;
import com.example.lumen.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao implements InterfaceDAOcliente {

    private static final int ERROR_MYSQL_DUPLICADO = 1062;

    @Override
    public void crearCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Indique el cliente que desea registrar.");
        }

        String rut = cliente.getRut();
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("Ingrese el RUT del cliente.");
        }
        rut = rut.strip();
        if (rut.length() > 12) {
            throw new IllegalArgumentException("El RUT debe tener como máximo 12 caracteres.");
        }

        String telefono = cliente.getNumero();
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }

        try (Connection con = ConexionDB.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            int id;

            try {
                id = insertarCliente(con, cliente, rut, telefono);
                con.commit();
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException falloRollback) {
                    e.addSuppressed(falloRollback);
                }
                throw e;
            }

            cliente.setId(id);
            cliente.setRut(rut);
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_MYSQL_DUPLICADO) {
                throw new IllegalArgumentException("Ya existe un cliente con ese RUT o correo.", e);
            }
            throw new IllegalStateException("No se pudo registrar al cliente.", e);
        }
    }

    @Override
    public List<Cliente> mostrarTodo() {
        String sql = "SELECT id, rut, nombre_completo, correo, telefono FROM cliente ORDER BY id";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement sentencia = con.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                clientes.add(new Cliente(filas.getInt("id"), filas.getString("rut"),
                        filas.getString("nombre_completo"), filas.getString("correo"),
                        filas.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron listar los clientes.", e);
        }
        return clientes;
    }

    @Override
    public boolean existeCliente(String rut) {
        if (rut == null || rut.isBlank()) {
            return false;
        }

        String sql = "SELECT 1 FROM cliente WHERE rut = ?";
        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement sentencia = con.prepareStatement(sql)) {
            sentencia.setString(1, rut.strip());
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el RUT del cliente.", e);
        }
    }

    private int insertarCliente(Connection con, Cliente cliente, String rut, String telefono) throws SQLException {
        String sql = """
                insert into cliente (rut, nombre_completo, correo, telefono)
                values (?, ?, ?, ?)
                """;

        try (PreparedStatement sentencia = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, rut);
            sentencia.setString(2, cliente.getNombreCompleto());
            sentencia.setString(3, cliente.getCorreo());
            sentencia.setString(4, telefono);
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
                throw new SQLException("La base de datos no devolvió el ID del cliente.");
            }
        }
    }
}
