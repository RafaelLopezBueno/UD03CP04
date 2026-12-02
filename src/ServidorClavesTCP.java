import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class ServidorClavesTCP {
    private static final String CARACTERES =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom random = new SecureRandom();

    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        int puerto = 5100;

        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("ServidorClavesTCP escuchando en el puerto " + puerto + "...");
            while (true) { // un cliente por turno
                try (Socket cliente = servidor.accept();
                     BufferedReader entrada = new BufferedReader(
                             new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter salida = new PrintWriter(
                             new OutputStreamWriter(cliente.getOutputStream(), StandardCharsets.UTF_8), true)) {
                    System.out.println("Cliente conectado desde " + cliente.getInetAddress().getHostAddress());

                    String linea;
                    while ((linea = entrada.readLine()) != null) {
                        if (linea.trim().equalsIgnoreCase("FIN")) {
                            salida.println("ADIOS");
                            break;
                        }
                        salida.println(procesar(linea));
                    }
                } catch (IOException e) {
                    System.out.println("Error con el cliente: " + e.getMessage());
                }
            }
        }
    }

    private static String procesar(String linea) {
        String[] partes = linea.trim().split("\\s+", 2);
        String comando = partes[0].toUpperCase();
        String argumento = partes.length > 1 ? partes[1] : "";

        switch (comando) {
            case "EVALUAR":
                return evaluar(argumento);
            case "GENERAR":
                return generar(argumento);
            default:
                return "ERROR_COMANDO";
        }
    }

    private static String evaluar(String password) {
        boolean mayuscula = false, minuscula = false, digito = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                mayuscula = true;
            } else if (Character.isLowerCase(c)) {
                minuscula = true;
            } else if (Character.isDigit(c)) {
                digito = true;
            }
        }
        if (password.length() >= 8 && mayuscula && minuscula && digito) {
            return "FUERTE";
        }
        if (password.length() >= 6) {
            return "MEDIA";
        }
        return "DEBIL";
    }

    private static String generar(String parametro) {
        int longitud;
        try {
            longitud = Integer.parseInt(parametro.trim());
        } catch (NumberFormatException e) {
            return "ERROR_PARAMETRO";
        }
        if (longitud < 8 || longitud > 32) {
            return "ERROR_PARAMETRO";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            sb.append(CARACTERES.charAt(random.nextInt(CARACTERES.length())));
        }
        return sb.toString();
    }
}
