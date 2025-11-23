package com.lacorte.studentdatabase;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.ImageButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements StudentAdapter.OnStudentClickListener {

    private EditText searchEditText;
    private RecyclerView studentsRecyclerView;
    private ImageButton fabAddStudent;

    private StudentAdapter studentAdapter;
    private DatabaseHelper databaseHelper;
    private List<Student> allStudents;
    private List<Student> filteredStudents;

    private static final int REQUEST_ADD_STUDENT = 1;
    private static final int REQUEST_EDIT_STUDENT = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        initDatabase();
        setupRecyclerView();
        setupSearchFunctionality();
        setupFloatingActionButton();
        loadStudents();
    }

    private void initViews() {
        searchEditText = findViewById(R.id.search_edit_text);
        studentsRecyclerView = findViewById(R.id.students_recycler_view);
        fabAddStudent = findViewById(R.id.fab_add_student);
    }

    private void initDatabase() {
        databaseHelper = new DatabaseHelper(this);
        allStudents = new ArrayList<>();
        filteredStudents = new ArrayList<>();
    }

    private void setupRecyclerView() {
        studentAdapter = new StudentAdapter(this, filteredStudents);
        studentAdapter.setOnStudentClickListener(this);

        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentsRecyclerView.setAdapter(studentAdapter);

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT
        ) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder,
                                  RecyclerView.ViewHolder target) {
                int fromPosition = viewHolder.getAdapterPosition();
                int toPosition = target.getAdapterPosition();

                studentAdapter.moveStudent(fromPosition, toPosition);
                updateStudentPositions();
                return true;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Student student = studentAdapter.getStudentAt(position);
                showDeleteConfirmationDialog(student, position);
            }
        });

        itemTouchHelper.attachToRecyclerView(studentsRecyclerView);
    }

    private void setupSearchFunctionality() {
        searchEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    performSearch();
                    return true;
                }
                return false;
            }
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                performSearch();
            }
        });
    }

    private void performSearch() {
        String searchQuery = searchEditText.getText().toString().trim();

        if (searchQuery.isEmpty()) {
            filteredStudents.clear();
            filteredStudents.addAll(allStudents);
        } else {
            filteredStudents.clear();
            List<Student> searchResults = databaseHelper.searchStudents(searchQuery);
            filteredStudents.addAll(searchResults);
        }

        studentAdapter.notifyDataSetChanged();
    }

    private void setupFloatingActionButton() {
        fabAddStudent.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            startActivityForResult(intent, REQUEST_ADD_STUDENT);
        });
    }

    private void loadStudents() {
        allStudents.clear();
        allStudents.addAll(databaseHelper.getAllStudents());

        filteredStudents.clear();
        filteredStudents.addAll(allStudents);

        studentAdapter.notifyDataSetChanged();
    }

    private void updateStudentPositions() {
        List<Student> currentList = studentAdapter.getStudentList();
        for (int i = 0; i < currentList.size(); i++) {
            Student student = currentList.get(i);
            student.setPosition(i);
            databaseHelper.updateStudent(student);
        }
    }

    private void showDeleteConfirmationDialog(Student student, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + student.getName() + "?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    int result = databaseHelper.deleteStudent(student);
                    if (result > 0) {
                        studentAdapter.removeStudent(position);
                        allStudents.remove(student);
                        Toast.makeText(this, "Student deleted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to delete student", Toast.LENGTH_SHORT).show();
                        studentAdapter.notifyItemChanged(position);
                    }
                })
                .setNegativeButton("CANCEL", (dialog, which) -> {
                    studentAdapter.notifyItemChanged(position);
                })
                .setOnCancelListener(dialog -> {
                    studentAdapter.notifyItemChanged(position);
                })
                .show();
    }


    @Override
    public void onEditStudent(Student student) {
        Intent intent = new Intent(MainActivity.this, MainActivity2.class);
        intent.putExtra("student_id", student.getId());
        intent.putExtra("student_name", student.getName());
        intent.putExtra("student_course", student.getCourse());
        intent.putExtra("student_image_path", student.getImagePath());
        intent.putExtra("is_editing", true);
        startActivityForResult(intent, REQUEST_EDIT_STUDENT);
    }

    @Override
    public void onDeleteStudent(Student student, int position) {
        showDeleteConfirmationDialog(student, position);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQUEST_ADD_STUDENT) {
                loadStudents();
                Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_EDIT_STUDENT) {
                loadStudents();
                Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}