package com.example.asmt_3;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class ImageAdapter extends ArrayAdapter<ImageAttrs> {

    public ImageAdapter(Context context, List<ImageAttrs> images) {
        super(context, 0, images);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageAttrs imageAttr = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item, parent, false);
        }

        ImageView thumbnail = convertView.findViewById(R.id.thumbnail);
        TextView tagsText = convertView.findViewById(R.id.tags);
        TextView datetimeText = convertView.findViewById(R.id.datetime);

        thumbnail.setImageBitmap(imageAttr.bitmap);
        tagsText.setText("Tags: " + imageAttr.tags);
        datetimeText.setText(imageAttr.datetime);

        return convertView;
    }
}
