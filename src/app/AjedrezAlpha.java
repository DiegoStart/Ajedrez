package app;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import vista.terminal.Terminal;
import controlador.Controlador;
import core.arbitro.*;
import core.mesa.*;
import modelo.*;
import util.*;

public class AjedrezAlpha {
    public static void main(String[] args) {
        Controlador controlador = new Controlador();
        Terminal terminal = new Terminal();

        while (true) {
            terminal.menuInicio();
            int opcion = Excepciones.leerNumero("Elige una opción", -1, 3);
            switch (opcion) {
                case -1:
                    eliminar(controlador, terminal);
                    break;
                case 0:
                    terminal.menuSalida();
                    return ;
                case 1:
                    registrarUsuario(controlador, terminal);
                    break;
                case 2:
                    menuPrincipal(controlador, terminal);
                    break;
                case 3:
                    menuInvitado(controlador, terminal);
                    break;
            }
        }
    }

    //Cuentas y autentificación
    private static void registrarUsuario(Controlador controlador, Terminal terminal) {
        Usuario usuario = new Usuario();
        terminal.bannerRegistro();

        usuario.setNombreUsuario(Excepciones.leerUsuario(controlador));
        usuario.setCorreo(Excepciones.leerCorreo(controlador));
        String contrasena = Excepciones.leerContrasena();
        usuario.setContrasena(Encriptador.generarHash(contrasena));

        terminal.bannerFechaNacimiento();        
        usuario.setFechaNacimiento(Excepciones.leerFecha());
        terminal.menuGenero();
       
        switch (Excepciones.leerNumero("Selecciona una opción: ", 1, 3)) {
            case 1: 
                usuario.setGenero("HOMBRE");
                break;
            case 2 : 
                usuario.setGenero("MUJER");
                break;
            case 3 :
                usuario.setGenero("NO ESPECIFICADO");
                break;
        }

        if (controlador.registrarUsuario(usuario)) {
            terminal.exitoRegistro(usuario.getNombreUsuario());
        } else {
            terminal.errorCaja("No se pudo crear la cuenta. Nombre o correo en uso.");
        }
    }

    private static void registrarJugador(Controlador controlador, Terminal terminal, Usuario usuario) {
        Jugador jugador = new Jugador();
        terminal.mensaje("Ingresa los datos del usuario");
        jugador.setNombreJugador(Excepciones.leerNombre("Ingresa el nombre:"));
        jugador.setUsuario(usuario);
        jugador.setFechaCreacion(LocalDateTime.now());
        if (!controlador.registrarJugador(jugador)) {
            terminal.errorCaja("No se pudo registrar el perfil del jugador.");
        }
    }

    private static Usuario iniciarSesion(Controlador controlador, Terminal terminal) {
        terminal.bannerIniciarSesion();
        String nombre = Excepciones.leerString(">> Usuario : ").trim();
        String contrasena = Excepciones.leerString(">> Contraseña : ");

        Usuario usuario = controlador.buscarPorNombreUsuarioUsuario(nombre);
        if (usuario == null) {
            terminal.errorCaja("Usuario o contraseña incorrectos.");
            return null;
        }
        if (!Encriptador.verificarContrasena(contrasena, usuario.getContrasena())) {
            terminal.errorCaja("Usuario o contraseña incorrectos.");
            return null;
        }
        if (!controlador.actualizarUltimoAccesoUsuario(usuario.getIdUsuario())) {
            terminal.errorCaja("No se pudo actualizar el último acceso.");
            return null;
        }
        usuario.setUltimoAcceso(java.time.LocalDateTime.now());
        usuario.setEstado("ACTIVO");
        terminal.exitoIniciarSesion(usuario.getNombreUsuario());
        return usuario;
    }

    private static void cerrarSesion(Controlador controlador, Terminal terminal, Usuario usuario) {
        usuario.setEstado("INACTIVO");

        if (controlador.actualizarUsuario(usuario)) {
            terminal.exitoCerrarSesion();
        } else {
            usuario.setEstado("ACTIVO");
            terminal.errorCaja("No se pudo cerrar la sesión en el sistema.");
        }
    }

