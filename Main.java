import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;
import javax.crypto.AEADBadTagException;

public class Main {

    private static final Path ENCRYPTED_INDEX_PATH = Paths.get("index.enc");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InvertedIndex searchEngine = null;

        System.out.println("=== J-Search Engine (AES-256 Encrypted Storage) ===");
        System.out.println("1. Index folder and save encrypted index (index.enc)");
        System.out.println("2. Load existing encrypted index from disk");
        System.out.print("Choose mode (1 or 2): ");
        String mode = scanner.nextLine().trim();

        if ("2".equals(mode)) {
            if (!Files.exists(ENCRYPTED_INDEX_PATH)) {
                System.out.println("Error: 'index.enc' not found! Please run mode 1 first.");
                scanner.close();
                return;
            }

            System.out.print("Enter decryption password: ");
            String password = scanner.nextLine();

            try {
                searchEngine = IndexCryptoStorage.loadEncryptedIndex(ENCRYPTED_INDEX_PATH, password);
                System.out.println("Success! Index decrypted and loaded.");
            } catch (AEADBadTagException e) {
                System.err.println("Access Denied: Wrong password or tampered index file!");
                scanner.close();
                return;
            } catch (Exception e) {
                System.err.println("Failed to load encrypted index: " + e.getMessage());
                scanner.close();
                return;
            }

        } else {
            Tokenizer tokenizer = new Tokenizer();
            searchEngine = new InvertedIndex(tokenizer);

            System.out.print("Enter folder path to index (press Enter for default 'data'): ");
            String folderInput = scanner.nextLine().trim();
            String targetFolder = folderInput.isEmpty() ? "data" : folderInput;

            loadDocumentsFromDirectory(Paths.get(targetFolder), searchEngine);

            System.out.print("Set a password to encrypt the index on disk (or Enter to skip): ");
            String password = scanner.nextLine();

            if (!password.isEmpty()) {
                try {
                    IndexCryptoStorage.saveEncryptedIndex(searchEngine, ENCRYPTED_INDEX_PATH, password);
                    System.out.println("Encrypted index saved securely to: " + ENCRYPTED_INDEX_PATH);
                } catch (IOException | GeneralSecurityException e) {
                    System.err.println("Encryption failed: " + e.getMessage());
                }
            }
        }

        System.out.println("\nTotal Indexed Documents: " + searchEngine.getDocumentCount());
        while (true) {
            System.out.print("\nSearch query (or 'exit'): ");
            String input = scanner.nextLine();

            if ("exit".equalsIgnoreCase(input.trim())) {
                System.out.println("Shutting down...");
                break;
            }

            List<SearchResult> results = searchEngine.search(input);

            if (results.isEmpty()) {
                System.out.println("No match found.");
            } else {
                System.out.println("Ranked Results (" + results.size() + " document(s)):");
                int rank = 1;
                for (SearchResult res : results) {
                    System.out.printf(" #%d [Score: %.4f] %s (ID: %d)%n",
                            rank++, res.getScore(), res.getDocName(), res.getDocId());
                }
            }
        }

        scanner.close();
    }

    private static void loadDocumentsFromDirectory(Path folderPath, InvertedIndex engine) {
        if (!Files.exists(folderPath) || !Files.isDirectory(folderPath)) {
            System.out.println("Warning: '" + folderPath + "' folder not found!");
            return;
        }

        try (Stream<Path> paths = Files.list(folderPath)) {
            int docId = 1;
            var txtFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".txt"))
                    .toList();

            for (Path file : txtFiles) {
                String content = Files.readString(file);
                String fileName = file.getFileName().toString();
                engine.addDocument(docId, fileName, content);
                docId++;
            }
        } catch (IOException e) {
            System.err.println("Error reading files from directory: " + e.getMessage());
        }
    }
}