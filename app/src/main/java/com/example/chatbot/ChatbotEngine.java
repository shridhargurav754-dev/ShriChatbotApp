package com.example.chatbot;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ChatbotEngine {
    private static final String TAG = "ChatbotEngine";
    private static final String JSON_FILE_NAME = "questions_answers.json";

    private final List<QuestionAnswer> knowledgeBase = new ArrayList<>();
    private final Set<String> stopWords = new HashSet<>(Arrays.asList(
            "a", "an", "the", "is", "are", "was", "were", "be", "been", "being",
            "have", "has", "had", "do", "does", "did", "will", "would", "shall",
            "should", "can", "could", "may", "might", "must", "to", "of", "in",
            "for", "on", "with", "at", "by", "from", "up", "about", "into", "over",
            "after", "what", "which", "who", "whom", "this", "that", "these",
            "those", "am", "it", "its", "me", "my", "myself", "we", "our", "you",
            "your", "tell", "give", "explain", "please", "can", "know"
    ));

    public ChatbotEngine(Context context) {
        loadKnowledgeBase(context);
    }

    /**
     * Parses the JSON file from app assets into the in-memory knowledge base.
     */
    private void loadKnowledgeBase(Context context) {
        try {
            InputStream is = context.getAssets().open(JSON_FILE_NAME);
            int size = is.available();
            byte[] buffer = new byte[size];
            int read = is.read(buffer);
            is.close();

            if (read > 0) {
                String jsonString = new String(buffer, StandardCharsets.UTF_8);
                JSONArray jsonArray = new JSONArray(jsonString);

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    int id = obj.optInt("id", i + 1);
                    String category = obj.optString("category", "General");
                    String question = obj.optString("question", "");
                    String answer = obj.optString("answer", "");

                    if (!question.isEmpty() && !answer.isEmpty()) {
                        knowledgeBase.add(new QuestionAnswer(id, category, question, answer));
                    }
                }
            }
            Log.d(TAG, "Knowledge base successfully loaded. Total items: " + knowledgeBase.size());
        } catch (Exception e) {
            Log.e(TAG, "Error loading knowledge base from assets", e);
        }
    }

    public int getKnowledgeBaseSize() {
        return knowledgeBase.size();
    }

    /**
     * Finds the best matching answer for the user query using keyword matching algorithms.
     */
    public String getResponse(String userQuery) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            return "Please type a message or question!";
        }

        String rawQuery = userQuery.trim();
        String normalizedQuery = normalize(rawQuery);
        Set<String> queryKeywords = extractKeywords(normalizedQuery);

        // Check for common greeting / casual expressions
        String greetingResponse = checkGreetings(normalizedQuery);
        if (greetingResponse != null) {
            return greetingResponse;
        }

        QuestionAnswer bestMatch = null;
        double maxScore = 0.0;

        for (QuestionAnswer item : knowledgeBase) {
            String normQuestion = normalize(item.getQuestion());
            Set<String> questionKeywords = extractKeywords(normQuestion);

            // Tier 1: Exact Match
            if (normalizedQuery.equalsIgnoreCase(normQuestion)) {
                return item.getAnswer();
            }

            // Tier 2: Substring Match
            if (normalizedQuery.contains(" ") && ((" " + normalizedQuery + " ").contains(" " + normQuestion + " ")
                    || (" " + normQuestion + " ").contains(" " + normalizedQuery + " "))) {
                double score = 0.85;
                if (score > maxScore) {
                    maxScore = score;
                    bestMatch = item;
                }
            }

            // Tier 3: Keyword Overlap (Jaccard-based score)
            double overlapScore = calculateOverlapScore(queryKeywords, questionKeywords, item);
            if (overlapScore > maxScore) {
                maxScore = overlapScore;
                bestMatch = item;
            }
        }

        // Return best match answer if above threshold, otherwise fallback
        if (bestMatch != null && maxScore >= 0.25) {
            return bestMatch.getAnswer();
        }

        return getFallbackResponse();
    }

    private double calculateOverlapScore(Set<String> queryKeywords, Set<String> questionKeywords, QuestionAnswer item) {
        if (queryKeywords.isEmpty() || questionKeywords.isEmpty()) {
            return 0.0;
        }

        int matchCount = 0;
        for (String qWord : queryKeywords) {
            if (questionKeywords.contains(qWord)) {
                matchCount++;
            } else {
                // Partial prefix/stem match
                for (String kWord : questionKeywords) {
                    if (qWord.length() > 3 && kWord.length() > 3 &&
                            (qWord.startsWith(kWord) || kWord.startsWith(qWord))) {
                        matchCount++;
                        break;
                    }
                }
            }
        }

        double score = (2.0 * matchCount) / (queryKeywords.size() + questionKeywords.size());

        // Category bonus
        if (item.getCategory() != null) {
            String category = item.getCategory().toLowerCase(Locale.ROOT);
            for (String qWord : queryKeywords) {
                if (category.contains(qWord)) {
                    score += 0.1;
                }
            }
        }

        return score;
    }

    private String checkGreetings(String query) {
        if (query.matches("(hi+|hello|hey|namaste)( there| bot| shrichatbot)?")) {
            return "Hello! How can I help you today?";
        }
        if (query.matches("((hi+|hello|hey) )?(how are you|how r u|are you)( doing)?")) {
            return "Hi! I'm doing well, thank you. What would you like to ask?";
        }
        if (query.matches("good (morning|afternoon|evening)")) {
            return "Hello, and a good day to you! What would you like to ask?";
        }
        if (query.matches("(thanks|thank you)( so much| very much)?")) {
            return "You're welcome!";
        }
        if (query.matches("who are you|what is your name|what s your name")) {
            return "I am ShriChatbot, an offline assistant that answers from a local knowledge base.";
        }
        if (query.matches("(ok )?(bye|goodbye|good night|see you)")) {
            return "Goodbye! Have a great day!";
        }
        if (query.matches("help|what can you do")) {
            return "I can answer questions on Science, Technology, Android, History, Geography and Mathematics.";
        }
        return null;
    }

    private String normalize(String text) {
        if (text == null) return "";
        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-zA-Z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private Set<String> extractKeywords(String normalizedText) {
        Set<String> keywords = new HashSet<>();
        String[] words = normalizedText.split("\\s+");
        for (String word : words) {
            if (word.length() > 1 && !stopWords.contains(word)) {
                keywords.add(word);
            }
        }
        return keywords;
    }

    private String getFallbackResponse() {
        return "I'm sorry, I couldn't find a direct answer to that in my local offline knowledge base. Try asking about Science, Technology, Android, History, Geography, or Mathematics!";
    }
}