    //Menus del sistema
    public static void menuPrincipal(Controlador controlador, Terminal terminal) {
        Usuario usuario = iniciarSesion(controlador, terminal);
        if (usuario == null) {
            return;
        }
        Jugador jugador = controlador.buscarPorUsuarioJugador(usuario.getIdUsuario());
        if (jugador == null) {
            registrarJugador(controlador, terminal, usuario);
            jugador = controlador.buscarPorUsuarioJugador(usuario.getIdUsuario());
        }

        while (jugador != null) {
            terminal.menuPrincipal(jugador);
            int opcion = Excepciones.leerNumero("Elige una opción", 0, 7);
            switch (opcion) {
                case 0:
                    cerrarSesion(controlador, terminal, usuario);
                    return;
                case 1:
                    iniciarNuevaPartida(controlador, terminal, usuario);
                    break;
                case 2:
                    cargarPartida(controlador, terminal);
                    break;
                case 3:
                    historialPartida(controlador, terminal);
                    break;
                case 4:
                    recrearPartida(controlador, terminal);
                    break;
                case 5:
                    exportarPartida(controlador, terminal);
                    break;
                case 6:
                    mostrarEstadisticas(controlador, terminal);
                    break;
                case 7:
                    gestionarPerfil(controlador, terminal, jugador);
                    jugador = controlador.buscarPorUsuarioJugador(usuario.getIdUsuario());
                    break;
            }
        }
        if (jugador == null) {
            terminal.errorCaja("No se pudo recuperar el perfil del jugador.");
        }
    }

    public static void gestionarPerfil(Controlador controlador, Terminal terminal, Jugador jugador) {
        while (jugador != null) {
            terminal.menuPerfil();
            int opcion = Excepciones.leerNumero("Elige una opción", 0, 2);

            switch (opcion) {
                case 0:
                    return;
                case 1:
                    terminal.mostrarPerfil(jugador);
                    break;
                case 2:
                    terminal.mensaje("Tu nombre actual es " + jugador.getNombreJugador());
                    String nuevo = Excepciones.leerNombre("¿Cuál es tu nuevo nombre? ");
                    String anterior = jugador.getNombreJugador();
                    jugador.setNombreJugador(nuevo);
                    String contrasena = Excepciones.leerString(">> Contraseña : ");
                    if (!Encriptador.verificarContrasena(contrasena, jugador.getUsuario().getContrasena())) {
                        terminal.errorCaja("Usuario o contraseña incorrectos.");
                        return;
                    }

                    if (controlador.actualizarNombre(jugador)) {
                        terminal.mensaje("Nombre actualizado correctamente.");
                    } else {
                        jugador.setNombreJugador(anterior);
                        terminal.errorCaja("No se pudo actualizar el nombre.");
                    }   
                    break;
            }
        }
    }

    private static void menuInvitado(Controlador controlador, Terminal terminal) {
        while (true) {
            terminal.menuInvitado();
            int opcion = Excepciones.leerNumero("Elige una opción", 0, 1);
            switch (opcion) {
                case 0:
                    terminal.exitoCerrarSesion();
                    return;
                case 1:
                    iniciarNuevaPartida(controlador, terminal, null);
                    break;
            }
        }
    }

