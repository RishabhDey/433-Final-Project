package com.example.asmt_3;

import android.graphics.Bitmap;

public class ImageAttrs {
    public Bitmap bitmap;
    public String datetime;
    public String tags;

    public ImageAttrs(Bitmap bitmap, String datetime, String tags) {
        this.bitmap = bitmap;
        this.datetime = datetime;
        this.tags = tags;
    }
}
