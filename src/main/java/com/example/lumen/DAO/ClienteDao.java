package com.example.lumen.DAO;

import com.example.lumen.conexion.ConexionDB;
import com.example.lumen.interfaces.InterfaceDAOcliente;
import com.example.lumen.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao implements InterfaceDAOcliente {

    @Override
    public void crearCliente(Cliente cliente) {

        var sql = "INSERT INTO cliente(rut, nombre_completo, correo, telefono) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"})) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getNumero());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Cliente> mostrarTodo() {
        List<Cliente> clientes = new ArrayList<>();
        var sql = "SELECT id, rut, nombre_completo, correo, telefono FROM cliente";

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(rs.getInt("id"), rs.getString("rut"),
                        rs.getString("nombre_completo"), rs.getString("correo"),
                        rs.getString("telefono")));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return clientes;
    }
    @Override
    public boolean existeCliente(String rut) {
        return false;
    }
}
