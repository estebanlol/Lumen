package com.example.lumen.interfaces;

import com.example.lumen.modelo.Cliente;

import java.util.List;

public interface InterfaceClienteDao {

    public void crearCliente(Cliente cliente);
    List<Cliente> mostrarTodo();
    boolean existeCliente(String rut);
    void actualizarCliente(Cliente cliente);
    void eliminarCliente(int id);

}
