package persistencia.servicio;

import persistencia.Conexion;
import persistencia.dao.*;

import java.sql.Connection;
import java.sql.SQLException;

import modelo.*;

public class Transaccion {
    private Conexion conexion;
    private PartidaDao partidaDao;
    private ParticipacionDao participacionDao;
    private InstantaneaDao instantaneaDao;

    public Transaccion(PartidaDao partidaDao, ParticipacionDao participacionDao, InstantaneaDao instantaneaDao) {
        conexion = new Conexion();
        this.partidaDao = partidaDao;
        this.participacionDao = participacionDao;
        this.instantaneaDao = instantaneaDao;
    }

    public boolean registro(Partida partida, Participacion blancas, Participacion negras, Instantanea instantanea) {
        Connection conn = conexion.establecerConexion();
        if (conn == null) {
            return false;
        }

        try (conn) {
            conn.setAutoCommit(false);
            boolean registrado = partidaDao.registrar(conn, partida) && participacionDao.registrar(conn, blancas) && participacionDao.registrar(conn, negras) && instantaneaDao.registrar(conn, instantanea);
            if (registrado) {
                conn.commit();
                return true;
            }

            conn.rollback();
            return false;

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                // No se pudo ejecutar el rollback.
            }
            return false;
        }
    }
}