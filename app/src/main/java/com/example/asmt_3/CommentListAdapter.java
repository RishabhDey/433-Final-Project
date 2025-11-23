package com.example.asmt_3;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class CommentListAdapter extends ArrayAdapter<CommentItem> {

    public CommentListAdapter(Context context, List<CommentItem> comments) {
        super(context, 0, comments);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        CommentItem comment = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.comment_list_item, parent, false);
        }

        ImageView friendThumbnail = convertView.findViewById(R.id.friendThumbnail);
        TextView friendName = convertView.findViewById(R.id.friendName);
        TextView commentDatetime = convertView.findViewById(R.id.commentDatetime);
        TextView commentText = convertView.findViewById(R.id.commentText);

        friendThumbnail.setImageResource(comment.photo);
        friendName.setText(comment.name);
        commentDatetime.setText(comment.datetime);
        commentText.setText(comment.comment);

        return convertView;
    }
}
