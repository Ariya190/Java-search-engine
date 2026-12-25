import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
public class InvertedIndex {
    private final Map<String, Set<Integer>> index;
    private final Map<Integer, String> documentNames;
    private final Tokenizer tokenizer;
    public InvertedIndex(Tokenizer tokenizer) {
        this.index = new HashMap<>();
        this.documentNames = new HashMap<>();
        this.tokenizer = tokenizer;
    }
    public void addDocument(int docId, String docName, String content) {
        documentNames.put(docId, docName);
        for (String token : tokenizer.tokenize(content)) {
            index.computeIfAbsent(token, k -> new TreeSet<>()).add(docId);
        }
    }
    public Set<Integer> search(String query) {
        List<String> queryTokens = tokenizer.tokenize(query);
        if (queryTokens.isEmpty()) {
            return Collections.emptySet();
        }
        String targetWord = queryTokens.get(0);
        return index.getOrDefault(targetWord, Set.of());
    }
    public int getDocumentCount() {
        return documentNames.size();
    }
    public String getDocumentName(int docId) {
        return documentNames.getOrDefault(docId, "Unknown Document");
    }
    }
    
