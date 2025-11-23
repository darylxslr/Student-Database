package com.lacorte.studentdatabase;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {

    private ImageView profileImage;
    private EditText editName;
    private Spinner spinnerCourse;
    private Button btnSave;
    private Button btnCancel;

    private DatabaseHelper databaseHelper;
    private String selectedImagePath = "";
    private boolean isEditing = false;
    private int studentId = -1;

    private final String[] courses = {"BSCS", "BSED", "BSCpE", "BSME", "BSNAME"};

    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    private static final int PERMISSION_REQUEST_CAMERA = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        initViews();
        initDatabase();
        setupSpinner();
        setupImagePicker();
        setupButtons();
        loadIntentData();
    }

    private void initViews() {
        profileImage = findViewById(R.id.profile_image);
        editName = findViewById(R.id.edit_name);
        spinnerCourse = findViewById(R.id.spinner_course);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
    }

    private void initDatabase() {
        databaseHelper = new DatabaseHelper(this);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, courses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(adapter);
    }

    private void setupImagePicker() {
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        if (imageBitmap != null) {
                            profileImage.setImageBitmap(imageBitmap);
                            saveImageToInternalStorage(imageBitmap);
                        }
                    }
                }
            }
        );

        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        profileImage.setImageURI(selectedImageUri);
                        try {
                            copyImageToInternalStorage(selectedImageUri);
                        } catch (Exception e) {
                            e.printStackTrace();
                            selectedImagePath = selectedImageUri.toString();
                        }
                    }
                }
            }
        );

        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required to take photos",
                                  Toast.LENGTH_SHORT).show();
                }
            }
        );

        profileImage.setOnClickListener(v -> showImagePickerDialog());
    }

    private void showImagePickerDialog() {
        String[] options = {"Take Photo", "Choose from Gallery"};

        new AlertDialog.Builder(this)
                .setTitle("Select Image")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            checkCameraPermissionAndOpen();
                            break;
                        case 1:
                            openGallery();
                            break;
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            cameraLauncher.launch(cameraIntent);
        } else {
            Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_GET_CONTENT);
        galleryIntent.setType("image/*");
        galleryIntent.addCategory(Intent.CATEGORY_OPENABLE);
        galleryLauncher.launch(galleryIntent);
    }

    private void saveImageToInternalStorage(Bitmap bitmap) {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                    .format(new Date());
            String fileName = "student_" + timeStamp + ".jpg";

            File directory = new File(getFilesDir(), "student_images");
            if (!directory.exists()) {
                directory.mkdirs();
            }

            File imageFile = new File(directory, fileName);
            FileOutputStream fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            selectedImagePath = imageFile.getAbsolutePath();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyImageToInternalStorage(Uri imageUri) throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String fileName = "student_" + timeStamp + ".jpg";

        File directory = new File(getFilesDir(), "student_images");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        File imageFile = new File(directory, fileName);

        try (InputStream inputStream = getContentResolver().openInputStream(imageUri);
             FileOutputStream outputStream = new FileOutputStream(imageFile)) {

            if (inputStream != null) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
                selectedImagePath = imageFile.getAbsolutePath();
            }
        }
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveStudent());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadIntentData() {
        Intent intent = getIntent();
        isEditing = intent.getBooleanExtra("is_editing", false);

        if (isEditing) {
            studentId = intent.getIntExtra("student_id", -1);
            String name = intent.getStringExtra("student_name");
            String course = intent.getStringExtra("student_course");
            String imagePath = intent.getStringExtra("student_image_path");

            if (name != null) {
                editName.setText(name);
            }

            if (course != null) {
                    for (int i = 0; i < courses.length; i++) {
                    if (courses[i].equals(course)) {
                        spinnerCourse.setSelection(i);
                        break;
                    }
                }
            }

            if (imagePath != null && !imagePath.isEmpty()) {
                selectedImagePath = imagePath;
                    File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    Uri imageUri = Uri.fromFile(imageFile);
                    profileImage.setImageURI(imageUri);
                }
            }
        }
    }

    private void saveStudent() {
        String name = editName.getText().toString().trim();
        String course = spinnerCourse.getSelectedItem().toString();

        if (name.isEmpty()) {
            editName.setError("Name is required");
            editName.requestFocus();
            Toast.makeText(this, "Please enter student name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (course.isEmpty()) {
            Toast.makeText(this, "Please select a course", Toast.LENGTH_SHORT).show();
            return;
        }

        Student student = new Student();
        student.setName(name);
        student.setCourse(course);
        student.setImagePath(selectedImagePath);

        if (isEditing) {
            student.setId(studentId);
            student.setPosition(0);

            int result = databaseHelper.updateStudent(student);
            if (result > 0) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("action", "update");
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(this, "Failed to update student", Toast.LENGTH_SHORT).show();
            }
        } else {
            int position = databaseHelper.getStudentCount();
            student.setPosition(position);

            long result = databaseHelper.insertStudent(student);
            if (result != -1) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("action", "add");
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required to take photos",
                              Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}