    //Gestion del menu Principal
    private static void iniciarNuevaPartida(Controlador controlador, Terminal terminal, Usuario usuario) {
        // 1. Seleccionar modalidad
        Partida partida = new Partida();
        Participacion blancas = new Participacion();
        Participacion negras = new Participacion();
        List<Jugador> temporales = controlador.buscarTodosPorTipoJugador("TEMPORAL");
        boolean listo = false;

        while (!listo) {
            // 2. Identificar al jugador principal
            if (temporales == null || temporales.size() < 2) {
                terminal.errorCaja("No existen suficientes jugadores temporales.");
                return;
            }

            Jugador principal = temporales.get(0);
            if (usuario != null) {
                principal = controlador.buscarPorUsuarioJugador(usuario.getIdUsuario());
            }
            // 3. Identificar al contrincante
            Jugador contrincante = temporales.get(1);
            // 4. Seleccionar color
            blancas.setPartida(partida);
            negras.setPartida(partida);

            int color = Excepciones.leerNumero("Elige tu color: " + terminal.getBlancas() + "[1] Blanco " + terminal.getNegras() + "[2] Negro " + terminal.getAmarillo() + "[3] Aleatorio" + terminal.getReset(), 1, 3);
            boolean eleccion = ThreadLocalRandom.current().nextBoolean();
            switch (color) {
                case 1:
                    eleccion = true;
                    break;
                case 2:
                    eleccion = false;
                    break;
            }

            blancas.setColor(true);
            negras.setColor(false);
            blancas.setJugador(eleccion ? principal : contrincante);
            negras.setJugador(eleccion ? contrincante : principal);
            // 5. Configurar tiempo
            int tiempo = Excepciones.leerNumero(terminal.getAmarillo() + "Selecciona el tiempo [1] INFINITO [2] 3 MIN [3] 5 MIN [4] 10 MIN [5] 15 MIN" + terminal.getReset(), 1, 5);
            int tiempos[] = {86400, 180, 300, 600, 900};
            blancas.setTiempoRestante(tiempos[tiempo - 1]);
            negras.setTiempoRestante(tiempos[tiempo - 1]);
            // 6. Configurar incremento
            if (tiempo != 1) {
                int incremento = Excepciones.leerNumero(terminal.getAmarillo() + "Selecciona el incremento [1] + 0 SEG [2] + 3 SEG [3] + 5 SEG [4] + 10 SEG" + terminal.getReset(), 1, 4);
                int incrementos[] = {0, 3, 5, 10};
                partida.setTiempoControl(tiempos[tiempo - 1] / 60 + "+" + incrementos[incremento - 1]);
            } else {
                partida.setTiempoControl("INFINITO");
            }
            // 7. Mostrar resumen de partida
            terminal.menuContrincantes(blancas.getJugador(), negras.getJugador());
            int confirmacion = Excepciones.leerNumero(" > [1] SÍ  │  [2] NO > ", 1, 2);
            if (confirmacion == 1) {
                listo = true;
            }
        } 
            // 8. Inicializar el tablero
            Tablero tablero = new Tablero();
            tablero.iniciarPartida();
            Generador generador = new Generador();

            Instantanea instantanea = new Instantanea();
            instantanea.setPartida(partida);
            instantanea.setEstadoActual(generador.fen(tablero));
            instantanea.setTurnoActual(tablero.getEsTurnoBlanco());
            instantanea.setUltimoMovimiento(tablero.getUltimoMovimiento());
            instantanea.setContadorMovimientos(tablero.getContadorMovimientos());
            instantanea.setCincuentaMovimientos(tablero.getCincuentaMovimientos());
            instantanea.setTiempoBlancas(blancas.getTiempoRestante());
            instantanea.setTiempoNegras(negras.getTiempoRestante());
            // 9. Registrar la transaccion
            if (!controlador.registroTransaccion(partida, blancas, negras, instantanea)) {
                terminal.errorCaja("Ocurrio un error a registrar la Transaccion");
                return;
            }
            // 10. Iniciar la partida
            jugarPartida(controlador, terminal, tablero, partida, instantanea);
    }

    private static void cargarPartida(Controlador controlador, Terminal terminal) {
        Generador generador = new Generador();
        Partida partida = null;
        int idPartida = 0;
        terminal.partidasPendientes(controlador.buscarPartidasEnPausa());

        if (controlador.buscarPartidasEnPausa().isEmpty()) {
            return;
        } else {
            do {
                idPartida = Excepciones.leerNumero("Elige una partida", 0, controlador.mostrarPartidas().size());
                if (idPartida == 0) {
                    return;
                } else {
                    partida = controlador.buscarPartida(idPartida);
                    if (partida.getEstado().equals("FINALIZADA")) {
                        terminal.mensaje(terminal.getAmarillo() + "── [ PARTIDA FINALIZADA ] ──────────────────────────────────" + terminal.getReset());
                    }   
                }
            } while (partida.getEstado().equals("FINALIZADA"));
        }

        Instantanea instantanea = controlador.buscarPorPartidaInstantanea(idPartida);
        if (instantanea == null) {
            terminal.errorCaja("La partida no tiene una instantánea guardada.");
            return;
        }
        
        Tablero tablero = generador.tablero(instantanea.getEstadoActual());
        if (tablero != null) {
            for (Movimiento movimiento : controlador.buscarPorPartidaMovimiento(idPartida)) {
                tablero.actualizarRegistro(movimiento.getFen());
            }
            jugarPartida(controlador, terminal, tablero, partida, instantanea);
        } else {
            terminal.errorCaja("Error a cargar tablero");
        }
    }

    public static void historialPartida(Controlador controlador, Terminal terminal) {
        int idPartida = 0;
        terminal.partidasFinalizadas(controlador.buscarPartidasFinalizada());

        if (controlador.buscarPartidasFinalizada().isEmpty()) {
            return;
        } else {  
            do {
                idPartida = Excepciones.leerNumero("Elige una partida", 0, controlador.mostrarPartidas().size());
                if (idPartida == 0) {
                    return;
                } else {
                    if (!controlador.buscarPartida(idPartida).getEstado().equals("FINALIZADA")) {
                        terminal.mensaje(terminal.getAmarillo() + "── [ PARTIDA PENDIENTE ] ──────────────────────────────────" + terminal.getReset());
                    }   
                }
            } while (!controlador.buscarPartida(idPartida).getEstado().equals("FINALIZADA"));
        }
        terminal.movimientosRealizados(controlador.buscarPorPartidaMovimiento(idPartida));
    }

