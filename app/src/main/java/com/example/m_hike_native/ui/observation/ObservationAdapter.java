package com.example.m_hike_native.ui.observation;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.m_hike_native.R;
import com.example.m_hike_native.data.db.DatabaseHelper;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder> {

    private Context context;
    private Cursor cursor;
    private OnObservationListener listener;

    public interface OnObservationListener {
        void onEditClick(long obsId);
        void onDeleteClick(long obsId);
    }

    public ObservationAdapter(Context context, Cursor cursor, OnObservationListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.listener = listener;
    }

    public static class ObservationViewHolder extends RecyclerView.ViewHolder {
        public TextView obsText, timeText, commentsText;
        public Button editButton, deleteButton;

        public ObservationViewHolder(@NonNull View itemView) {
            super(itemView);
            obsText = itemView.findViewById(R.id.obs_item_observation);
            timeText = itemView.findViewById(R.id.obs_item_time);
            commentsText = itemView.findViewById(R.id.obs_item_comments);
            editButton = itemView.findViewById(R.id.obs_item_edit_button);
            deleteButton = itemView.findViewById(R.id.obs_item_delete_button);
        }
    }

    @NonNull
    @Override
    public ObservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.observation_list_item, parent, false);
        return new ObservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObservationViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) {
            return;
        }

        long obsId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OBS_ID));
        String observation = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OBSERVATION));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OBS_TIME));
        String comments = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OBS_COMMENTS));

        holder.obsText.setText(observation);
        holder.timeText.setText("Time: " + time);

        if (comments != null && !comments.isEmpty()) {
            holder.commentsText.setText("Comments: " + comments);
            holder.commentsText.setVisibility(View.VISIBLE);
        } else {
            holder.commentsText.setVisibility(View.GONE);
        }

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onEditClick(obsId);
            }
        });

        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDeleteClick(obsId);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cursor.getCount();
    }

    public void swapCursor(Cursor newCursor) {
        if (cursor != null) {
            cursor.close();
        }
        cursor = newCursor;
        if (newCursor != null) {
            notifyDataSetChanged();
        }
    }
}