import java.util.Set;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Tokenizer tokenizer = new Tokenizer();
        InvertedIndex searchEngine = new InvertedIndex(tokenizer);

        searchEngine.addDocument(1, "doc1_java.txt",
                "Java is a high-level object-oriented programming language.");
        searchEngine.addDocument(2, "doc2_algorithms.txt",
                "Data structures and algorithms are core topics in computer science.");
        searchEngine.addDocument(3, "doc3_search.txt",
                "Search engines use inverted index for fast information retrieval.");
        searchEngine.addDocument(4, "doc4_spring.txt",
                "Spring Boot builds production Java backend applications.");

                System.out.println("=== Java-Search Engine Ready ===");
        System.out.println("Indexed Documents: " + searchEngine.getDocumentCount());
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\nSearch keyword (or 'exit'): ");
            String input = scanner.nextLine();
            if ("exit".equalsIgnoreCase(input.trim())) {
                break;
            }
            Set<Integer> results = searchEngine.search(input);
        if (results.isEmpty()) {
            System.out.println("No match found.");
        } else {
            System.out.println("Found in " + results.size() + " document(s):");
            for (int Id : results) {
                System.out.println(" -> [ID: " + Id + "] " + searchEngine.getDocumentName(Id));
            }
        }
        scanner.close();
        }
    }
}
