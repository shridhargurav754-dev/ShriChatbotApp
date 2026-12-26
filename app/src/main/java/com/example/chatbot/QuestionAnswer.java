package com.example.chatbot;

public class QuestionAnswer {
    private final int id;
    private final String category;
    private final String question;
    private final String answer;

    public QuestionAnswer(int id, String category, String question, String answer) {
        this.id = id;
        this.category = category;
        this.question = question;
        this.answer = answer;
    }

    public int getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}
