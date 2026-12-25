import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
public class Tokenizer implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Set<String> stopWords = Set.of(
        "a", "an", "the", "and", "or", "but", "if", "then", "else",
        "for", "while", "of", "in", "on", "at", "to", "from"
    );
    public List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return tokens;
        }
        String normalized = text.toLowerCase();
        normalized = normalized.replaceAll("[^a-z0-9\\s]", " ");
        String[] rawWords = normalized.trim().split("\\s+");
        for (String word : rawWords) {
            if (!word.isEmpty() && !stopWords.contains(word)) {
                tokens.add(word);
            }
        }
        return tokens;
    }
}
