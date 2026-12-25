import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

public class SearchServer {

    private static final int PORT = 9090;
    private static final int MAX_THREADS = 10;
    private static final Path ENCRYPTED_INDEX_PATH = Paths.get("index.enc");

    public static void main(String[] args) {
        Scanner consoleScanner = new Scanner(System.in);
        InvertedIndex searchEngine = initializeEngine(consoleScanner);

        if (searchEngine == null) {
            System.err.println("Server startup aborted: Could not initialize search index.");
            return;
        }
        ExecutorService threadPool = Executors.newFixedThreadPool(MAX_THREADS);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("\n=== Java-Search Network Server Started ===");
            System.out.println("Listening on port: " + PORT);
            System.out.println("Indexed Documents: " + searchEngine.getDocumentCount());
            System.out.println("Waiting for client connections...");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                String clientAddress = clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort();
                System.out.println("[+] New client connected: " + clientAddress);
                threadPool.execute(() -> handleClient(clientSocket, clientAddress, searchEngine));
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            threadPool.shutdown();
            consoleScanner.close();
        }
    }
    private static void handleClient(Socket clientSocket, String clientAddress, InvertedIndex engine) {
        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            out.println("Connected to J-Search Server! Type your query or 'exit' to disconnect.");
            out.println("<END>");

            String query;
            while ((query = in.readLine()) != null) {
                if ("exit".equalsIgnoreCase(query.trim())) {
                    out.println("Goodbye!");
                    out.println("<END>");
                    break;
                }

                System.out.println("[Query from " + clientAddress + "]: " + query);
                List<SearchResult> results = engine.search(query);

                if (results.isEmpty()) {
                    out.println("No match found.");
                } else {
                    out.println("Ranked Results (" + results.size() + " document(s)):");
                    int rank = 1;
                    for (SearchResult res : results) {
                        out.printf(" #%d [Score: %.4f] %s (ID: %d)%n",
                                rank++, res.getScore(), res.getDocName(), res.getDocId());
                    }
                }
                out.println("<END>");
            }
        } catch (IOException e) {
            System.out.println("[-] Connection lost with " + clientAddress);
        } finally {
            try {
                clientSocket.close();
                System.out.println("[-] Client disconnected: " + clientAddress);
            } catch (IOException ignored) {
            }
        }
    }
    private static InvertedIndex initializeEngine(Scanner scanner) {
        System.out.println("=== Server Index Setup ===");
        System.out.println("1. Load from 'data' folder");
        System.out.println("2. Load from encrypted 'index.enc'");
        System.out.print("Choose option (1 or 2): ");
        String choice = scanner.nextLine().trim();

        if ("2".equals(choice)) {
            if (!Files.exists(ENCRYPTED_INDEX_PATH)) {
                System.err.println("Error: 'index.enc' does not exist.");
                return null;
            }
            System.out.print("Enter decryption password: ");
            String password = scanner.nextLine();
            try {
                return IndexCryptoStorage.loadEncryptedIndex(ENCRYPTED_INDEX_PATH, password);
            } catch (Exception e) {
                System.err.println("Decryption failed: " + e.getMessage());
                return null;
            }
        } else {
            Tokenizer tokenizer = new Tokenizer();
            InvertedIndex engine = new InvertedIndex(tokenizer);
            Path dataFolder = Paths.get("data");

            if (!Files.exists(dataFolder) || !Files.isDirectory(dataFolder)) {
                System.err.println("Error: 'data' folder not found.");
                return null;
            }

            try (Stream<Path> paths = Files.list(dataFolder)) {
                int docId = 1;
                var txtFiles = paths
                        .filter(Files::isRegularFile)
                        .filter(p -> p.toString().toLowerCase().endsWith(".txt"))
                        .toList();

                for (Path file : txtFiles) {
                    engine.addDocument(docId++, file.getFileName().toString(), Files.readString(file));
                }
                return engine;
            } catch (IOException e) {
                System.err.println("Error reading documents: " + e.getMessage());
                return null;
            }
        }
    }
}