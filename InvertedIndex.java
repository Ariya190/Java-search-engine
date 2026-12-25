import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class InvertedIndex {
    private final Map<String, Map<Integer, Integer>> index;
    private final Map<Integer, String> documentNames;
    private final Map<Integer, Integer> documentLengths;
    private final Tokenizer tokenizer;
    public InvertedIndex(Tokenizer tokenizer) {
        this.index = new HashMap<>();
        this.documentNames = new HashMap<>();
        this.documentLengths = new HashMap<>();
        this.tokenizer = tokenizer;
    }
    public void addDocument(int docId, String docName, String content) {
        List<String> tokens = tokenizer.tokenize(content);

        documentNames.put(docId, docName);
        documentLengths.put(docId, tokens.size());
        for (String token : tokens) {
            Map<Integer, Integer> docFrequencies = index.computeIfAbsent(token, k -> new HashMap<>());
            docFrequencies.put(docId, docFrequencies.getOrDefault(docId, 0) + 1);
        }
    }
    public Set<SearchResult> search(String query) {
        List<String> queryTokens = tokenizer.tokenize(query);

        if (queryTokens.isEmpty() || documentNames.isEmpty()) {
            return Collections.emptySet();
        }

        int totalDocs = documentNames.size();
        Map<Integer, Double> docScores = new HashMap<>(); 
        for (String term : queryTokens) {
            Map<Integer, Integer> docFrequencies = index.get(term);
            if (docFrequencies == null) {
                continue;
            }
            int docsWithTerm = docFrequencies.size();
            double idf = Math.log((double) (totalDocs + 1) / (docsWithTerm + 1)) + 1.0;
            for (Map.Entry<Integer, Integer> entry : docFrequencies.entrySet()) {
                int docId = entry.getKey();
                int termCount = entry.getValue();
                int docLength = documentLengths.get(docId);

                double tf = (double) termCount / docLength;
                double score = tf * idf;
                docScores.put(docId, docScores.getOrDefault(docId, 0.0) + score);
            }
        }
        Set<SearchResult> rankedResults = new HashSet<>();
        for (Map.Entry<Integer, Double> entry : docScores.entrySet()) {
            int docId = entry.getKey();
            rankedResults.add(new SearchResult(docId, documentNames.get(docId), entry.getValue()));
        }
        Collections.sort(new ArrayList<>(rankedResults));
        return rankedResults;
    }

    public int getDocumentCount() {
        return documentNames.size();
    }
}