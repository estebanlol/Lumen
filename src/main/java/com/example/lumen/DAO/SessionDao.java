package com.example.lumen.DAO;

import com.example.lumen.conexion.ConexionDB;
import com.example.lumen.enums.EstadoSesion;
import com.example.lumen.enums.TipoCobertura;
import com.example.lumen.enums.TipoFondo;
import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.modelo.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SessionDao implements InterfaceDao {

    // Incompleto
    @Override
    public List<Sesion> mostrarTodo() {
        List<Sesion> sesiones = new ArrayList<>();

        var sql = "SELECT sesion.id, codigo, id_tipo, descripcion, lugar, fecha, duracion_horas, estado, " +
                "cantidad_personas, tipo_fondo, " +           // Retrato
                "cantidad_invitados, cantidad_fotografos, " + // Boda
                "cantidad_asistentes, tipo_cobertura, " +     // EventoCorporativo
                "cliente.id AS cli_id, rut, nombre_completo, correo, telefono " +
                "FROM sesion " +
                "JOIN cliente ON sesion.id_cliente = cliente.id";
        try(
                Connection con = ConexionDB.getDataSource().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {

                var id = rs.getInt("id");
                var codigo = rs.getString("codigo");
                var descripcion = rs.getString("descripcion");
                var lugar = rs.getString("lugar");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                var duracionHoras = rs.getInt("duracion_horas");
                EstadoSesion estado = EstadoSesion.valueOf(rs.getString("estado"));

                // Cliente al que pertenece la sesion
                Cliente cliente = new Cliente(rs.getInt("cli_id"), rs.getString("rut"), rs.getString("nombre_completo"),
                                              rs.getString("correo"), rs.getString("telefono"));


                switch (rs.getInt("id_tipo")) {
                    case 1 -> sesiones.add(new Retrato(id, codigo, descripcion, lugar, fecha, duracionHoras, estado,
                            cliente, rs.getInt("cantidad_personas"),
                            TipoFondo.valueOf(rs.getString("tipo_fondo"))));

                    case 2 -> sesiones.add(new Boda(id, codigo, descripcion, lugar, fecha, duracionHoras, estado,
                            cliente, rs.getInt("cantidad_invitados"), rs.getInt("cantidad_fotografos")));

                    case 3 -> sesiones.add(new Corporativo(id, codigo, descripcion, lugar, fecha, duracionHoras, estado,
                            cliente, rs.getInt("cantidad_asistentes"),
                            TipoCobertura.valueOf(rs.getString("tipo_cobertura"))));

                    default -> { }
                }
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return sesiones;
    }

    @Override
    public void agregar(Sesion sesion) {

    }

    @Override
    public void actualizar(Sesion sesion) {

    }

    @Override
    public void eliminar(int id) {

    }
}
