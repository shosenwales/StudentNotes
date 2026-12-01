package com.iou.studentnotes;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Model class for a single student note.
 * Each note stores who wrote it, the course it belongs to, a title,
 * a description and the time it was saved.
 */
public class Note {

    private final String studentName;
    private final String courseName;
    private final String title;
    private final String description;
    private final long savedAt; // milliseconds since epoch

    public Note(String studentName, String courseName, String title,
                String description, long savedAt) {
        this.studentName = studentName;
        this.courseName = courseName;
        this.title = title;
        this.description = description;
        this.savedAt = savedAt;
    }

    public String getStudentName() { return studentName; }
    public String getCourseName()  { return courseName; }
    public String getTitle()       { return title; }
    public String getDescription() { return description; }
    public long getSavedAt()       { return savedAt; }

    /** Converts the note to JSON so it can be stored in SharedPreferences. */
    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("studentName", studentName);
        obj.put("courseName", courseName);
        obj.put("title", title);
        obj.put("description", description);
        obj.put("savedAt", savedAt);
        return obj;
    }

    /** Rebuilds a note from its stored JSON form. */
    public static Note fromJson(JSONObject obj) {
        return new Note(
                obj.optString("studentName"),
                obj.optString("courseName"),
                obj.optString("title"),
                obj.optString("description"),
                obj.optLong("savedAt"));
    }
}
