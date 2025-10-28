package com.example.aiapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "GeminiDemo";
    private static final String SYSTEM_INSTRUCTION =
            "Answer in Hebrew, matter-of-factly and briefly. If there is code, use code blocks.";// תג לסינון ב‑Logcat

    private EditText editPrompt;
    private Button btnSend;
    private ProgressBar progress;
    private TextView txtAnswer;

    // יצירת Client עם המפתח שלנו (מ‑BuildConfig)
    private Client client;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate()");
        editPrompt = findViewById(R.id.editPrompt);
        btnSend = findViewById(R.id.btnSend);
        progress = findViewById(R.id.progress);
        txtAnswer = findViewById(R.id.txtAnswer);

        String apiKey = BuildConfig.GOOGLE_API_KEY;
        if (apiKey == null || apiKey.isEmpty()) {
            Log.w(TAG, "GOOGLE_API_KEY is empty – did you set it in local.properties?");
        } else {
            Log.d(TAG, "Loaded GOOGLE_API_KEY (length=" + apiKey.length() + ")");
        }
        client = Client.builder().apiKey(apiKey).build();

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Send button clicked");
                sendToGemini();
            }
        });
    }

    /*private void sendToGemini() {
        final String prompt = editPrompt.getText().toString().trim();
        if (prompt.isEmpty()) {
            editPrompt.setError("הקלידו שאלה");
            Log.w(TAG, "Empty prompt – showing EditText error");
            return;
        }
        final String shortPrompt = prompt.length() > 80 ? prompt.substring(0, 80) + "…" : prompt;
        Log.d(TAG, "sendToGemini() prompt=('" + shortPrompt + "') len=" + prompt.length());

        progress.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);
        txtAnswer.setText("");

        final String model = "gemini-2.5-flash";
        Log.d(TAG, "Starting request to model: " + model);

        // ריצה על Thread רקע כדי לא לחסום את ה‑UI
        new Thread(new Runnable() {
            @Override
            public void run() {
                long t0 = System.nanoTime();
                try {
                    // שליחה למודל (פעולת רשת סינכרונית)
                    GenerateContentResponse response = client.models.generateContent(
                            model, // שם המודל
                            prompt,
                            null   // קונפיגורציה נוספת (לא חובה)
                    );
                    long durMs = (System.nanoTime() - t0) / 1_000_000;
                    final String text = response.text();
                    Log.d(TAG, "Response received in " + durMs + " ms; text? " + (text != null));

                    final String uiText = (text != null && !text.isEmpty()) ? text : "אין טקסט בתשובה. נסו שוב.";

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Log.v(TAG, "Updating UI with response (length=" + uiText.length() + ")");
                            progress.setVisibility(View.GONE);
                            btnSend.setEnabled(true);
                            txtAnswer.setText(uiText);
                        }
                    });
                } catch (final Exception e) {
                    final long durMs = (System.nanoTime() - t0) / 1_000_000;
                    Log.e(TAG, "Request failed after " + durMs + " ms: " + e.getMessage(), e);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progress.setVisibility(View.GONE);
                            btnSend.setEnabled(true);
                            txtAnswer.setText("שגיאה: " + e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }*/

    private String buildPromptWithSystem(String userPrompt) {
        return "[SYSTEM] " + SYSTEM_INSTRUCTION + "[USER] " + userPrompt;
    }

    private void sendToGemini() {
        String prompt =  "Reply using a witty comment that a blackjack dealer would say as if you were said dealer.";
        if (prompt.isEmpty()) {
            editPrompt.setError("הקלידו שאלה");
            return;
        }

        final String model = "gemini-2.5-flash";
        final String fullPrompt = buildPromptWithSystem(prompt);

        new Thread(() -> {
            try {
                GenerateContentResponse response = client.models.generateContent(
                        model,
                        fullPrompt,
                        null
                );
                final String text = response.text();
                runOnUiThread(() -> txtAnswer.setText(text));
            } catch (Exception e) {
                runOnUiThread(() -> txtAnswer.setText("שגיאה: " + e.getMessage()));
            }
        }).start();
    }
}