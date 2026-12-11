package com.secretprotocol.net;

import com.secretprotocol.utilities.ConfiguracionJuego;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class GestorRed {

    public static String SERVIDOR_RELAY_DEFECTO = "136.64.239.192";
    public static final int PUERTO_RELAY_DEFECTO = 7777;
    public static final int MAX_JUGADORES = 4;

    public static class MensajeChat {
        public final int idJugador;
        public final String nickname;
        public final String nave;
        public final String texto;
        public final boolean esPropio;

        public MensajeChat(int idJugador, String nickname, String nave, String texto, boolean esPropio) {
            this.idJugador = idJugador;
            this.nickname = nickname;
            this.nave = nave;
            this.texto = texto;
            this.esPropio = esPropio;
        }
    }

    private static GestorRed instancia;

    private ServerSocket serverSocket;
    private Socket socket;
    private PrintWriter salida;
    private Thread hiloRed;
    private final Object lockEnvio = new Object();

    private volatile boolean esHost = false;
    private volatile boolean conectado = false;
    private volatile boolean enEjecucion = false;
    private volatile boolean modoOnline = false;
    private volatile String codigoSala = "";
    private volatile String estadoConexion = "Desconectado";
    private volatile int miIdJugador = 1;

    private final ConcurrentLinkedQueue<String> colaMensajes = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<MensajeChat> colaChat = new ConcurrentLinkedQueue<>();
    private final ConcurrentHashMap<Integer, EstadoJugadorRemoto> remotos = new ConcurrentHashMap<>();
    private final EstadoJugadorRemoto remotoFallback = new EstadoJugadorRemoto();

    private GestorRed() {}

    public static GestorRed obtener() {
        if (instancia == null) {
            instancia = new GestorRed();
        }
        return instancia;
    }

    // ----------------------------------------------------------------
    // MODO 1: RED LOCAL (LAN / WI-FI)
    // ----------------------------------------------------------------

    public void iniciarHost(int puerto) {
        cerrar();
        esHost = true;
        miIdJugador = 1;
        modoOnline = false;
        codigoSala = "";
        enEjecucion = true;
        estadoConexion = "Esperando jugador en LAN (puerto " + puerto + ")...";

        hiloRed = new Thread(() -> {
            try {
                serverSocket = new ServerSocket();
                serverSocket.setReuseAddress(true);
                serverSocket.bind(new InetSocketAddress(puerto));

                Socket cliente = serverSocket.accept();
                if (!enEjecucion) {
                    cliente.close();
                    return;
                }

                configurarSocket(cliente);
                conectado = true;
                obtenerOCrearRemoto(2).conectado = true;
                estadoConexion = "Conectado en LAN con " + cliente.getInetAddress().getHostAddress();
                bucleLectura(cliente);

            } catch (IOException e) {
                if (enEjecucion) {
                    estadoConexion = "Error de sala LAN: " + e.getMessage();
                }
            } finally {
                conectado = false;
                limpiarRemotos();
            }
        }, "Hilo-Host-LAN");
        hiloRed.setDaemon(true);
        hiloRed.start();
    }

    public void conectarACliente(String ipHost, int puerto) {
        cerrar();
        esHost = false;
        miIdJugador = 2;
        modoOnline = false;
        codigoSala = "";
        enEjecucion = true;
        estadoConexion = "Conectando a " + ipHost + "...";

        hiloRed = new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(ipHost.trim(), puerto), 5000);
                configurarSocket(s);

                conectado = true;
                obtenerOCrearRemoto(1).conectado = true;
                estadoConexion = "Conectado en LAN";
                bucleLectura(s);

            } catch (IOException e) {
                if (enEjecucion) {
                    estadoConexion = "No se pudo conectar: " + e.getMessage();
                }
            } finally {
                conectado = false;
                limpiarRemotos();
            }
        }, "Hilo-Cliente-LAN");
        hiloRed.setDaemon(true);
        hiloRed.start();
    }

    // ----------------------------------------------------------------
    // MODO 2: EN LÍNEA (SERVIDOR RELAY CON CÓDIGO DE SALA - HASTA 4P)
    // ----------------------------------------------------------------

    public void crearSalaOnline(String ipRelay, int puertoRelay) {
        cerrar();
        esHost = true;
        miIdJugador = 1;
        modoOnline = true;
        codigoSala = "";
        enEjecucion = true;
        estadoConexion = "Conectando al servidor en línea...";

        hiloRed = new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(ipRelay.trim(), puertoRelay), 6000);
                configurarSocket(s);

                enviarLineaCruda("RELAY_CREAR");
                bucleLectura(s);

            } catch (IOException e) {
                if (enEjecucion) {
                    estadoConexion = "Servidor en línea no disponible";
                }
            } finally {
                conectado = false;
                limpiarRemotos();
            }
        }, "Hilo-Host-Online");
        hiloRed.setDaemon(true);
        hiloRed.start();
    }

    public void unirseSalaOnline(String ipRelay, int puertoRelay, String codigo) {
        cerrar();
        esHost = false;
        modoOnline = true;
        codigoSala = codigo != null ? codigo.trim().toUpperCase() : "";
        enEjecucion = true;
        estadoConexion = "Buscando sala " + codigoSala + "...";

        hiloRed = new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(ipRelay.trim(), puertoRelay), 6000);
                configurarSocket(s);

                enviarLineaCruda("RELAY_UNIRSE|" + codigoSala);
                bucleLectura(s);

            } catch (IOException e) {
                if (enEjecucion) {
                    estadoConexion = "No se pudo conectar al servidor en línea";
                }
            } finally {
                conectado = false;
                limpiarRemotos();
            }
        }, "Hilo-Cliente-Online");
        hiloRed.setDaemon(true);
        hiloRed.start();
    }

    // ----------------------------------------------------------------
    // LECTURA Y ENVÍO UNIFICADOS
    // ----------------------------------------------------------------

    private EstadoJugadorRemoto obtenerOCrearRemoto(int idJugador) {
        return remotos.computeIfAbsent(idJugador, id -> {
            EstadoJugadorRemoto r = new EstadoJugadorRemoto(id);
            r.conectado = true;
            return r;
        });
    }

    private void configurarSocket(Socket s) throws IOException {
        synchronized (lockEnvio) {
            this.socket = s;
            this.socket.setTcpNoDelay(true);
            this.salida = new PrintWriter(
                new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8),
                true
            );
        }
    }

    private void enviarLineaCruda(String linea) {
        synchronized (lockEnvio) {
            if (salida != null && linea != null) {
                salida.println(linea);
            }
        }
    }

    private void bucleLectura(Socket s) {
        try (BufferedReader entrada = new BufferedReader(
                new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8))) {

            String linea;
            while (enEjecucion && (linea = entrada.readLine()) != null) {
                if (linea.isEmpty()) continue;

                if (linea.startsWith("RELAY_SALA_CREADA|")) {
                    String[] p = linea.split("\\|");
                    codigoSala = p[1].trim();
                    if (p.length > 2) miIdJugador = Integer.parseInt(p[2].trim());
                    estadoConexion = "Sala lista (" + getCantidadJugadores() + "/4). Código: " + codigoSala;
                    continue;
                }
                if (linea.startsWith("RELAY_UNIDO|")) {
                    String[] p = linea.split("\\|");
                    if (p.length > 2) miIdJugador = Integer.parseInt(p[2].trim());
                    conectado = true;
                    estadoConexion = "Conectado a sala " + codigoSala + " (Piloto #" + miIdJugador + ")";
                    continue;
                }
                if (linea.startsWith("RELAY_INVITADO_CONECTADO|")) {
                    int idRemoto = Integer.parseInt(linea.split("\\|")[1].trim());
                    EstadoJugadorRemoto r = obtenerOCrearRemoto(idRemoto);
                    r.idJugador = idRemoto;
                    r.conectado = true;
                    conectado = true;
                    estadoConexion = "Escuadrón en sala " + codigoSala + " (" + getCantidadJugadores() + "/4)";
                    continue;
                }
                if (linea.startsWith("RELAY_INVITADO_SALIO|")) {
                    int idSalido = Integer.parseInt(linea.split("\\|")[1].trim());
                    EstadoJugadorRemoto r = remotos.remove(idSalido);
                    if (r != null) r.reiniciar();
                    conectado = !remotos.isEmpty();
                    estadoConexion = "Piloto #" + idSalido + " salió (" + getCantidadJugadores() + "/4)";
                    colaMensajes.add("DE|" + idSalido + "|" + ProtocoloRed.SALIR);
                    continue;
                }
                if (linea.startsWith("RELAY_ERROR|")) {
                    estadoConexion = linea.split("\\|")[1];
                    break;
                }

                String lineaNormalizada;
                if (!modoOnline && !linea.startsWith("DE|")) {
                    int idOrigen = esHost ? 2 : 1;
                    lineaNormalizada = "DE|" + idOrigen + "|" + linea;
                } else {
                    lineaNormalizada = linea;
                }

                // Interceptar paquetes CHAT hacia su cola dedicada
                String[] partes = ProtocoloRed.dividir(lineaNormalizada);
                if (partes.length >= 4 && ProtocoloRed.CHAT.equals(partes[0])) {
                    int idOrigen = ProtocoloRed.extraerIdOrigen(lineaNormalizada);
                    colaChat.add(new MensajeChat(idOrigen, partes[1], partes[2], partes[3], false));
                } else {
                    colaMensajes.add(lineaNormalizada);
                }
            }
        } catch (IOException e) {
            if (enEjecucion) {
                estadoConexion = "Conexión perdida con el servidor";
            }
        }
    }

    public void enviar(String mensaje) {
        if (conectado && mensaje != null) {
            enviarLineaCruda(mensaje);
        }
    }

    public void enviarChat(String texto) {
        if (texto == null) return;
        String limpio = texto.replace("|", "").replace("\n", "").replace("\r", "").trim();
        if (limpio.isEmpty()) return;

        String nick = (ConfiguracionJuego.nicknameJugador != null && !ConfiguracionJuego.nicknameJugador.trim().isEmpty())
            ? ConfiguracionJuego.nicknameJugador.trim()
            : ("PILOTO " + miIdJugador);
        String nave = ConfiguracionJuego.naveSeleccionada != null ? ConfiguracionJuego.naveSeleccionada : "KAIRAX";

        // Agregar localmente de inmediato para feedback instantáneo
        colaChat.add(new MensajeChat(miIdJugador, nick, nave, limpio, true));

        // Enviar por red si hay conexión activa
        if (conectado) {
            enviarLineaCruda(ProtocoloRed.chat(nick, nave, limpio));
        }
    }

    public MensajeChat siguienteMensajeChat() {
        return colaChat.poll();
    }

    public String siguienteMensaje() {
        return colaMensajes.poll();
    }

    public boolean esSesionMultiplayer() {
        return enEjecucion && (conectado || !remotos.isEmpty());
    }

    public int getMiIdJugador() {
        return miIdJugador;
    }

    public int getCantidadJugadores() {
        return 1 + remotos.size();
    }

    public Map<Integer, EstadoJugadorRemoto> getMapaRemotos() {
        return remotos;
    }

    public Collection<EstadoJugadorRemoto> getRemotos() {
        return remotos.values();
    }

    public EstadoJugadorRemoto getRemoto(int idJugador) {
        return remotos.get(idJugador);
    }

    public EstadoJugadorRemoto getRemoto() {
        if (remotos.isEmpty()) return remotoFallback;
        return remotos.values().iterator().next();
    }

    private void limpiarRemotos() {
        for (EstadoJugadorRemoto r : remotos.values()) {
            r.reiniciar();
        }
        remotos.clear();
        remotoFallback.reiniciar();
    }

    public boolean isEsHost() { return esHost; }
    public boolean isConectado() { return conectado; }
    public boolean isModoOnline() { return modoOnline; }
    public String getCodigoSala() { return codigoSala; }
    public String getEstadoConexion() { return estadoConexion; }

    public void cerrar() {
        enEjecucion = false;
        conectado = false;
        codigoSala = "";
        miIdJugador = 1;
        colaMensajes.clear();
        colaChat.clear();
        limpiarRemotos();

        synchronized (lockEnvio) {
            try {
                if (salida != null) {
                    salida.println(ProtocoloRed.SALIR);
                    salida.close();
                }
            } catch (Exception ignored) {}
            salida = null;

            try { if (socket != null && !socket.isClosed()) socket.close(); } catch (IOException ignored) {}
            socket = null;
        }

        try { if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close(); } catch (IOException ignored) {}
        serverSocket = null;

        estadoConexion = "Desconectado";
    }

    public static String obtenerIpLocal() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                String nombre = ni.getDisplayName().toLowerCase();
                if (nombre.contains("virtual") || nombre.contains("vmware") || nombre.contains("vbox")) continue;

                Enumeration<InetAddress> direcciones = ni.getInetAddresses();
                while (direcciones.hasMoreElements()) {
                    InetAddress addr = direcciones.hasMoreElements() ? direcciones.nextElement() : null;
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}
        return "192.168.0.1";
    }
}