    public static void recrearPartida(Controlador controlador, Terminal terminal) {
        Generador generador = new Generador();
        Partida partida = null;
        int idPartida = 0;
        int posicion = 0;
        terminal.partidasFinalizadas(controlador.mostrarPartidas());
        if (controlador.mostrarPartidas().isEmpty()) {
            return;
        } else {   
            idPartida = Excepciones.leerNumero("Elige una partida", 0, controlador.mostrarPartidas().size());
            if (idPartida == 0) {
                return;
            } else {
                partida = controlador.buscarPartida(idPartida);    
            }
        }

        Jugador blanco = controlador.buscarPorPartidaYColorParticipacion(idPartida, true).getJugador();
        Jugador negro = controlador.buscarPorPartidaYColorParticipacion(idPartida, false).getJugador();   
        List<Movimiento> movimientos = controlador.buscarPorPartidaMovimiento(idPartida);
        if (movimientos.isEmpty()) {
            terminal.sinMovimientosGuardados();
            return;
        }

        while (posicion < movimientos.size()) {
            terminal.setTablero(generador.tablero(movimientos.get(posicion).getFen()));
            terminal.tablero(blanco.getNombreJugador(), negro.getNombreJugador(), movimientos.get(posicion).getColor(), partida.getEstado(), 0);
            if (posicion == movimientos.size() - 1 && partida.getEstado().equals("FINALIZADA")) {
                terminal.mostrarFinPartida(partida.getCausaFinalizacion());
            } else if (posicion == movimientos.size() - 1) {
                terminal.mostrarEstadoActualPartida();
            }
            int opcion = Excepciones.leerNumero("[1] Siguiente [2] Anterior [3] Ir al inicio [4] Ir al final [0] Salir", 0, 4);
        
            switch (opcion) {
                case 0:
                    return ;
                case 1:
                    if (posicion < movimientos.size() - 1) {
                        posicion++;
                    }
                    break;
                case 2:
                    if (posicion > 0) {
                        posicion--;
                    }
                    break;
                case 3:
                    posicion = 0;
                    break;
                case 4:
                    posicion = movimientos.size() - 1;
                    break;
            }
        }
    }
    
    public static void exportarPartida(Controlador controlador, Terminal terminal) {
        Generador generador = new Generador();
        Partida partida = null;
        int idPartida = 0;
        terminal.partidasFinalizadas(controlador.mostrarPartidas());

        if (controlador.mostrarPartidas().isEmpty()) {
            return;
        } else {   
            idPartida = Excepciones.leerNumero("Elige una partida", 0, controlador.mostrarPartidas().size());
            if (idPartida == 0) {
                return;
            } else {
                partida = controlador.buscarPartida(idPartida);     
            }
        }

        List<Participacion> participaciones = controlador.buscarPorPartidaParticipacion(idPartida);
        List<Movimiento> movimientos = controlador.buscarPorPartidaMovimiento(idPartida);
        terminal.mensaje(terminal.getAmarillo() + generador.pgn(partida, participaciones, movimientos));
    }

    public static void mostrarEstadisticas(Controlador controlador, Terminal terminal) {
        terminal.mostrarJugadoresUsuario(controlador.mostrarJugadores());
    }

    private static void eliminar(Controlador controlador, Terminal terminal) {
        controlador.eliminarTodo();
        terminal.mensaje("Se elimino toda informacion guardada.");
    }

