package com.example.lumen.DAO;

import com.example.lumen.conexion.ConexionDB;
import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.modelo.Sesion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SessionDao implements InterfaceDao {
    @Override
    public List<Sesion> mostrarTodo() {
        List<Sesion> sesiones = new ArrayList<>();

        var sql = "";
        try(
                Connection con = ConexionDB.getDataSource().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                ){


        }catch (SQLException e){
            e.printStackTrace();
        }

        return sesiones;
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
