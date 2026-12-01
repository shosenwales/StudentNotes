package com.iou.studentnotes;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads notes using SharedPreferences.
 * Notes are kept as a JSON array, so they stay on the device
 * after the app is closed and opened again.
 */
public class NoteStorage {

    private static final String PREFS_NAME = "student_notes";
    private static final String KEY_NOTES = "notes";

    private final SharedPreferences prefs;

    public NoteStorage(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Returns all saved notes, newest first. */
    public List<Note> getAll() {
        List<Note> notes = new ArrayList<>();
        String raw = prefs.getString(KEY_NOTES, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                notes.add(Note.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            // Stored data is unreadable; start with an empty list instead of crashing.
            notes.clear();
        }
        return notes;
    }

    /** Adds a note to the top of the list and saves the list. Returns true on success. */
    public boolean add(Note note) {
        List<Note> notes = getAll();
        notes.add(0, note); // newest note first
        return saveAll(notes);
    }

    /** Removes the note at the given position and saves the list. */
    public boolean delete(int position) {
        List<Note> notes = getAll();
        if (position < 0 || position >= notes.size()) {
            return false;
        }
        notes.remove(position);
        return saveAll(notes);
    }

    private boolean saveAll(List<Note> notes) {
        JSONArray array = new JSONArray();
        try {
            for (Note n : notes) {
                array.put(n.toJson());
            }
        } catch (JSONException e) {
            return false;
        }
        return prefs.edit().putString(KEY_NOTES, array.toString()).commit();
    }
}
