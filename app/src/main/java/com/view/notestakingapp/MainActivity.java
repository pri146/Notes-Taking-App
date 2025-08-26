package com.view.notestakingapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText noteInput;
    Button btnSave;
    ListView notesList;

    ArrayList<String> notes;
    ArrayAdapter<String> adapter;

    DatabaseReference databaseNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        noteInput = findViewById(R.id.note_input);
        btnSave = findViewById(R.id.btn_save);
        notesList = findViewById(R.id.notes_list);

        // Initialize Firebase
        databaseNotes = FirebaseDatabase.getInstance().getReference("notes");

        notes = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, notes);
        notesList.setAdapter(adapter);

        // Save button click
        btnSave.setOnClickListener(v -> {
            String noteText = noteInput.getText().toString().trim();
            if(!noteText.isEmpty()) {
                String id = databaseNotes.push().getKey();
                databaseNotes.child(id).setValue(noteText);
                noteInput.setText("");
                Toast.makeText(MainActivity.this, "Note saved!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Enter a note first", Toast.LENGTH_SHORT).show();
            }
        });

        // Read notes from Firebase
        databaseNotes.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                notes.clear();
                for(DataSnapshot dataSnapshot : snapshot.getChildren()){
                    String note = dataSnapshot.getValue(String.class);
                    notes.add(note);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load notes", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
