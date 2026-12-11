package com.example.lumen.repository;

import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.modelo.Sesion;

import java.util.List;

public class SesionRepository {

    private final InterfaceDao dao;

    public SesionRepository(InterfaceDao dao) {
        this.dao = dao;
    }

    public List<Sesion> mostrarTodo() {
        return dao.mostrarTodo();
    }

    public void agregar(Sesion sesion) {
        dao.agregar(sesion);
    }

    public void actualizar(Sesion sesion) {
        dao.actualizar(sesion);
    }

    public void eliminar(int id) {
        dao.eliminar(id);
    }

    public int siguienteNumero(String prefijo) {
        return dao.siguienteNumero(prefijo);
    }

    public long contarPorCliente(int idCliente, int excluirId) {
        return dao.contarPorCliente(idCliente, excluirId);
    }

    public long contarNoEntregados(int idTipo, int excluirId) {
        return dao.contarNoEntregados(idTipo, excluirId);
    }
}