    //Flujo y jugabilidad
    private static void jugarPartida(Controlador controlador, Terminal terminal, Tablero tablero, Partida partida, Instantanea instantanea) {
        terminal.setTablero(tablero);
        Participacion participacionBlancas = controlador.buscarPorPartidaYColorParticipacion(partida.getIdPartida(), true);
        Participacion participacionNegras = controlador.buscarPorPartidaYColorParticipacion(partida.getIdPartida(), false);
        int incremento = partida.getTiempoControl().equals("INFINITO") ? 0 : Integer.parseInt(partida.getTiempoControl().split("\\+")[1]);
        Temporizador blancas = new Temporizador(instantanea.getTiempoBlancas(), incremento);
        Temporizador negras = new Temporizador(instantanea.getTiempoNegras(), incremento);
        blancas.start();
        negras.start();
        partida.setEstado("EN_CURSO");
        controlador.actualizarEstadoPartida(partida, "EN_CURSO");

        if (tablero.getEsTurnoBlanco()) {
            blancas.reanudar();
            negras.pausar();
        } else {
            negras.reanudar();
            blancas.pausar();
        }
        
        Jugador blanco = participacionBlancas.getJugador();
        Jugador negro = participacionNegras.getJugador();
        while (true) {
            Jugador jugador = tablero.getEsTurnoBlanco() ? participacionBlancas.getJugador() : participacionNegras.getJugador();
            Temporizador tiempo = tablero.getEsTurnoBlanco() ? blancas : negras;
            terminal.tablero(blanco.getNombreJugador(), negro.getNombreJugador(), tablero.getEsTurnoBlanco(), partida.getEstado(), tiempo.getSegundos());

            if (verificarFin(controlador, terminal, tablero, partida, participacionBlancas, participacionNegras,instantanea, blancas, negras)) {
                break;
            }

            if (negras.tiempoAgotado()) {
                int eloGanador = blanco.getElo();
                int eloPerdedor = negro.getElo();
                terminal.fin("TIEMPO_AGOTADO", blanco.getNombreJugador(), negro.getNombreJugador());
                partida.setCausaFinalizacion("TIEMPO_AGOTADO");
                partida.setResultado("1-0");
                blanco.registrarVictoria();
                negro.registrarDerrota();
                blanco.modificarElo(eloPerdedor, 1.0);
                negro.modificarElo(eloGanador, 0.0);
                controlador.actualizarEstadisticas(blanco);
                controlador.actualizarEstadisticas(negro);
                controlador.finalizarPartidaPartida(partida);
                break;
            }

            if (blancas.tiempoAgotado()) {
                int eloGanador = negro.getElo();
                int eloPerdedor = blanco.getElo();
                terminal.fin("TIEMPO_AGOTADO", negro.getNombreJugador(), blanco.getNombreJugador());
                partida.setCausaFinalizacion("TIEMPO_AGOTADO");
                partida.setResultado("0-1");
                partida.setEstado("FINALIZADA");
                blanco.registrarDerrota();
                negro.registrarVictoria();
                blanco.modificarElo(eloPerdedor, 0.0);
                negro.modificarElo(eloGanador, 1.0);
                controlador.actualizarEstadisticas(blanco);
                controlador.actualizarEstadisticas(negro);
                controlador.finalizarPartidaPartida(partida);
                break;
            }

            boolean reclamacion = tablero.tablasTripleRepeticion(instantanea.getEstadoActual()) || tablero.tablasCincuentaMovimientos();
            String[] partes = Excepciones.leerMovimiento((tablero.getEsTurnoBlanco() ? terminal.getBlancas() : terminal.getNegras()) + String.format("[%s] %s > ", jugador.getNombreJugador(), reclamacion ? "¡Puedes RECLAMAR tablas! (o E2 E4 | MENU)" : "Mueve (ej: E2 E4 | TABLAS | RENDIRSE | MENU)"));if (partes[0].equals("MENU")) {
                if (comandosDelMenu(controlador, terminal, jugador, tablero, partida, instantanea, participacionBlancas, participacionNegras, blancas, negras)) {
                    break;
                }
                continue;
            }

            if (partes[0].equals("RENDIRSE") || partes[0].equals("TABLAS") || (partes[0].equals("RECLAMAR") && reclamacion)) {
                if (comandosDelJuego(controlador, terminal, partes, tablero, partida, participacionBlancas, participacionNegras)) {
                    break;
                }
                continue;
            }
            
            if (!mover(controlador, terminal, partes, tablero, partida)) {
                continue;
            }

            if (tablero.getEsTurnoBlanco()) {
                negras.aumentar();
                blancas.reanudar();
                negras.pausar();
            } else {
                blancas.aumentar();
                negras.reanudar();
                blancas.pausar();
            }
            if (!actualizarInstantanea(controlador, tablero, instantanea, blancas, negras)) {
                terminal.errorCaja("Ha ocurrido un error al actualizar la partida");
                return;
            }
        }
        blancas.detener();
        negras.detener();
    }

