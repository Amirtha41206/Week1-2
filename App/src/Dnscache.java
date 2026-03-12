import java.util.*;

class PlagiarismDetector {

    private int N = 5; // n-gram size

    // ngram -> set of document IDs
    private HashMap<String, Set<String>> ngramIndex;

    // documentId -> list of ngrams
    private HashMap<String, List<String>> documentNgrams;

    public PlagiarismDetector(int n) {
        this.N = n;
        ngramIndex = new HashMap<>();
        documentNgrams = new HashMap<>();
    }

    // Break text into n-grams
    private List<String> generateNgrams(String text) {

        String[] words = text.toLowerCase().replaceAll("[^a-z0-9 ]", "").split("\\s+");

        List<String> ngrams = new ArrayList<>();

        for (int i = 0; i <= words.length - N; i++) {

            StringBuilder sb = new StringBuilder();

            for (int j = 0; j < N; j++) {
                sb.append(words[i + j]).append(" ");
            }

            ngrams.add(sb.toString().trim());
        }

        return ngrams;
    }

    // Add document to database
    public void addDocument(String documentId, String text) {

        List<String> ngrams = generateNgrams(text);

        documentNgrams.put(documentId, ngrams);

        for (String gram : ngrams) {

            ngramIndex.putIfAbsent(gram, new HashSet<>());

            ngramIndex.get(gram).add(documentId);
        }
    }

    // Analyze new document
    public void analyzeDocument(String documentId, String text) {

        List<String> ngrams = generateNgrams(text);

        System.out.println("Extracted " + ngrams.size() + " n-grams");

        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String gram : ngrams) {

            if (ngramIndex.containsKey(gram)) {

                for (String doc : ngramIndex.get(gram)) {

                    matchCount.put(doc, matchCount.getOrDefault(doc, 0) + 1);
                }
            }
        }

        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {

            String doc = entry.getKey();
            int matches = entry.getValue();

            double similarity = ((double) matches / ngrams.size()) * 100;

            System.out.printf("Found %d matching n-grams with \"%s\"%n", matches, doc);
            System.out.printf("Similarity: %.2f%% ", similarity);

            if (similarity > 60) {
                System.out.println("(PLAGIARISM DETECTED)");
            } else if (similarity > 10) {
                System.out.println("(Suspicious)");
            } else {
                System.out.println("(Low similarity)");
            }
        }
    }
}

public class Dnscache {

    public static void main(String[] args) {

        PlagiarismDetector detector = new PlagiarismDetector(5);

        String essay1 = "machine learning is a field of artificial intelligence that allows systems to learn automatically";
        String essay2 = "machine learning is a branch of artificial intelligence that allows computers to learn from data";
        String essay3 = "the quick brown fox jumps over the lazy dog in the forest";

        detector.addDocument("essay_089.txt", essay1);
        detector.addDocument("essay_092.txt", essay2);

        detector.analyzeDocument("essay_123.txt", essay3);
    }
}