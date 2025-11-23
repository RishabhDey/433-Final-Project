package com.example.asmt_3;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CommentBoardActivity extends AppCompatActivity {

    private DB db;
    private EditText searchEditText;
    private CheckBox filterCheckbox;
    private TextView selectionMessage;
    private Button findButton, commentButton;
    private ListView imagesListView, commentsListView;

    private CommentBoardImageListAdapter imageAdapter;
    private CommentListAdapter commentAdapter;

    private List<ImageAttrs> allImages;
    private List<CommentItem> comments;

    // Friend personas
    private Friend[] friends;
    private Random random = new Random();

    private static final String GEMINI_API_KEY = "AIzaSyB-L9OQvq5-V7jBHQFO_zQpCOnBmjg7Xtc";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.comment_board);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        db = new DB(this);


        searchEditText = findViewById(R.id.searchEditText);
        filterCheckbox = findViewById(R.id.filterCheckbox);
        selectionMessage = findViewById(R.id.selectionMessage);
        findButton = findViewById(R.id.findButton);
        commentButton = findViewById(R.id.commentButton);
        imagesListView = findViewById(R.id.imagesListView);
        commentsListView = findViewById(R.id.commentsListView);


        allImages = new ArrayList<>();
        comments = new ArrayList<>();

        friends = new Friend[] {
                new Friend(R.drawable.critical, "Alex", "critical and analytical"),
                new Friend(R.drawable.supportive, "Jordan", "supportive and encouraging"),
                new Friend(R.drawable.angry, "Taylor", "angry and annoying"),
                new Friend(R.drawable.rude, "Morgan", "rude and asks accusatory questions"),
                new Friend(R.drawable.happy, "Casey", "happy and enthusiastic")
        };

        imageAdapter = new CommentBoardImageListAdapter(this, allImages, (position, image) -> {
            if (image != null) {
                selectionMessage.setText("You selected: " + image.tags);
            } else {
                selectionMessage.setText("No image selected");
            }
        });
        imagesListView.setAdapter(imageAdapter);

        commentAdapter = new CommentListAdapter(this, comments);
        commentsListView.setAdapter(commentAdapter);

        loadImages("");

        findButton.setOnClickListener(v -> {
            String searchTags = searchEditText.getText().toString().trim();
            loadImages(searchTags);
        });

        filterCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String searchTags = searchEditText.getText().toString().trim();
            loadImages(searchTags);
        });

        commentButton.setOnClickListener(v -> {
            generateComments();
        });
    }

    private void loadImages(String searchTags) {
        allImages.clear();

        boolean showBoth = filterCheckbox.isChecked();

        if (searchTags.isEmpty()) {
            allImages.addAll(db.getImagesWithFilter("", true, showBoth));
        } else {
            String[] tags = searchTags.split(",");
            List<ImageAttrs> results = new ArrayList<>();

            for (String tag : tags) {
                List<ImageAttrs> tagResults = db.getImagesWithFilter(tag.trim(), true, showBoth);
                for (ImageAttrs img : tagResults) {
                    boolean isDuplicate = false;
                    for (ImageAttrs existing : results) {
                        if (existing.datetime.equals(img.datetime) && existing.tags.equals(img.tags)) {
                            isDuplicate = true;
                            break;
                        }
                    }
                    if (!isDuplicate) {
                        results.add(img);
                    }
                }
            }
            allImages.addAll(results);
        }

        imageAdapter.notifyDataSetChanged();
    }

    private void generateComments() {
        ImageAttrs selectedImage = imageAdapter.getSelectedImage();

        if (selectedImage == null) {
            Toast.makeText(this, "Please select an image first!", Toast.LENGTH_SHORT).show();
            return;
        }
        comments.clear();
        commentAdapter.notifyDataSetChanged();

        int numComments = 7 + random.nextInt(4); // 7 to 10

        generateNextComment(selectedImage, 0, numComments);
    }

    private void generateNextComment(ImageAttrs selectedImage, int currentIndex, int totalComments) {
        if (currentIndex >= totalComments) {
            return;
        }

        Friend friend = friends[random.nextInt(friends.length)];


        StringBuilder previousComments = new StringBuilder();
        for (CommentItem comment : comments) {
            previousComments.append(comment.name).append(": ").append(comment.comment).append("\n");
        }

        String prompt = "You are " + friend.name + ", who is " + friend.persona + ". " +
                "The user posted a photo tagged: " + selectedImage.tags + ". ";

        if (previousComments.length() > 0) {
            prompt += "Previous comments:\n" + previousComments.toString() + "\n";
        }

        prompt += "Generate a relevant comment (15-20 words maximum). Be conversational and natural.";

        callGemini(friend, prompt, () -> {
            generateNextComment(selectedImage, currentIndex + 1, totalComments);
        });
    }

    private void callGemini(Friend friend, String prompt, Runnable onComplete) {
        String json = "{\"contents\":[{\"parts\":[{\"text\":\"" +
                prompt.replace("\"", "\\\"").replace("\n", "\\n") +
                "\"}]}]}";

        RequestBody body = RequestBody.create(json, MediaType.get("application/json"));

        Request request = new Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
                .addHeader("x-goog-api-key", GEMINI_API_KEY)
                .post(body)
                .build();

        OkHttpClient client = new OkHttpClient();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e("GEMINI", "Failed", e);
                runOnUiThread(() -> {
                    Toast.makeText(CommentBoardActivity.this, "Failed to generate comment", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String responseBody = response.body().string();
                Log.v("GEMINI", responseBody);

                try {
                    JSONObject json = new JSONObject(responseBody);
                    String text = json.getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text");

                    String datetime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

                    runOnUiThread(() -> {
                        comments.add(new CommentItem(friend.photoId, friend.name, text.trim(), datetime));
                        commentAdapter.notifyDataSetChanged();

                        if (onComplete != null) {
                            new Handler(Looper.getMainLooper()).postDelayed(onComplete, 3000);
                        }
                    });
                } catch (Exception e) {
                    Log.e("GEMINI", "Parse error", e);
                }
            }
        });
    }
}