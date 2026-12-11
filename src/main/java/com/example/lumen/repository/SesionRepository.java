package com.example.lumen.repository;

import com.example.lumen.modelo.Sesion;
import java.util.List;

public interface SesionRepository {

    List<Sesion> mostrarTodo();

    void agregar(Sesion sesion);

    void actualizar(Sesion sesion);

    void eliminar(int id);

    int siguienteNumero(String prefijo);
}