    private static boolean verificarFin(Controlador controlador, Terminal terminal, Tablero tablero, Partida partida, Participacion participacionBlanca, Participacion participacionNegra, Instantanea instantanea, Temporizador blancas, Temporizador negras) {
        Jugador blanco = controlador.buscarJugador(participacionBlanca.getJugador().getIdJugador());
        Jugador negro = controlador.buscarJugador(participacionNegra.getJugador().getIdJugador());
        int eloBlanco = blanco.getElo();
        int eloNegro = negro.getElo();
        if (tablero.estaEnJaque(tablero.getEsTurnoBlanco())) {
            Jugador jugador = tablero.getEsTurnoBlanco() ? blanco : negro;
            terminal.alertaJaque(jugador.getNombreJugador(), tablero.EscapeDelRey(tablero.getEsTurnoBlanco()));
            if (tablero.estaJaqueMate(tablero.getEsTurnoBlanco())) {
                Jugador ganador = tablero.getEsTurnoBlanco() ? negro : blanco;
                String resultado = tablero.getEsTurnoBlanco() ? "0-1" : "1-0";
                int eloGanador = ganador.getElo();
                int eloPerdedor = jugador.getElo();
                terminal.fin("JAQUE_MATE", ganador.getNombreJugador(), jugador.getNombreJugador());
                partida.setCausaFinalizacion("JAQUE_MATE");
                partida.setResultado(resultado);
                ganador.registrarVictoria();
                jugador.registrarDerrota();
                ganador.modificarElo(eloPerdedor, 1.0);
                jugador.modificarElo(eloGanador, 0.0);

                if (!actualizarInstantanea(controlador, tablero, instantanea, blancas, negras)) {
                    terminal.errorCaja("Ha ocurrido un error al actualizar la partida");
                    return false;
                }
                controlador.actualizarPartida(partida);
                controlador.actualizarEstadisticas(ganador);
                controlador.actualizarEstadisticas(jugador);
                controlador.finalizarPartidaPartida(partida);
                return true;
            }
        }
        
        if (tablero.tablasAhogado(tablero.getEsTurnoBlanco())) {
            terminal.fin("AHOGADO", blanco.getNombreJugador(), negro.getNombreJugador());
            partida.setCausaFinalizacion("AHOGADO");
            partida.setResultado("1/2-1/2");
            blanco.registrarTablas();
            negro.registrarTablas();
            blanco.modificarElo(eloNegro, 0.5);
            negro.modificarElo(eloBlanco, 0.5);
            if (!actualizarInstantanea(controlador, tablero, instantanea, blancas, negras)) {
                terminal.errorCaja("Ha ocurrido un error al actualizar la partida");
                return false;
            }
            controlador.actualizarPartida(partida);
            controlador.actualizarEstadisticas(blanco);
            controlador.actualizarEstadisticas(negro);
            controlador.finalizarPartidaPartida(partida);
            return true;
        }

        if (tablero.tablasMaterialInsuficiente(instantanea.getEstadoActual())) {
            terminal.fin("MATERIAL_INSUFICIENTE", blanco.getNombreJugador(), negro.getNombreJugador());
            partida.setCausaFinalizacion("MATERIAL_INSUFICIENTE");
            partida.setResultado("1/2-1/2");
            blanco.registrarTablas();
            negro.registrarTablas();
            blanco.modificarElo(eloNegro, 0.5);
            negro.modificarElo(eloBlanco, 0.5);
            if (!actualizarInstantanea(controlador, tablero, instantanea, blancas, negras)) {
                terminal.errorCaja("Ha ocurrido un error al actualizar la partida");
                return false;
            }
            controlador.actualizarPartida(partida);
            controlador.actualizarEstadisticas(blanco);
            controlador.actualizarEstadisticas(negro);
            controlador.finalizarPartidaPartida(partida);
            return true;
        }

        if (tablero.tablasSetentaYCincoMovimientos()) {
            terminal.fin("75_MOVIMIENTOS", blanco.getNombreJugador(), negro.getNombreJugador());
            partida.setCausaFinalizacion("75_MOVIMIENTOS");
            partida.setResultado("1/2-1/2");
            blanco.registrarTablas();
            negro.registrarTablas();
            blanco.modificarElo(eloNegro, 0.5);
            negro.modificarElo(eloBlanco, 0.5);
            if (!actualizarInstantanea(controlador, tablero, instantanea, blancas, negras)) {
                terminal.errorCaja("Ha ocurrido un error al actualizar la partida");
                return false;
            }
            controlador.actualizarPartida(partida);
            controlador.actualizarEstadisticas(blanco);
            controlador.actualizarEstadisticas(negro);
            controlador.finalizarPartidaPartida(partida);
            return true;
        }
        
        if (tablero.tablasQuintaRepeticion(instantanea.getEstadoActual())) {
            terminal.fin("QUINTA_REPETICION", blanco.getNombreJugador(), negro.getNombreJugador());
            partida.setCausaFinalizacion("QUINTA_REPETICION");
            partida.setResultado("1/2-1/2");
            blanco.registrarTablas();
            negro.registrarTablas();
            blanco.modificarElo(eloNegro, 0.5);
            negro.modificarElo(eloBlanco, 0.5);
            if (!actualizarInstantanea(controlador, tablero, instantanea, blancas, negras)) {
                terminal.errorCaja("Ha ocurrido un error al actualizar la partida");
                return false;
            }
            controlador.actualizarPartida(partida);
            controlador.actualizarEstadisticas(blanco);
            controlador.actualizarEstadisticas(negro);
            controlador.finalizarPartidaPartida(partida);
            return true;
        }
        return false;
    }

