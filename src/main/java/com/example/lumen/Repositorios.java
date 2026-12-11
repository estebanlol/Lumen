package com.example.lumen;

import com.example.lumen.dao.ClienteDao;
import com.example.lumen.dao.SessionDao;
import com.example.lumen.repository.ClienteRepository;
import com.example.lumen.repository.SesionRepository;

public final class Repositorios {

    private static final SesionRepository SESIONES = new SesionRepository(new SessionDao());
    private static final ClienteRepository CLIENTES = new ClienteRepository(new ClienteDao());

    private Repositorios() {
    }

    public static SesionRepository sesiones() {
        return SESIONES;
    }

    public static ClienteRepository clientes() {
        return CLIENTES;
    }
}
