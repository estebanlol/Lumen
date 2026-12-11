
package com.example.lumen.repository;

import com.example.lumen.interfaces.InterfaceDAOcliente;
import com.example.lumen.modelo.Cliente;
import java.util.List;

public class ClienteRepositoryImpl implements ClienteRepository {

    private final InterfaceDAOcliente clienteDao;

    public ClienteRepositoryImpl(InterfaceDAOcliente clienteDao) {
        this.clienteDao = clienteDao;
    }

    @Override
    public void crearCliente(Cliente cliente) {
        clienteDao.crearCliente(cliente);
    }

    @Override
    public List<Cliente> mostrarTodo() {
        return clienteDao.mostrarTodo();
    }

}

