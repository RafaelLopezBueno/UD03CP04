import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClienteClavesTCP {
    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));

        try (Socket socket = new Socket("127.0.0.1", 5100);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Conectado al servicio de contraseñas.");

            boolean salir = false;
            while (!salir) {
                System.out.println();
                System.out.println("1. Evaluar contraseña");
                System.out.println("2. Generar contraseña");
                System.out.println("3. Salir");
                System.out.print("Elige una opción: ");
                String opcion = teclado.readLine();
                if (opcion == null) {
                    break;
                }

                switch (opcion.trim()) {
                    case "1":
                        System.out.print("Introduce la contraseña a evaluar: ");
                        salida.println("EVALUAR " + teclado.readLine());
                        System.out.println("Fortaleza: " + entrada.readLine());
                        break;
                    case "2":
                        System.out.print("Introduce la longitud (8-32): ");
                        salida.println("GENERAR " + teclado.readLine());
                        System.out.println("Respuesta: " + entrada.readLine());
                        break;
                    case "3":
                        salida.println("FIN");
                        System.out.println("Servidor: " + entrada.readLine());
                        salir = true;
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            }
        } catch (IOException e) {
            System.out.println("No se pudo conectar con el servidor: " + e.getMessage());
        }
    }
}
