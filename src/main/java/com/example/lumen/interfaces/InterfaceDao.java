package com.example.lumen.interfaces;

import com.example.lumen.modelo.Sesion;

import java.util.List;

public interface InterfaceDao {

 public List<Sesion> mostrarTodo();

 public void agregar(Sesion sesion);

 public void actualizar(Sesion sesion);

 public void eliminar(int id);

 int siguienteNumero(String prefijo);

}
