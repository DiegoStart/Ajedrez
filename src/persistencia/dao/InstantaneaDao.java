package persistencia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import modelo.Instantanea;
import persistencia.Conexion;

public class InstantaneaDao {
    private Conexion conexion;
    private PartidaDao partidaDao;
    private String sql;

    public InstantaneaDao() {
        conexion = new Conexion();
        partidaDao = new PartidaDao();
    }

    public boolean registrar(Instantanea instantanea) {
        sql = "INSERT INTO ajedrez.instantanea(id_partida, estado_actual, turno_actual, tiempo_blancas, tiempo_negras, ultimo_movimiento, contador_movimientos, cincuenta_movimientos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return false;
        }

        try (conn; PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, instantanea.getPartida().getIdPartida());
            pstmt.setString(2, instantanea.getEstadoActual());
            pstmt.setBoolean(3, instantanea.getTurnoActual());
            pstmt.setInt(4, instantanea.getTiempoBlancas());
            pstmt.setInt(5, instantanea.getTiempoNegras());
            pstmt.setString(6, Arrays.toString(instantanea.getUltimoMovimiento()));
            pstmt.setInt(7, instantanea.getContadorMovimientos());
            pstmt.setInt(8, instantanea.getCincuentaMovimientos());
            if (pstmt.executeUpdate() > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        instantanea.setIdInstantanea(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean registrar(Connection conn, Instantanea instantanea) {
        sql = "INSERT INTO ajedrez.instantanea(id_partida, estado_actual, turno_actual, tiempo_blancas, tiempo_negras, ultimo_movimiento, contador_movimientos, cincuenta_movimientos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        if (conn == null) {
            return false;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, instantanea.getPartida().getIdPartida());
            pstmt.setString(2, instantanea.getEstadoActual());
            pstmt.setBoolean(3, instantanea.getTurnoActual());
            pstmt.setInt(4, instantanea.getTiempoBlancas());
            pstmt.setInt(5, instantanea.getTiempoNegras());
            pstmt.setString(6, Arrays.toString(instantanea.getUltimoMovimiento()));
            pstmt.setInt(7, instantanea.getContadorMovimientos());
            pstmt.setInt(8, instantanea.getCincuentaMovimientos());
            if (pstmt.executeUpdate() > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        instantanea.setIdInstantanea(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminar(int idInstantanea) {
        sql = "DELETE FROM ajedrez.instantanea WHERE id_instantanea = ?";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return false;
        }

        try (conn; PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idInstantanea); 
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Instantanea> mostrar() {
        List<Instantanea> instantaneas = new ArrayList<>();
        sql = "SELECT id_instantanea, id_partida, estado_actual, turno_actual, tiempo_blancas, tiempo_negras, ultimo_movimiento, contador_movimientos, cincuenta_movimientos FROM ajedrez.instantanea ORDER BY id_instantanea";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return instantaneas;
        }

        try (conn; Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Instantanea instantanea = new Instantanea();
                instantanea.setIdInstantanea(rs.getInt("id_instantanea"));
                instantanea.setPartida(partidaDao.buscar(rs.getInt("id_partida")));
                instantanea.setEstadoActual(rs.getString("estado_actual"));
                instantanea.setTurnoActual(rs.getBoolean("turno_actual"));
                instantanea.setTiempoBlancas(rs.getInt("tiempo_blancas"));
                instantanea.setTiempoNegras(rs.getInt("tiempo_negras"));
                instantanea.setUltimoMovimiento(convertirMovimiento(rs.getString("ultimo_movimiento")));
                instantanea.setContadorMovimientos(rs.getInt("contador_movimientos"));
                instantanea.setCincuentaMovimientos(rs.getInt("cincuenta_movimientos"));
                instantaneas.add(instantanea);
            }
        } catch (SQLException e) {
            return instantaneas;
        }
        return instantaneas;
    }

    public boolean actualizar(Instantanea instantanea) {
        sql = "UPDATE ajedrez.instantanea SET estado_actual = ?, turno_actual = ?, tiempo_blancas = ?, tiempo_negras = ?, ultimo_movimiento = ?, contador_movimientos = ?, cincuenta_movimientos = ? WHERE id_instantanea = ?";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return false;
        }

        try (conn; PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, instantanea.getEstadoActual());
            pstmt.setBoolean(2, instantanea.getTurnoActual());
            pstmt.setInt(3, instantanea.getTiempoBlancas());
            pstmt.setInt(4, instantanea.getTiempoNegras());
            pstmt.setString(5, Arrays.toString(instantanea.getUltimoMovimiento()));
            pstmt.setInt(6, instantanea.getContadorMovimientos());
            pstmt.setInt(7, instantanea.getCincuentaMovimientos());
            pstmt.setInt(8, instantanea.getIdInstantanea());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public Instantanea buscar(int idInstantanea) {
        sql = "SELECT id_instantanea, id_partida, estado_actual, turno_actual, tiempo_blancas, tiempo_negras, ultimo_movimiento, contador_movimientos, cincuenta_movimientos FROM ajedrez.instantanea WHERE id_instantanea = ?";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return null;
        }

        try (conn; PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idInstantanea);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Instantanea instantanea = new Instantanea();
                instantanea.setIdInstantanea(rs.getInt("id_instantanea"));
                instantanea.setPartida(partidaDao.buscar(rs.getInt("id_partida")));
                instantanea.setEstadoActual(rs.getString("estado_actual"));
                instantanea.setTurnoActual(rs.getBoolean("turno_actual"));
                instantanea.setTiempoBlancas(rs.getInt("tiempo_blancas"));
                instantanea.setTiempoNegras(rs.getInt("tiempo_negras"));
                instantanea.setUltimoMovimiento(convertirMovimiento(rs.getString("ultimo_movimiento")));
                instantanea.setContadorMovimientos(rs.getInt("contador_movimientos"));
                instantanea.setCincuentaMovimientos(rs.getInt("cincuenta_movimientos")); 
                return instantanea;
            }
        } catch (SQLException e) {
            return null;
        }
        return null;
    }

    public Instantanea buscarPorPartida(int idPartida) {
        sql = "SELECT id_instantanea, id_partida, estado_actual, turno_actual, tiempo_blancas, tiempo_negras, ultimo_movimiento, contador_movimientos, cincuenta_movimientos FROM ajedrez.instantanea WHERE id_partida = ?";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return null;
        }

        try (conn; PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPartida);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Instantanea instantanea = new Instantanea();
                instantanea.setIdInstantanea(rs.getInt("id_instantanea"));
                instantanea.setPartida(partidaDao.buscar(rs.getInt("id_partida")));
                instantanea.setEstadoActual(rs.getString("estado_actual"));
                instantanea.setTurnoActual(rs.getBoolean("turno_actual"));
                instantanea.setTiempoBlancas(rs.getInt("tiempo_blancas"));
                instantanea.setTiempoNegras(rs.getInt("tiempo_negras"));
                instantanea.setUltimoMovimiento(convertirMovimiento(rs.getString("ultimo_movimiento")));
                instantanea.setContadorMovimientos(rs.getInt("contador_movimientos"));
                instantanea.setCincuentaMovimientos(rs.getInt("cincuenta_movimientos")); 
                return instantanea;
            }
        } catch (SQLException e) {
            return null;
        }
        return null;
    }

    public boolean actualizarPorPartida(Instantanea instantanea) {
        sql = "UPDATE ajedrez.instantanea SET estado_actual = ?, turno_actual = ?, tiempo_blancas = ?, tiempo_negras = ?, ultimo_movimiento = ?, contador_movimientos = ?, cincuenta_movimientos = ? WHERE id_partida = ?";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return false;
        }

        try (conn; PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, instantanea.getEstadoActual());
            pstmt.setBoolean(2, instantanea.getTurnoActual());
            pstmt.setInt(3, instantanea.getTiempoBlancas());
            pstmt.setInt(4, instantanea.getTiempoNegras());
            pstmt.setString(6, Arrays.toString(instantanea.getUltimoMovimiento()));
            pstmt.setInt(6, instantanea.getContadorMovimientos());
            pstmt.setInt(7, instantanea.getCincuentaMovimientos());
            pstmt.setInt(8, instantanea.getPartida().getIdPartida());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminarPorPartida(int idPartida) {
        sql = "DELETE FROM ajedrez.instantanea WHERE id_partida = ?";
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return false;
        }

        try (conn; PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPartida); 
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private int[] convertirMovimiento(String movimiento) {
        if (movimiento.isEmpty() || movimiento.equals("null")) {
            return null;
        }

        String[] valores = movimiento.replace("[", "").replace("]", "").split(", ");
        int[] resultado = new int[valores.length];
        for (int x = 0; x < valores.length; x++) {
            resultado[x] = Integer.parseInt(valores[x]);
        }
        return resultado;
    }
}
