package com.example.lumen.DAO;

import com.example.lumen.conexion.ConexionDB;
import com.example.lumen.interfaces.InterfaceDAOcliente;
import com.example.lumen.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class ClienteDao implements InterfaceDAOcliente {

    @Override
    public void crearCliente(Cliente cliente) {

        var sql = "";

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);) {

            // Usuario creacion

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Cliente> mostrarTodo() {
        return List.of();
    }

    @Override
    public boolean existeCliente(String rut) {
        return false;
    }
}
