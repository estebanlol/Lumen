package com.example.lumen.DAO;

import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.modelo.Sesion;

import java.util.List;

public class SessionDao implements InterfaceDao {
    @Override
    public List<Sesion> mostrarTodo() {
        return List.of();
    }

    @Override
    public void agregar(Sesion sesion) {

    }

    @Override
    public void eliminar(Sesion sesion) {

    }

    @Override
    public void eliminar(int id) {

    }
}
