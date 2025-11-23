package com.example.asmt_3;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class CommentBoardImageListAdapter extends ArrayAdapter<ImageAttrs> {
    private int selectedPosition = -1;
    private OnImageSelectedListener listener;

    public interface OnImageSelectedListener {
        void onImageSelected(int position, ImageAttrs image);
    }

    public CommentBoardImageListAdapter(Context context, List<ImageAttrs> images, OnImageSelectedListener listener) {
        super(context, 0, images);
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageAttrs image = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.image_selection_list_item, parent, false);
        }

        CheckBox checkbox = convertView.findViewById(R.id.imageCheckbox);
        ImageView thumbnail = convertView.findViewById(R.id.imageThumbnail);
        TextView tags = convertView.findViewById(R.id.imageTags);
        TextView datetime = convertView.findViewById(R.id.imageDatetime);

        // Set data
        thumbnail.setImageBitmap(image.bitmap);
        tags.setText("Tags: " + image.tags);
        datetime.setText(image.datetime);

        checkbox.setChecked(position == selectedPosition);

        checkbox.setOnClickListener(v -> {
            if (position == selectedPosition) {
                selectedPosition = -1;
                listener.onImageSelected(-1, null);
            } else {
                selectedPosition = position;
                listener.onImageSelected(position, image);
            }
            notifyDataSetChanged();
        });

        return convertView;
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public ImageAttrs getSelectedImage() {
        if (selectedPosition >= 0 && selectedPosition < getCount()) {
            return getItem(selectedPosition);
        }
        return null;
    }
}