import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Scanner;

public class Cliente {
    private static final String host = "localhost";
    private static final int puerto = 5500;
    

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);

        try (Socket socket = new Socket(host, puerto);
        PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            boolean enMenu = true;

            //Logica de Login y Registro en el cliente
            while(enMenu) {
                String serverSignal = entrada.readLine();

                if(serverSignal.equals("MENU_AUTH")) {
                    System.out.println("----- BIENVENIDO AL SERVIDOR -----");
                    System.out.println("1. Iniciar Sesión");
                    System.out.println("2. Registrarse");
                    System.out.print("Seleccione una opción: ");
                    String opcion = teclado.nextLine();
                    salida.println(opcion);

                    System.out.println("Introduce Usuario: ");
                    String user = teclado.nextLine();
                    System.out.println("Introduce Contraseña: ");
                    String pass = teclado.nextLine();

                    salida.println(user);
                    salida.println(pass);

                    String nombreUsuario = user;
                } else if (serverSignal.equals("AUTH_OK")) {
                    System.out.println("ACCESO CONCEDIDO. BIENVENIDO ");
                    enMenu = false; //Salid del menu de autenticación.
                } else if (serverSignal.startsWith("AUTH_ERROR")) {
                    System.out.println("Credenciales incorrectas. Inténtelo de nuevo.");
                }
            }

            //Bucle normal de mensajes una vez logueado
            System.out.println("Puede comenzar a enviar mensajes al servidor. Escriba 'SALIR' para terminar la conexión.");
            while (true) {
                System.out.print("> ");
                String texto = teclado.nextLine();
                salida.println(texto);

                String respuesta = entrada.readLine();
                System.out.println("Servidor: " + respuesta);
                if (texto.equalsIgnoreCase("SALIR")) break;
            }
        } catch (IOException e) {
        System.err.println("Error en la comunicación con el servidor: " + e.getMessage());
        }
    }
}