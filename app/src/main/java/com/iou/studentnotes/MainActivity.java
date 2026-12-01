package com.iou.studentnotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Main/Input screen.
 * The user enters a student name, course, note title and description,
 * then taps Save Note. The note is validated, saved, and the
 * Display screen (NotesActivity) is opened.
 */
public class MainActivity extends AppCompatActivity {

    // Keys used to pass the saved note to the display screen
    public static final String EXTRA_STUDENT = "extra_student";
    public static final String EXTRA_COURSE = "extra_course";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_DESCRIPTION = "extra_description";

    private TextInputLayout layoutStudent, layoutCourse, layoutTitle, layoutDescription;
    private TextInputEditText inputStudent, inputCourse, inputTitle, inputDescription;
    private NoteStorage storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        storage = new NoteStorage(this);

        // Link the views from the layout
        layoutStudent = findViewById(R.id.layoutStudent);
        layoutCourse = findViewById(R.id.layoutCourse);
        layoutTitle = findViewById(R.id.layoutTitle);
        layoutDescription = findViewById(R.id.layoutDescription);

        inputStudent = findViewById(R.id.inputStudent);
        inputCourse = findViewById(R.id.inputCourse);
        inputTitle = findViewById(R.id.inputTitle);
        inputDescription = findViewById(R.id.inputDescription);

        MaterialButton btnSave = findViewById(R.id.btnSave);
        MaterialButton btnView = findViewById(R.id.btnViewNotes);

        btnSave.setOnClickListener(v -> saveNote());

        // Lets the user open the list without saving a new note
        btnView.setOnClickListener(v ->
                startActivity(new Intent(this, NotesActivity.class)));
    }

    /** Validates the form, saves the note and opens the display screen. */
    private void saveNote() {
        String student = textOf(inputStudent);
        String course = textOf(inputCourse);
        String title = textOf(inputTitle);
        String description = textOf(inputDescription);

        // Every field is required; show an error under each empty field
        boolean valid = true;
        valid &= requireField(layoutStudent, student, R.string.error_student);
        valid &= requireField(layoutCourse, course, R.string.error_course);
        valid &= requireField(layoutTitle, title, R.string.error_title);
        valid &= requireField(layoutDescription, description, R.string.error_description);
        if (!valid) {
            return;
        }

        Note note = new Note(student, course, title, description, System.currentTimeMillis());
        if (!storage.add(note)) {
            layoutDescription.setError(getString(R.string.error_save_failed));
            return;
        }

        // Open the display screen and pass the saved note's details
        Intent intent = new Intent(this, NotesActivity.class);
        intent.putExtra(EXTRA_STUDENT, student);
        intent.putExtra(EXTRA_COURSE, course);
        intent.putExtra(EXTRA_TITLE, title);
        intent.putExtra(EXTRA_DESCRIPTION, description);
        startActivity(intent);

        // Clear the note fields for the next entry, but keep the student name
        inputCourse.setText("");
        inputTitle.setText("");
        inputDescription.setText("");
    }

    /** Shows an error if the value is empty, clears it otherwise. */
    private boolean requireField(TextInputLayout layout, String value, int errorRes) {
        if (TextUtils.isEmpty(value)) {
            layout.setError(getString(errorRes));
            return false;
        }
        layout.setError(null);
        return true;
    }

    private static String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
