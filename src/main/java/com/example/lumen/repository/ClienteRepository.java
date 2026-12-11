package com.example.lumen.repository;

import com.example.lumen.interfaces.InterfaceClienteDao;
import com.example.lumen.modelo.Cliente;

import java.util.List;

public class ClienteRepository {

    private final InterfaceClienteDao dao;

    public ClienteRepository(InterfaceClienteDao dao) {
        this.dao = dao;
    }

    public List<Cliente> mostrarTodo() {
        return dao.mostrarTodo();
    }

    public void crearCliente(Cliente cliente) {
        dao.crearCliente(cliente);
    }

    public boolean existeCliente(String rut) {
        return dao.existeCliente(rut);
    }

    public void actualizarCliente(Cliente cliente) {
        dao.actualizarCliente(cliente);
    }

    public void eliminarCliente(int id) {
        dao.eliminarCliente(id);
    }
}
