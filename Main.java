import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) {
        Tokenizer tokenizer = new Tokenizer();
        InvertedIndex searchEngine = new InvertedIndex(tokenizer);
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter folder path to index (press Enter for default 'data'): ");
        String folderInput = scanner.nextLine().trim();
        String targetFolder = folderInput.isEmpty() ? "data" : folderInput;

        Path dataFolder = Paths.get(targetFolder);
        loadDocumentsFromDirectory(dataFolder, searchEngine);

        System.out.println("\n=== Java-Search Engine (TF-IDF Ranked Mode) ===");
        System.out.println("Total Indexed Documents: " + searchEngine.getDocumentCount());

        while (true) {
            System.out.print("\nSearch query (or 'exit'): ");
            String input = scanner.nextLine();

            if ("exit".equalsIgnoreCase(input.trim())) {
                System.out.println("Shutting down...");
                break;
            }
            Set<SearchResult> results = searchEngine.search(input);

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