package com.example.asmt_3;

import android.graphics.Bitmap;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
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

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SketchTaggerActivity extends AppCompatActivity implements SensorEventListener{

    private static final String API_KEY = "AIzaSyBeI3mrUic82JmHd0zBG4UoGJnT_wi2TFw";

    private ListView imagesListView;
    private ImageAdapter imageAdapter;

    private MyDrawingArea drawingArea;

    private SensorManager sensorManager;
    private Sensor accelerator;

    private long prevShake = 0;
    private long currShake = 0;

    private EditText tagsEditText, searchEditText;

    private DB db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.sketch_tagger);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        imagesListView = findViewById(R.id.imagesListView);
        drawingArea = findViewById(R.id.cusview);

        tagsEditText = findViewById(R.id.tagsEditText);
        searchEditText = findViewById(R.id.searchEditText);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        db = new DB(this);

        if(sensorManager != null){
            accelerator = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        displayImageAttr(db.noTags());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerator != null) {
            sensorManager.registerListener(this, accelerator, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            System.out.println("No accelerometer available");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    public void onClickSave(View view) {
        System.out.println("Button clicked!");

        MyDrawingArea mcas = findViewById(R.id.cusview);
        Bitmap b = mcas.getBitmap();
        String tags = tagsEditText.getText().toString().trim();
        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        boolean success = db.insertImage(b, dateTime, tags, "sketch");

        tagsEditText.setText("");
        displayImageAttr(db.noTags());
    }

    public void onClickClear(View view){
        if (drawingArea != null) {
            drawingArea.clear();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if(event.sensor.getType() == Sensor.TYPE_ACCELEROMETER){
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            float acceleration = (float) Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH;
            if(Math.abs(acceleration) > 20){
                currShake = System.currentTimeMillis();
                if(currShake - prevShake > 1000){
                    prevShake = currShake;
                    onShake();
                }
            }
        }
    }

    private void onShake(){
        drawingArea.ballAnimation();
    }

    private void displayImageAttr(List<ImageAttrs> images) {
        imageAdapter = new ImageAdapter(this, images);
        imagesListView.setAdapter(imageAdapter);
    }

    public void onClickFind(View view) {
        String tag = searchEditText.getText().toString();

        System.out.println(tag);
        List<ImageAttrs> images;

        if (tag.isEmpty()) {
            images = db.noTags();
        } else {
            images = db.ImagesWithTags(tag);
        }

        displayImageAttr(images);
    }

    public void onClickTags(View view) throws FileNotFoundException {
        displayAndClassifyImage();
    }

    private void displayAndClassifyImage() throws FileNotFoundException {
        MyDrawingArea mcas = findViewById(R.id.cusview);
        Bitmap bitmap = mcas.getBitmap();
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