    private static boolean mover(Controlador controlador, Terminal terminal, String[] partes, Tablero tablero, Partida partida) {
        try {
            int filaOrigen = 8 - Character.getNumericValue(partes[0].charAt(1));
            int colOrigen = partes[0].charAt(0) - 'A';
            int filaDestino = 8 - Character.getNumericValue(partes[1].charAt(1));
            int colDestino = partes[1].charAt(0) - 'A';
            Generador generador = new Generador();
            Movimiento movimiento = tablero.moverPieza(filaOrigen, colOrigen, filaDestino, colDestino);

            if (movimiento == null) {
                terminal.errorCaja("── [ ERROR: MOVIMIENTO INVÁLIDO ] ──────────────────────");
                return false;
            }
            terminal.alertaMovimiento(movimiento);
            if (tablero.getHayPromocion()) {
                terminal.menuPromocion();
                int tipo = Excepciones.leerNumero((tablero.getEsTurnoBlanco() ? terminal.getBlancas() : terminal.getNegras()) + "Elige una pieza:", 1, 4);
                movimiento.setPiezaPromocion(tablero.promocionPeon(tipo).getNombre());
            }
            if (!movimiento.getColor()) {
                tablero.aumentarContadorMovimientos();
            } 

            movimiento.setJaque(tablero.estaEnJaque(!movimiento.getColor()));
            movimiento.setJaqueMate(tablero.estaJaqueMate(!movimiento.getColor()));
            movimiento.setNumeroMovimiento(tablero.getContadorMovimientos());    
            movimiento.setNotacionAlgebraica(generador.notacionAlgebraica(tablero.getCandidatas(), movimiento));
            movimiento.setPartida(partida);
            movimiento.setFen(generador.fen(tablero));
            tablero.actualizarRegistro(generador.fen(tablero));
            controlador.registrarMovimiento(movimiento);  
            controlador.actualizarPartida(partida);
            return true;
        } catch (Exception e) {
            terminal.errorCaja("Error al mover: " + e.getMessage());
            return false;
        }
    }

    //Comandos
    private static boolean comandosDelMenu(Controlador controlador, Terminal terminal, Jugador jugador, Tablero tablero, Partida partida, Instantanea instantanea, Participacion participacionBlancas, Participacion participacionNegras, Temporizador blancas, Temporizador negras) {
        Jugador proponente = tablero.getEsTurnoBlanco() ? participacionBlancas.getJugador() : participacionNegras.getJugador();
        Jugador oponente = tablero.getEsTurnoBlanco() ? participacionNegras.getJugador() : participacionBlancas.getJugador();
        terminal.menuJugador();

        int opcion = Excepciones.leerNumero("Menú de " + jugador.getNombreJugador() + ", elige una opción:", 1, 3);
        switch (opcion) {
            case 1:
                // Continuar la partida.
                return false;
            case 2:
                // Guardar y salir.
                if (!actualizarInstantanea(controlador, tablero, instantanea, blancas, negras)) {
                    terminal.errorCaja("No se pudo guardar la instantánea");
                    return false;
                }
                if (!controlador.actualizarEstadoPartida(partida, "EN_PAUSA")) {
                    terminal.errorCaja("No se pudo actualizar el estado de la partida");
                    return false;
                }

                partida.setEstado("EN_PAUSA");
                blancas.detener();
                negras.detener();
                terminal.guardado(partida.getIdPartida());
                return true;
            case 3:
                // Confirmar rendición.
                terminal.mensaje("¿Estás seguro de que deseas rendirte?");    
                int confirmacion = Excepciones.leerNumero("[1] Sí  [2] No", 1, 2);
                if (confirmacion == 2) {
                    return false;
                }

                String resultado = tablero.getEsTurnoBlanco() ? "0-1" : "1-0";
                terminal.fin("RENDICION", oponente.getNombreJugador(), proponente.getNombreJugador());
                partida.setCausaFinalizacion("RENDICION");
                partida.setResultado(resultado);
                partida.setEstado("FINALIZADA");
                oponente.registrarVictoria();
                proponente.registrarRendicion();

                int eloGanador = oponente.getElo();
                int eloPerdedor = proponente.getElo();
                oponente.modificarElo(eloPerdedor, 1.0);
                proponente.modificarElo(eloGanador, 0.0);
                controlador.actualizarPartida(partida);
                controlador.actualizarEstadisticas(oponente);
                controlador.actualizarEstadisticas(proponente);
                controlador.finalizarPartidaPartida(partida);
                return true;
        }
        return false;
    }

