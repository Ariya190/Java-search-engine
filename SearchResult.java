public class SearchResult implements Comparable <SearchResult> {
    private final int docId;
    private final String docName;
    private final double score;

    public SearchResult(int docId, String docName, double score) {
        this.docId = docId;
        this.docName = docName;
        this.score = score;
    }
    public int getDocId() {
        return docId;
    }

    public String getDocName() {
        return docName;
    }

    public double getScore() {
        return score;
    }

    @Override
    public int compareTo(SearchResult other) {
        return Double.compare(other.score, this.score);
    }
}
