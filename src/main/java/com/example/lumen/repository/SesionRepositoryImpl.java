
package com.example.lumen.repository;

import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.modelo.Sesion;
import java.util.List;

public class SesionRepositoryImpl implements SesionRepository {

    private final InterfaceDao sessionDao;

    public SesionRepositoryImpl(InterfaceDao sessionDao) {
        this.sessionDao = sessionDao;
    }

    @Override
    public List<Sesion> mostrarTodo() {
        return sessionDao.mostrarTodo();
    }

    @Override
    public void agregar(Sesion sesion) {
        sessionDao.agregar(sesion);
    }

    @Override
    public void actualizar(Sesion sesion) {
        sessionDao.actualizar(sesion);
    }

    @Override
    public void eliminar(int id) {
        sessionDao.eliminar(id);
    }

    @Override
    public int siguienteNumero(String prefijo) {
        return sessionDao.siguienteNumero(prefijo);
    }
}

