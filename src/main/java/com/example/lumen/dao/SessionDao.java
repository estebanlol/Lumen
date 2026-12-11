package com.example.lumen.dao;

import com.example.lumen.conexion.ConexionDB;
import com.example.lumen.enums.EstadoSesion;
import com.example.lumen.enums.TipoCobertura;
import com.example.lumen.enums.TipoFondo;
import com.example.lumen.interfaces.InterfaceDao;
import com.example.lumen.modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SessionDao implements InterfaceDao {

    @Override
    public List<Sesion> mostrarTodo() {
        List<Sesion> sesiones = new ArrayList<>();

        var sql = "SELECT sesion.id, codigo, id_tipo, descripcion, lugar, fecha, duracion_horas, estado, " +
                "cantidad_personas, tipo_fondo, " +
                "cantidad_invitados, cantidad_fotografos, " +
                "cantidad_asistentes, tipo_cobertura, " +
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
                EstadoSesion estado = EstadoSesion.desdeTexto(rs.getString("estado"));

                Cliente cliente = new Cliente(rs.getInt("cli_id"), rs.getString("rut"), rs.getString("nombre_completo"),
                                              rs.getString("correo"), rs.getString("telefono"));

                switch (rs.getInt("id_tipo")) {
                    case 1 -> sesiones.add(new Retrato(id, codigo, descripcion, lugar, fecha, duracionHoras, estado,
                            cliente, rs.getInt("cantidad_personas"),
                            TipoFondo.desdeTexto(rs.getString("tipo_fondo"))));

                    case 2 -> sesiones.add(new Boda(id, codigo, descripcion, lugar, fecha, duracionHoras, estado,
                            cliente, rs.getInt("cantidad_invitados"),
                            rs.getInt("cantidad_fotografos")));

                    case 3 -> sesiones.add(new Corporativo(id, codigo, descripcion, lugar, fecha, duracionHoras, estado,
                            cliente, rs.getInt("cantidad_asistentes"),
                            TipoCobertura.desdeTexto(rs.getString("tipo_cobertura"))));

                    default -> throw new IllegalStateException(
                            "Tipo de sesión desconocido en la BD (id_tipo=" + rs.getInt("id_tipo") + ")");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron cargar las sesiones", e);
        }
        return sesiones;
    }

    @Override
    public void agregar(Sesion sesion) {

        var sql = "INSERT INTO sesion (codigo, id_tipo, descripcion, lugar, fecha, duracion_horas, estado, " +
                "cantidad_personas, tipo_fondo, " +
                "cantidad_invitados, cantidad_fotografos, " +
                "cantidad_asistentes, tipo_cobertura, id_cliente) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try( Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, sesion.getCodigo());
            ps.setInt(2, sesion.getIdTipo());
            ps.setString(3, sesion.getDescripcion());
            ps.setString(4, sesion.getLugar());
            ps.setDate(5, java.sql.Date.valueOf(sesion.getFecha()));
            ps.setInt(6, sesion.getDuracionHoras());
            ps.setString(7, sesion.getEstado().name());

            for (int i = 8; i <= 13; i++) {
                ps.setNull(i, Types.NULL);
            }

            switch (sesion.getIdTipo()) {

                case 1 -> {
                    Retrato r = (Retrato) sesion;
                    ps.setInt(8, r.getCantPersonas());
                    ps.setString(9, r.getTipoFondo().name());
                }

                case 2 -> {
                    Boda b = (Boda) sesion;
                    ps.setInt(10, b.getCantInvitados());
                    ps.setInt(11, b.getCantFotografos());
                }

                case 3 -> {
                    Corporativo c = (Corporativo) sesion;
                    ps.setInt(12, c.getCantAsistentes());
                    ps.setString(13, c.getTipoCobertura().name());
                }

                default -> throw new IllegalStateException("Tipo de sesión desconocido: " + sesion.getIdTipo());
            }

            ps.setInt(14, sesion.getCliente().getId());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se insertó la sesión (0 filas afectadas).");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    sesion.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void actualizar(Sesion sesion) {

        var sql = "UPDATE sesion SET descripcion = ?, lugar = ?, fecha = ?, duracion_horas = ?, estado = ?, " +
                "cantidad_personas = ?, tipo_fondo = ?, " +
                "cantidad_invitados = ?, cantidad_fotografos = ?, " +
                "cantidad_asistentes = ?, tipo_cobertura = ?, id_cliente = ? " +
                "WHERE id = ?";

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, sesion.getDescripcion());
            ps.setString(2, sesion.getLugar());
            ps.setDate(3, java.sql.Date.valueOf(sesion.getFecha()));
            ps.setInt(4, sesion.getDuracionHoras());
            ps.setString(5, sesion.getEstado().name());

            for (int i = 6; i <= 11; i++) {
                ps.setNull(i, Types.NULL);
            }

            switch (sesion.getIdTipo()) {
                case 1 -> {
                    Retrato r = (Retrato) sesion;
                    ps.setInt(6, r.getCantPersonas());
                    ps.setString(7, r.getTipoFondo().name());
                }
                case 2 -> {
                    Boda b = (Boda) sesion;
                    ps.setInt(8, b.getCantInvitados());
                    ps.setInt(9, b.getCantFotografos());
                }
                case 3 -> {
                    Corporativo c = (Corporativo) sesion;
                    ps.setInt(10, c.getCantAsistentes());
                    ps.setString(11, c.getTipoCobertura().name());
                }
                default -> throw new IllegalStateException("Tipo de sesión desconocido: " + sesion.getIdTipo());
            }

            ps.setInt(12, sesion.getCliente().getId());
            ps.setInt(13, sesion.getId());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la sesión a actualizar (0 filas afectadas).");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void eliminar(int id) {

        var sql = "DELETE FROM sesion WHERE id = ?";

        try ( Connection con = ConexionDB.getDataSource().getConnection();
              PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la sesión a eliminar (0 filas afectadas).");
            }

        }catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public int siguienteNumero(String prefijo) {
        var sql = "SELECT MAX(codigo) FROM sesion WHERE codigo LIKE ?";

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, prefijo + "-%");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null) {
                    String ultimo = rs.getString(1);
                    int guion = ultimo.lastIndexOf('-');
                    String sufijo = (guion >= 0 ? ultimo.substring(guion + 1) : ultimo).trim();
                    try {
                        return Integer.parseInt(sufijo) + 1;
                    } catch (NumberFormatException e) {
                        throw new IllegalStateException("Código inválido en la BD: " + ultimo, e);
                    }
                }
            }
            return 1;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public long contarPorCliente(int idCliente, int excluirId) {
        var sql = "SELECT COUNT(*) FROM sesion WHERE id_cliente = ? AND id <> ?";

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            ps.setInt(2, excluirId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public long contarNoEntregados(int idTipo, int excluirId) {
        var sql = "SELECT COUNT(*) FROM sesion WHERE id_tipo = ? AND estado <> ? AND id <> ?";

        try (Connection con = ConexionDB.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTipo);
            ps.setString(2, EstadoSesion.ENTREGADA.name());
            ps.setInt(3, excluirId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
