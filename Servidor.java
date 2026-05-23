import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class Servidor {
    private static final int puerto = 5500;
    //BD virtual para guardar usuarios registrados
    public static final HashMap<String, String> bdUsuarios = new HashMap<>();

    static {
        bdUsuarios.put("admin", "Admin123"); //Usuario de prueba administrador
    }

    public static void main(String[] args) {

        System.out.println("Iniciando servidor en el puerto " + puerto);

        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor iniciado. Esperando conexiones...");

            while (true) {
                //Interrupcion del codigo hasta que se conecta un cliente
                Socket socketCliente = servidor.accept();

                //Crea tarea y lanza el hilo 
                HiloCliente tarea = new HiloCliente(socketCliente);
                Thread hilo = new Thread(tarea);
                hilo.start();

                //Al usar start() el bucle while vuelve arriba para esperar otro cliente.
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
}