    private static boolean comandosDelJuego(Controlador controlador, Terminal terminal, String[] partes, Tablero tablero, Partida partida, Participacion participacionBlancas, Participacion participacionNegras) {
        Jugador proponente = tablero.getEsTurnoBlanco() ? participacionBlancas.getJugador() : participacionNegras.getJugador();
        Jugador oponente = tablero.getEsTurnoBlanco() ? participacionNegras.getJugador() : participacionBlancas.getJugador();
        
        switch (partes[0]) {
            case "RENDIRSE":
                Jugador perdedor = proponente;
                Jugador ganador = oponente;

                String resultado = tablero.getEsTurnoBlanco() ? "0-1" : "1-0";
                terminal.fin("RENDICION", ganador.getNombreJugador(), perdedor.getNombreJugador());
                partida.setCausaFinalizacion("RENDICION");
                partida.setResultado(resultado);
                partida.setEstado("FINALIZADA");
                ganador.registrarVictoria();
                perdedor.registrarRendicion();
                int eloGanador = ganador.getElo();
                int eloPerdedor = perdedor.getElo();
                ganador.modificarElo(eloPerdedor, 1.0);
                perdedor.modificarElo(eloGanador, 0.0);

                controlador.actualizarPartida(partida);
                controlador.actualizarEstadisticas(ganador);
                controlador.actualizarEstadisticas(perdedor);
                controlador.finalizarPartidaPartida(partida);
                return true;
            case "TABLAS":
                terminal.mensaje(terminal.getAmarillo() + "── [ PROPUESTA DE TABLAS: " + terminal.getBlanco() + "%s" + terminal.getAmarillo() + " ] ──────────────────" + terminal.getReset(), proponente.getNombreJugador());
                String[] respuesta = Excepciones.leerMovimiento(oponente.getNombreJugador() + " ¿Aceptas? (ACEPTO/RECHAZO)");

                if (respuesta[0].equals("ACEPTO")) {
                    terminal.fin("ACUERDO_MUTUO", proponente.getNombreJugador(), oponente.getNombreJugador());
                    proponente.registrarTablas();
                    oponente.registrarTablas();
                    int eloProponente = proponente.getElo();
                    int eloOponente = oponente.getElo();
                    proponente.modificarElo(eloOponente, 0.5);
                    oponente.modificarElo(eloProponente, 0.5);

                    partida.setCausaFinalizacion("ACUERDO_MUTUO");
                    partida.setResultado("1/2-1/2");
                    partida.setEstado("FINALIZADA");

                    controlador.actualizarPartida(partida);
                    controlador.actualizarEstadisticas(proponente);
                    controlador.actualizarEstadisticas(oponente);
                    controlador.finalizarPartidaPartida(partida);
                    return true;
                }
                terminal.mensaje(terminal.getRojo() + "── [ TABLAS RECHAZADAS: " + terminal.getBlanco() + "%s" + terminal.getRojo() + " ] ─────────────────" + terminal.getReset(), oponente.getNombreJugador());
                return false;
            case "RECLAMAR":
                terminal.fin(tablero.tablasCincuentaMovimientos() ? "50_MOVIMIENTOS" : "TRIPLE_REPETICION", proponente.getNombreJugador(), oponente.getNombreJugador());
                partida.setCausaFinalizacion(tablero.tablasCincuentaMovimientos() ? "50_MOVIMIENTOS" : "TRIPLE_REPETICION");
                partida.setResultado("1/2-1/2");
                proponente.registrarTablas();
                oponente.registrarTablas();
                int eloProponente = proponente.getElo();
                int eloOponente = oponente.getElo();
                proponente.modificarElo(eloOponente, 0.5);
                oponente.modificarElo(eloProponente, 0.5);
                
                controlador.actualizarPartida(partida);
                controlador.actualizarEstadisticas(proponente);
                controlador.actualizarEstadisticas(oponente);
                controlador.finalizarPartidaPartida(partida);
                return true;
        }
        return false;
    }   

    //Persistencia
    private static boolean actualizarInstantanea(Controlador controlador, Tablero tablero, Instantanea instantanea, Temporizador blancas, Temporizador negras) {
        Generador generador = new Generador();

        instantanea.setEstadoActual(generador.fen(tablero));
        instantanea.setTurnoActual(tablero.getEsTurnoBlanco());
        instantanea.setUltimoMovimiento(tablero.getUltimoMovimiento());
        instantanea.setContadorMovimientos(tablero.getContadorMovimientos());
        instantanea.setCincuentaMovimientos(tablero.getCincuentaMovimientos());
        instantanea.setTiempoBlancas(blancas.getSegundos());
        instantanea.setTiempoNegras(negras.getSegundos());
        return controlador.actualizarInstantanea(instantanea);
    }
}