package com.example.lumen.repository;

import com.example.lumen.modelo.Cliente;
import java.util.List;

public interface ClienteRepository {

    void crearCliente(Cliente cliente);

    List<Cliente> mostrarTodo();

}

