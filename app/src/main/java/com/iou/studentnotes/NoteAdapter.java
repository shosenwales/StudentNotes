package com.iou.studentnotes;

import android.content.Context;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Adapter that shows each note in the list using the item_note layout.
 */
public class NoteAdapter extends ArrayAdapter<Note> {

    private final LayoutInflater inflater;

    public NoteAdapter(Context context, List<Note> notes) {
        // Copy the list so clear()/addAll() work safely
        super(context, 0, new ArrayList<>(notes));
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // Reuse a recycled row view when available, for smooth scrolling
        View row = convertView;
        if (row == null) {
            row = inflater.inflate(R.layout.item_note, parent, false);
        }

        Note note = getItem(position);
        if (note != null) {
            ((TextView) row.findViewById(R.id.itemTitle)).setText(note.getTitle());
            ((TextView) row.findViewById(R.id.itemCourse)).setText(note.getCourseName());
            ((TextView) row.findViewById(R.id.itemDescription)).setText(note.getDescription());

            String when = DateFormat.getMediumDateFormat(getContext()).format(new Date(note.getSavedAt()))
                    + " " + DateFormat.getTimeFormat(getContext()).format(new Date(note.getSavedAt()));
            ((TextView) row.findViewById(R.id.itemMeta)).setText(
                    getContext().getString(R.string.item_meta, note.getStudentName(), when));
        }
        return row;
    }
}
