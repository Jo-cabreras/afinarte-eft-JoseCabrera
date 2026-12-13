package cl.duoc.afinarte.dao;

import cl.duoc.afinarte.config.ConexionBD;
import cl.duoc.afinarte.model.Propietario;
import cl.duoc.afinarte.model.ReparacionCuerda;
import cl.duoc.afinarte.model.ReparacionInstrumento;
import cl.duoc.afinarte.model.ReparacionViento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReparacionJdbcDAO implements ReparacionDAO{
    @Override
public void guardar(ReparacionInstrumento reparacion) {
    String sqlBase = """
                INSERT INTO reparacion_instrumento
                (codigo, descripcion, fecha_registro, estado, propietario_id, tipo_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

    try (Connection conn = ConexionBD.obtenerConexion()) {
        conn.setAutoCommit(false);

        try (PreparedStatement psBase = conn.prepareStatement(sqlBase, Statement.RETURN_GENERATED_KEYS)) {
            int tipoId = (reparacion instanceof ReparacionCuerda) ? 1 : 2;

            psBase.setString(1, reparacion.getCodigo());
            psBase.setString(2, reparacion.getDescripcion());
            psBase.setString(3, reparacion.getFechaRegistro());
            psBase.setString(4, reparacion.getEstado());
            psBase.setInt(5, reparacion.getPropietario().getId());
            psBase.setInt(6, tipoId);
            psBase.executeUpdate();

            int idGenerado;
            try (ResultSet rsKeys = psBase.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    idGenerado = rsKeys.getInt(1);
                    reparacion.setId(idGenerado);
                } else {
                    throw new PersistenciaException("No se pudo obtener el ID generado para la reparación.");
                }
            }

            insertarDetalleEspecifico(conn, idGenerado, reparacion);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw new PersistenciaException("Error al guardar la reparación en la base de datos: " + e.getMessage(), e);
        } finally {
            conn.setAutoCommit(true);
        }
    } catch (SQLException e) {
        throw new PersistenciaException("Error de conexión al guardar la reparación.", e);
    }
}

    @Override
    public void actualizar(ReparacionInstrumento reparacion) {
        String sqlUpdateBase = """
                UPDATE reparacion_instrumento
                SET codigo = ?, descripcion = ?, fecha_registro = ?, estado = ?, propietario_id = ?, tipo_id = ?
                WHERE id = ?
                """;
        String sqlDeleteCuerda = "DELETE FROM reparacion_cuerda WHERE reparacion_id = ?";
        String sqlDeleteViento = "DELETE FROM reparacion_viento WHERE reparacion_id = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);

            try {
                int tipoId = (reparacion instanceof ReparacionCuerda) ? 1 : 2;

                try (PreparedStatement psBase = conn.prepareStatement(sqlUpdateBase)) {
                    psBase.setString(1, reparacion.getCodigo());
                    psBase.setString(2, reparacion.getDescripcion());
                    psBase.setString(3, reparacion.getFechaRegistro());
                    psBase.setString(4, reparacion.getEstado());
                    psBase.setInt(5, reparacion.getPropietario().getId());
                    psBase.setInt(6, tipoId);
                    psBase.setInt(7, reparacion.getId());

                    int filas = psBase.executeUpdate();
                    if (filas == 0) {
                        throw new PersistenciaException("No se encontró la reparación con ID " + reparacion.getId());
                    }
                }

                try (PreparedStatement psDelCuerda = conn.prepareStatement(sqlDeleteCuerda);
                     PreparedStatement psDelViento = conn.prepareStatement(sqlDeleteViento)) {
                    psDelCuerda.setInt(1, reparacion.getId());
                    psDelCuerda.executeUpdate();

                    psDelViento.setInt(1, reparacion.getId());
                    psDelViento.executeUpdate();
                }

                insertarDetalleEspecifico(conn, reparacion.getId(), reparacion);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new PersistenciaException("Error al actualizar la reparación: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al actualizar la reparación.", e);
        }
    }

    private void insertarDetalleEspecifico(Connection conn, int reparacionId, ReparacionInstrumento reparacion) throws SQLException {
        if (reparacion instanceof ReparacionCuerda cuerda) {
            String sqlCuerda = "INSERT INTO reparacion_cuerda (reparacion_id, familia, piezas_reemplazadas) VALUES (?, ?, ?)";
            try (PreparedStatement psCuerda = conn.prepareStatement(sqlCuerda)) {
                psCuerda.setInt(1, reparacionId);
                psCuerda.setString(2, cuerda.getFamilia());
                psCuerda.setInt(3, cuerda.getPiezasReemplazadas());
                psCuerda.executeUpdate();
            }
        } else if (reparacion instanceof ReparacionViento viento) {
            String sqlViento = "INSERT INTO reparacion_viento (reparacion_id, material, llaves_revisadas) VALUES (?, ?, ?)";
            try (PreparedStatement psViento = conn.prepareStatement(sqlViento)) {
                psViento.setInt(1, reparacionId);
                psViento.setString(2, viento.getMaterial());
                psViento.setInt(3, viento.getLlavesRevisadas());
                psViento.executeUpdate();
            }
        }
    }

    @Override
    public List<ReparacionInstrumento> listarTodas() {
        List<ReparacionInstrumento> lista = new ArrayList<>();
        String sql = """
                SELECT r.id, r.codigo, r.descripcion, r.fecha_registro, r.estado,
                       p.id AS prop_id, p.codigo AS prop_codigo, p.nombre AS prop_nombre,
                       t.nombre AS tipo_nombre,
                       c.familia, c.piezas_reemplazadas,
                       v.material, v.llaves_revisadas
                FROM reparacion_instrumento r
                INNER JOIN propietario p ON r.propietario_id = p.id
                INNER JOIN tipo_reparacion t ON r.tipo_id = t.id
                LEFT JOIN reparacion_cuerda c ON r.id = c.reparacion_id
                LEFT JOIN reparacion_viento v ON r.id = v.reparacion_id
                ORDER BY r.id DESC
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Propietario prop = new Propietario(
                        rs.getInt("prop_id"),
                        rs.getString("prop_codigo"),
                        rs.getString("prop_nombre")
                );

                String tipo = rs.getString("tipo_nombre");
                ReparacionInstrumento rep;

                if ("Cuerda".equalsIgnoreCase(tipo)) {
                    rep = new ReparacionCuerda(
                            rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getString("fecha_registro"),
                            rs.getString("estado"),
                            prop,
                            rs.getString("familia"),
                            rs.getInt("piezas_reemplazadas")
                    );
                } else {
                    rep = new ReparacionViento(
                            rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getString("fecha_registro"),
                            rs.getString("estado"),
                            prop,
                            rs.getString("material"),
                            rs.getInt("llaves_revisadas")
                    );
                }
                lista.add(rep);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar reparaciones desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public void actualizarEstado(int id, String nuevoEstado) {
        String sql = "UPDATE reparacion_instrumento SET estado = ? WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la reparación con ID " + id + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado de la reparación.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM reparacion_instrumento WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la reparación con ID " + id + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la reparación.", e);
        }
    }

    @Override
    public List<Propietario> listarPropietarios() {
        List<Propietario> propietarios = new ArrayList<>();
        String sql = "SELECT id, codigo, nombre FROM propietario ORDER BY nombre ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                propietarios.add(new Propietario(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("nombre")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar propietarios.", e);
        }
        return propietarios;
    }

    @Override
    public void guardarPropietario(Propietario propietario) {
        String sql = "INSERT INTO propietario (codigo, nombre) VALUES (?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, propietario.getCodigo());
            ps.setString(2, propietario.getNombre());
            ps.executeUpdate();

            try (ResultSet rsKeys = ps.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    propietario.setId(rsKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el propietario en la base de datos: " + e.getMessage(), e);
        }
    }
}
