import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class SearchClient {

    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 9090;

    public static void main(String[] args) {
        System.out.println("Connecting to J-Search Server at " + SERVER_HOST + ":" + SERVER_PORT + "...");

        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            BufferedReader serverIn = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter serverOut = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            Scanner userScanner = new Scanner(System.in)
        ) {
            readServerResponse(serverIn);

            while (true) {
                System.out.print("\nRemote Search Query (or 'exit'): ");
                String query = userScanner.nextLine();
                serverOut.println(query);
                readServerResponse(serverIn);

                if ("exit".equalsIgnoreCase(query.trim())) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Connection error: Is SearchServer running? (" + e.getMessage() + ")");
        }
    }
    private static void readServerResponse(BufferedReader serverIn) throws IOException {
        String line;
        while ((line = serverIn.readLine()) != null) {
            if ("<END>".equals(line)) {
                break;
            }
            System.out.println(line);
        }
    }
}