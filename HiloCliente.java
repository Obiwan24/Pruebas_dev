import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;




public class HiloCliente implements Runnable{
    private Socket SocketCliente;
    

    public HiloCliente(Socket socketCliente) {
        this.SocketCliente = socketCliente;
    }

    @Override
    public void run() {
        /*
            Canales de comuncación:
            BufferedReader para leer
            PrintWriter para escribir
             */
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(SocketCliente.getInputStream()));
            PrintWriter salida = new PrintWriter(SocketCliente.getOutputStream(), true);){
                String usuarioLogueado = null;
                boolean autenticado = false;

                //FASE AUTENTICACIÓN
                while(!autenticado) {
                    salida.println("MENU_AUTH"); //Envia señal al cliente para mostrar el menu.
                    String opcion = entrada.readLine(); // 1, 2 o 3.

                    String user = entrada.readLine();
                    String pass = entrada.readLine();

                    if(opcion.equals("1")) { //LOGIN
                        if(Servidor.bdUsuarios.containsKey(user) && Servidor.bdUsuarios.get(user).equals(pass)) {
                            salida.println("AUTH_OK");
                            usuarioLogueado = user;
                            autenticado = true;
                        } else {
                            salida.println("AUTH_ERROR: Usuario o contraseña incorrectos.");
                        } 
                        }else if ( opcion.equals("2")) { //REGISTRO 
                            if (Servidor.bdUsuarios.containsKey(user)){
                                salida.println("AUTH.ERROR: El usuario ya existe.");
                            } else{
                                //Crear objeto usuario y guardarlo en el HashMap del servidor
                                Servidor.bdUsuarios.put(user, pass);

                                salida.println("AUTH_OK");
                                usuarioLogueado = user;
                                autenticado = true;
                                System.out.println("Nuevo usuario registrado: " + user);
                            }
                        }
                    }    
                //BUCLE PRINCIPAL (SOLO SI ESTA AUTENTICADO)
                System.out.println("Usuario " + usuarioLogueado + " ha iniciado sesión.");
                String mensajeCliente;
                while((mensajeCliente = entrada.readLine()) != null) {
                    if(mensajeCliente.equalsIgnoreCase("SALIR")) {
                        salida.println("Desconectado de forma segura. ");
                        break;
                    }
                    salida.println("RESPUESTA: " + mensajeCliente.toUpperCase() + " tiene " + mensajeCliente.length() + " caracteres.");
                }
        } catch (IOException e) {
            System.err.println("Error en la comunicación con el cliente: " + e.getMessage());
        } finally {
            try {
                SocketCliente.close();
            } catch (IOException e) {
                System.err.println("Error al cerrar la conexión con el cliente: " + e.getMessage());
            }
        }
    }
}