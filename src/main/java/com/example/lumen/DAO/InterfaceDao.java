package com.example.lumen.DAO;

import com.example.lumen.modelo.Boda;
import com.example.lumen.modelo.Session;

import java.util.List;

public interface InterfaceDao {

 public List<Session> mostrarTodo();

 public void agregar(Session session);

 public void eliminar(Session session);

 public void eliminar(int id);

}
