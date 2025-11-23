package com.example.asmt_3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button photoTaggerButton = findViewById(R.id.photoTaggerButton);
        Button sketchTaggerButton = findViewById(R.id.sketchTaggerButton);
        Button commentBoardButton = findViewById(R.id.commentBoardButton);

        photoTaggerButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PhotoTaggerActivity.class);
            startActivity(intent);
        });

        sketchTaggerButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SketchTaggerActivity.class);
            startActivity(intent);
        });

        commentBoardButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CommentBoardActivity.class);
            startActivity(intent);
        });
    }
}