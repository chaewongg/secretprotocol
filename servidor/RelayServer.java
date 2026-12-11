import java.io.;
import java.net.;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class RelayServer {

    private static final int PUERTO = 7777;
    private static final int MAX_JUGADORES = 4;
    private static final MapString, Sala salas = new ConcurrentHashMap();
    private static final Random random = new Random();

    private static class ClienteSala {
        final int id;
        final Socket socket;
        final PrintWriter out;

        ClienteSala(int id, Socket socket, PrintWriter out) {
            this.id = id;
            this.socket = socket;
            this.out = out;
        }
    }

    private static class Sala {
        final String codigo;
        final MapInteger, ClienteSala clientes = new ConcurrentHashMap();

        Sala(String codigo) {
            this.codigo = codigo;
        }

        synchronized int asignarIdDisponible() {
            for (int id = 1; id = MAX_JUGADORES; id++) {
                if (!clientes.containsKey(id)) {
                    return id;
                }
            }
            return -1;
        }

        void broadcastDesde(int idEmisor, String linea) {
            String paquete = DE + idEmisor +  + linea;
            for (ClienteSala c  clientes.values()) {
                if (c.id != idEmisor) {
                    c.out.println(paquete);
                }
            }
        }

        void notificarATodosMenos(int idExcluido, String mensajeControl) {
            for (ClienteSala c  clientes.values()) {
                if (c.id != idExcluido) {
                    c.out.println(mensajeControl);
                }
            }
        }
    }

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(PUERTO);
        System.out.println(Secret Protocol Relay Server (4P + Chat) activo en puerto  + PUERTO);

        while (true) {
            Socket socket = server.accept();
            socket.setTcpNoDelay(true);
            new Thread(() - manejarConexion(socket)).start();
        }
    }

    private static void manejarConexion(Socket socket) {
        Sala salaActual = null;
        int miId = -1;

        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String primeraLinea = in.readLine();
            if (primeraLinea == null) return;

            if (RELAY_CREAR.equals(primeraLinea)) {
                String codigo = generarCodigoUnico();
                Sala sala = new Sala(codigo);
                miId = 1;
                sala.clientes.put(miId, new ClienteSala(miId, socket, out));
                salas.put(codigo, sala);
                salaActual = sala;

                out.println(RELAY_SALA_CREADA + codigo +  + miId);
                System.out.println(Sala creada  + codigo +  por P1);

                String linea;
                while ((linea = in.readLine()) != null) {
                    if (!linea.isEmpty()) {
                        sala.broadcastDesde(miId, linea);
                    }
                }

            } else if (primeraLinea.startsWith(RELAY_UNIRSE)) {
                String codigo = primeraLinea.split()[1].trim().toUpperCase();
                Sala sala = salas.get(codigo);

                if (sala == null) {
                    out.println(RELAY_ERRORSala no encontrada);
                    return;
                }

                miId = sala.asignarIdDisponible();
                if (miId  0) {
                    out.println(RELAY_ERRORLa sala está llena (44));
                    return;
                }

                salaActual = sala;
                sala.clientes.put(miId, new ClienteSala(miId, socket, out));

                out.println(RELAY_UNIDO + codigo +  + miId);

                 Informar al nuevo jugador de los que ya estaban adentro
                for (ClienteSala existente  sala.clientes.values()) {
                    if (existente.id != miId) {
                        out.println(RELAY_INVITADO_CONECTADO + existente.id);
                    }
                }

                 Informar a todos los demás del nuevo ingreso
                sala.notificarATodosMenos(miId, RELAY_INVITADO_CONECTADO + miId);
                System.out.println(Piloto # + miId +  unido a sala  + codigo);

                String linea;
                while ((linea = in.readLine()) != null) {
                    if (!linea.isEmpty()) {
                        sala.broadcastDesde(miId, linea);
                    }
                }
            }
        } catch (IOException ignored) {
        } finally {
            desconectarCliente(salaActual, miId);
        }
    }

    private static void desconectarCliente(Sala sala, int idJugador) {
        if (sala == null  idJugador  0) return;

        sala.clientes.remove(idJugador);

        if (idJugador == 1  sala.clientes.isEmpty()) {
            salas.remove(sala.codigo);
            for (ClienteSala c  sala.clientes.values()) {
                try { c.socket.close(); } catch (IOException ignored) {}
            }
            sala.clientes.clear();
            System.out.println(Sala cerrada  + sala.codigo);
        } else {
            sala.notificarATodosMenos(idJugador, RELAY_INVITADO_SALIO + idJugador);
            System.out.println(Piloto # + idJugador +  salió de sala  + sala.codigo);
        }
    }

    private static String generarCodigoUnico() {
        String chars = ABCDEFGHJKLMNPQRSTUVWXYZ23456789;
        String code;
        do {
            StringBuilder sb = new StringBuilder(5);
            for (int i = 0; i  5; i++) {
                sb.append(chars.charAt(random.nextInt(chars.length())));
            }
            code = sb.toString();
        } while (salas.containsKey(code));
        return code;
    }
}