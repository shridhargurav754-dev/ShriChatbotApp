package com.example.chatbot;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView welcomeTextView;
    private EditText messageEditText;
    private ImageButton sendButton;

    private List<Message> messageList;
    private MessageAdapter messageAdapter;
    private ChatbotEngine chatbotEngine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recycler_view);
        welcomeTextView = findViewById(R.id.welcome_text);
        messageEditText = findViewById(R.id.message_edit_text);
        sendButton = findViewById(R.id.send_btn);

        messageList = new ArrayList<>();

        // Initialize ChatbotEngine (Loads 1000+ responses from JSON asset)
        chatbotEngine = new ChatbotEngine(this);

        // Setup RecyclerView
        messageAdapter = new MessageAdapter(messageList);
        LinearLayoutManager llm = new LinearLayoutManager(this);
        llm.setStackFromEnd(true);
        recyclerView.setLayoutManager(llm);
        recyclerView.setAdapter(messageAdapter);

        // Welcome bot message
        addBotMessage("Hello! I am ShriChatbot. I have an offline knowledge base of over 1,000 questions and answers across Science, Tech, Android, History, Geography, and Math. How can I help you today?");

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String question = messageEditText.getText().toString().trim();
                if (!question.isEmpty()) {
                    sendMessage(question);
                }
            }
        });
    }

    private void sendMessage(String question) {
        // Add User Message
        addToChat(question, Message.SENT_BY_ME);
        messageEditText.setText("");

        welcomeTextView.setVisibility(View.GONE);

        // Get Offline Bot Response
        String response = chatbotEngine.getResponse(question);
        addBotMessage(response);
    }

    private void addBotMessage(String text) {
        addToChat(text, Message.SENT_BY_BOT);
    }

    private void addToChat(String message, String sentBy) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                messageList.add(new Message(message, sentBy));
                messageAdapter.notifyItemInserted(messageList.size() - 1);
                recyclerView.smoothScrollToPosition(messageList.size());
            }
        });
    }
}
