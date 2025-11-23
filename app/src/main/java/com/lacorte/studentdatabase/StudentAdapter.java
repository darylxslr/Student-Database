package com.lacorte.studentdatabase;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.util.Collections;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private Context context;
    private List<Student> studentList;
    private OnStudentClickListener onStudentClickListener;

    public interface OnStudentClickListener {
        void onEditStudent(Student student);
        void onDeleteStudent(Student student, int position);
    }

    public StudentAdapter(Context context, List<Student> studentList) {
        this.context = context;
        this.studentList = studentList;
    }

    public void setOnStudentClickListener(OnStudentClickListener listener) {
        this.onStudentClickListener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.student_item, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);

        holder.studentName.setText(student.getName());
        holder.studentCourse.setText(student.getCourse());

        loadProfileImage(holder.studentProfileImage, student.getImagePath());

        holder.menuButton.setOnClickListener(v -> showPopupMenu(v, student, position));
    }

    private void loadProfileImage(ImageView imageView, String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                if (imagePath.startsWith("content://") || imagePath.startsWith("file://")) {
                    Uri imageUri = Uri.parse(imagePath);
                    imageView.setImageURI(imageUri);
                } else {
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        Uri imageUri = Uri.fromFile(imageFile);
                        imageView.setImageURI(imageUri);
                    } else {
                        imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    private void showPopupMenu(View view, Student student, int position) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.getMenuInflater().inflate(R.menu.student_popup_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.action_edit) {
                    if (onStudentClickListener != null) {
                        onStudentClickListener.onEditStudent(student);
                    }
                    return true;
                } else if (item.getItemId() == R.id.action_delete) {
                    if (onStudentClickListener != null) {
                        onStudentClickListener.onDeleteStudent(student, position);
                    }
                    return true;
                }
                return false;
            }
        });

        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public void updateStudentList(List<Student> newStudentList) {
        this.studentList = newStudentList;
        notifyDataSetChanged();
    }

    public void removeStudent(int position) {
        if (position >= 0 && position < studentList.size()) {
            studentList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, studentList.size());
        }
    }

    public void addStudent(Student student) {
        studentList.add(student);
        notifyItemInserted(studentList.size() - 1);
    }

    public void updateStudent(int position, Student updatedStudent) {
        if (position >= 0 && position < studentList.size()) {
            studentList.set(position, updatedStudent);
            notifyItemChanged(position);
        }
    }

    public void moveStudent(int fromPosition, int toPosition) {
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(studentList, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(studentList, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }

    public Student getStudentAt(int position) {
        if (position >= 0 && position < studentList.size()) {
            return studentList.get(position);
        }
        return null;
    }

    public List<Student> getStudentList() {
        return studentList;
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        CardView profileImageCard;
        ImageView studentProfileImage;
        TextView studentName;
        TextView studentCourse;
        ImageButton menuButton;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);

            profileImageCard = itemView.findViewById(R.id.profile_image_card);
            studentProfileImage = itemView.findViewById(R.id.student_profile_image);
            studentName = itemView.findViewById(R.id.student_name);
            studentCourse = itemView.findViewById(R.id.student_course);
            menuButton = itemView.findViewById(R.id.menu_button);
        }
    }
}