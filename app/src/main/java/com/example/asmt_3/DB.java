package com.example.asmt_3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

public class DB extends SQLiteOpenHelper {

    private static final String DB_FILE = "DrawingImage.db";
    private static final int VERSION = 2;  // CHANGED: Increment version
    private final String NAME = "images";
    private final String ID = "image_id";
    private final String IMAGE = "image";
    private final String DATETIME = "datetime";
    private final String TAGS = "tags";
    private final String TYPE = "type";  // NEW: photo or sketch

    private static byte[] bitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    private static Bitmap byteArrayToBitmap(byte[] byteArray) {
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }

    public DB(Context context) {
        super(context, DB_FILE, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + NAME + " (" +
                ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                IMAGE + " BLOB, " +
                DATETIME + " TEXT, " +
                TAGS + " TEXT, " +
                TYPE + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + NAME);
        onCreate(db);
    }


    public boolean insertImage(Bitmap bitmap, String datetime, String tags, String type){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(IMAGE, bitmapToByteArray(bitmap));
        values.put(DATETIME, datetime);
        values.put(TAGS, tags);
        values.put(TYPE, type);  // "photo" or "sketch"

        long result = db.insert(NAME, null, values);
        return result != -1;
    }

    public List<ImageAttrs> noTags() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<ImageAttrs> images = new ArrayList<>();
        String query = "SELECT * FROM " + NAME + " ORDER BY " + DATETIME + " DESC";

        try (Cursor cursor = db.rawQuery(query, null)) {
            int imageIndex = cursor.getColumnIndex(IMAGE);
            int datetimeIndex = cursor.getColumnIndex(DATETIME);
            int tagsIndex = cursor.getColumnIndex(TAGS);

            while (cursor.moveToNext()) {
                byte[] imageBytes = cursor.getBlob(imageIndex);
                String datetime = cursor.getString(datetimeIndex);
                String tags = cursor.getString(tagsIndex);

                images.add(new ImageAttrs(byteArrayToBitmap(imageBytes), datetime, tags));
            }
        }

        return images;
    }

    public List<ImageAttrs> ImagesWithTags(String tag) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<ImageAttrs> images = new ArrayList<>();
        String query = "SELECT " + IMAGE + ", " + DATETIME + ", " + TAGS +
                " FROM " + NAME +
                " WHERE " + TAGS + " LIKE ?" +
                " ORDER BY " + DATETIME + " DESC";

        try (Cursor cursor = db.rawQuery(query, new String[]{"%" + tag + "%"})) {
            int imageIndex = cursor.getColumnIndex(IMAGE);
            int datetimeIndex = cursor.getColumnIndex(DATETIME);
            int tagsIndex = cursor.getColumnIndex(TAGS);

            while (cursor.moveToNext()) {
                byte[] imageBytes = cursor.getBlob(imageIndex);
                String datetime = cursor.getString(datetimeIndex);
                String tags = cursor.getString(tagsIndex);

                images.add(new ImageAttrs(byteArrayToBitmap(imageBytes), datetime, tags));
            }
        }

        return images;
    }

    public List<ImageAttrs> getImagesWithFilter(String searchTag, boolean includePhotos, boolean includeSketches) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<ImageAttrs> images = new ArrayList<>();

        StringBuilder query = new StringBuilder("SELECT " + IMAGE + ", " + DATETIME + ", " + TAGS + " FROM " + NAME + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (searchTag != null && !searchTag.isEmpty()) {
            query.append(" AND " + TAGS + " LIKE ?");
            args.add("%" + searchTag + "%");
        }

        // Add type filter
        if (includePhotos && !includeSketches) {
            query.append(" AND " + TYPE + " = ?");
            args.add("photo");
        } else if (!includePhotos && includeSketches) {
            query.append(" AND " + TYPE + " = ?");
            args.add("sketch");
        }
        query.append(" ORDER BY " + DATETIME + " DESC");

        try (Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]))) {
            int imageIndex = cursor.getColumnIndex(IMAGE);
            int datetimeIndex = cursor.getColumnIndex(DATETIME);
            int tagsIndex = cursor.getColumnIndex(TAGS);

            while (cursor.moveToNext()) {
                byte[] imageBytes = cursor.getBlob(imageIndex);
                String datetime = cursor.getString(datetimeIndex);
                String tags = cursor.getString(tagsIndex);

                images.add(new ImageAttrs(byteArrayToBitmap(imageBytes), datetime, tags));
            }
        }

        return images;
    }
}