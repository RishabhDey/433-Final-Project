package com.example.asmt_3;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.vision.v1.Vision;
import com.google.api.services.vision.v1.VisionRequestInitializer;
import com.google.api.services.vision.v1.model.AnnotateImageRequest;
import com.google.api.services.vision.v1.model.BatchAnnotateImagesRequest;
import com.google.api.services.vision.v1.model.BatchAnnotateImagesResponse;
import com.google.api.services.vision.v1.model.EntityAnnotation;
import com.google.api.services.vision.v1.model.Feature;
import com.google.api.services.vision.v1.model.Image;

public class PhotoTaggerActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyBeI3mrUic82JmHd0zBG4UoGJnT_wi2TFw";
    private Uri imageUri;
    private ImageView imageView;
    private EditText tagsEditText;
    private EditText searchEditText;
    private ListView imagesListView;
    private ImageAdapter imageAdapter;
    private ActivityResultLauncher<Intent> camera;
    private static final int CAMERA_PERMISSION_CODE = 999;
    private DB db;
    private Bitmap currentBitmap;
    private List<ImageAttrs> currentResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.photo_tagger);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        db = new DB(this);

        imageView = findViewById(R.id.imageView);
        tagsEditText = findViewById(R.id.tagsEditText);
        searchEditText = findViewById(R.id.searchEditText);
        imagesListView = findViewById(R.id.imagesListView);

        camera = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadCapturedImage();
                    }
                });

        displayImageAttr(db.noTags());
    }

    public void onClickCamera(View view) {
        checkCamera();
    }

    public void onClickTags(View view) throws FileNotFoundException {
        if (currentBitmap != null) {
            displayAndClassifyImage();
        } else {
            return;
        }
    }

    public void onClickSave(View view) {
        if (currentBitmap != null) {
            String tags = tagsEditText.getText().toString().trim();
            String datetime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

            boolean success = db.insertImage(compressBitmap(currentBitmap), datetime, tags, "photo");

        } else {
            Toast.makeText(this, "No image to save", Toast.LENGTH_SHORT).show();
        }
        tagsEditText.setText("");
        displayImageAttr(db.noTags());
    }

    public void onClickFind(View view) {
        String queryTag = searchEditText.getText().toString().trim();

        if (queryTag.isEmpty()) {
            currentResults = db.noTags();
        } else {
            currentResults = db.ImagesWithTags(queryTag);
        }

        displayImageAttr(currentResults);
    }

    private void displayImageAttr(List<ImageAttrs> images) {
        imageAdapter = new ImageAdapter(this, images);
        imagesListView.setAdapter(imageAdapter);
    }

    private void checkCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE);
        } else {
            launchCamera();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchCamera() {
        File imageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File imageFile = new File(imageDir, "IMG_" + timeStamp + ".png");
        imageUri = FileProvider.getUriForFile(this, "com.example.asmt_3.fileprovider", imageFile);

        Intent camIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        camIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);

        camera.launch(camIntent);
    }

    private Bitmap compressBitmap(Bitmap original) {
        int maxWidth = 100;
        int maxHeight = 100;

        int width = original.getWidth();
        int height = original.getHeight();

        float scale = Math.min(
                ((float) maxWidth / width),
                ((float) maxHeight / height)
        );

        if (scale < 1.0f) {
            int newWidth = Math.round(width * scale);
            int newHeight = Math.round(height * scale);
            return Bitmap.createScaledBitmap(original, newWidth, newHeight, true);
        }

        return original;
    }

    private void loadCapturedImage() {
        if (imageUri != null) {
            try {
                currentBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                imageView.setImageBitmap(currentBitmap);
            } catch (Exception e) {
                Toast.makeText(this, "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }
    }

    private void displayAndClassifyImage() throws FileNotFoundException {
        Bitmap bitmap = BitmapFactory.decodeStream(getContentResolver().openInputStream(imageUri));
        new Thread(() -> {
            try {
                runOnUiThread(() -> tagsEditText.setText("Loading... "));
                Vision vision = new Vision.Builder(
                        AndroidHttp.newCompatibleTransport(),
                        GsonFactory.getDefaultInstance(),
                        null
                ).setVisionRequestInitializer(new VisionRequestInitializer(API_KEY)).build();

                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);

                Image image = new Image();
                image.encodeContent(stream.toByteArray());

                Feature feature = new Feature();
                feature.setType("LABEL_DETECTION");
                feature.setMaxResults(3);

                AnnotateImageRequest request = new AnnotateImageRequest();
                request.setImage(image);
                request.setFeatures(List.of(feature));

                BatchAnnotateImagesRequest batch = new BatchAnnotateImagesRequest();
                batch.setRequests(List.of(request));

                BatchAnnotateImagesResponse response = vision.images().annotate(batch).execute();

                List<EntityAnnotation> labels = response.getResponses().get(0).getLabelAnnotations();

                String result = "";
                for (int i = 0; i < labels.size(); i++) {
                    result += labels.get(i).getDescription() + ", ";
                }

                String finalResult = result;
                runOnUiThread(() -> tagsEditText.setText(finalResult));

            } catch (Exception e) {
                runOnUiThread(() -> tagsEditText.setText("Error: " + e.getMessage()));
            }
        }).start();
    }
}