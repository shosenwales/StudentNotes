package com.iou.studentnotes;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

/**
 * Display screen.
 * Shows a success message and the details of the note that was just saved,
 * followed by a list of all saved notes. A long press on a list item
 * offers to delete that note.
 */
public class NotesActivity extends AppCompatActivity {

    private NoteStorage storage;
    private NoteAdapter adapter;
    private TextView txtCount, txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        storage = new NoteStorage(this);

        MaterialCardView cardSaved = findViewById(R.id.cardSaved);
        TextView txtMessage = findViewById(R.id.txtMessage);
        txtCount = findViewById(R.id.txtCount);
        txtEmpty = findViewById(R.id.txtEmpty);
        ListView listNotes = findViewById(R.id.listNotes);
        MaterialButton btnAddAnother = findViewById(R.id.btnAddAnother);

        // If we arrived here after saving, show the message and the saved note
        String title = getIntent().getStringExtra(MainActivity.EXTRA_TITLE);
        if (title != null) {
            Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
            txtMessage.setVisibility(View.VISIBLE);
            cardSaved.setVisibility(View.VISIBLE);

            ((TextView) findViewById(R.id.savedStudent)).setText(
                    getIntent().getStringExtra(MainActivity.EXTRA_STUDENT));
            ((TextView) findViewById(R.id.savedCourse)).setText(
                    getIntent().getStringExtra(MainActivity.EXTRA_COURSE));
            ((TextView) findViewById(R.id.savedTitle)).setText(title);
            ((TextView) findViewById(R.id.savedDescription)).setText(
                    getIntent().getStringExtra(MainActivity.EXTRA_DESCRIPTION));
        } else {
            txtMessage.setVisibility(View.GONE);
            cardSaved.setVisibility(View.GONE);
        }

        // Fill the list with every saved note
        adapter = new NoteAdapter(this, storage.getAll());
        listNotes.setAdapter(adapter);
        listNotes.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(position);
            return true;
        });
        updateCounts();

        // Go back to the input screen to write another note
        btnAddAnother.setOnClickListener(v -> finish());
    }

    /** Asks for confirmation before deleting a note. */
    private void confirmDelete(int position) {
        Note note = adapter.getItem(position);
        if (note == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, note.getTitle()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    if (storage.delete(position)) {
                        refreshList();
                        Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void refreshList() {
        List<Note> notes = storage.getAll();
        adapter.clear();
        adapter.addAll(notes);
        adapter.notifyDataSetChanged();
        updateCounts();
    }

    /** Updates the "Saved notes (n)" heading and the empty-list message. */
    private void updateCounts() {
        int count = adapter.getCount();
        txtCount.setText(getString(R.string.saved_notes_count, count));
        txtEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // the back arrow returns to the input screen
        return true;
    }
}
