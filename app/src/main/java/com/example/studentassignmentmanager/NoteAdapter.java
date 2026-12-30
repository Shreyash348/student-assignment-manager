package com.example.studentassignmentmanager;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> notes;
    private OnNoteClickListener listener;

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
    }

    public NoteAdapter(List<Note> notes, OnNoteClickListener listener) {
        this.notes = notes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.note_item, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.bind(note, listener);
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
        notifyDataSetChanged();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTitle, textViewCategory, textViewContent, textViewTimestamp;
        ImageView imageViewPreview, iconVoice, iconFile;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textViewTitle);
            textViewCategory = itemView.findViewById(R.id.textViewCategory);
            textViewContent = itemView.findViewById(R.id.textViewContent);
            textViewTimestamp = itemView.findViewById(R.id.textViewTimestamp);
            imageViewPreview = itemView.findViewById(R.id.imageViewPreview);
            iconVoice = itemView.findViewById(R.id.iconVoice);
            iconFile = itemView.findViewById(R.id.iconFile);
        }

        public void bind(final Note note, final OnNoteClickListener listener) {
            textViewTitle.setText(note.getTitle());
            textViewCategory.setText(note.getCategory());
            textViewContent.setText(note.getContent());
            textViewTimestamp.setText(note.getTimestamp());

            if (note.getImagePath() != null && !note.getImagePath().isEmpty()) {
                imageViewPreview.setVisibility(View.VISIBLE);
                try {
                    Glide.with(itemView.getContext())
                            .load(Uri.parse(note.getImagePath()))
                            .centerCrop()
                            .into(imageViewPreview);
                } catch (Exception e) {
                    imageViewPreview.setVisibility(View.GONE);
                }
            } else {
                imageViewPreview.setVisibility(View.GONE);
            }

            if (note.getVoicePath() != null && !note.getVoicePath().isEmpty()) {
                iconVoice.setVisibility(View.VISIBLE);
            } else {
                iconVoice.setVisibility(View.GONE);
            }

            if (note.getFilePath() != null && !note.getFilePath().isEmpty()) {
                iconFile.setVisibility(View.VISIBLE);
            } else {
                iconFile.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onNoteClick(note));
        }
    }
}
