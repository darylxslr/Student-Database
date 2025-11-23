package com.lacorte.studentdatabase;

public class Student {

    private int id;
    private String name;
    private String course;
    private String imagePath;
    private int position;

    public Student() {
    }

    public Student(String name, String course, String imagePath, int position) {
        this.name = name;
        this.course = course;
        this.imagePath = imagePath;
        this.position = position;
    }

    public Student(int id, String name, String course, String imagePath, int position) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.imagePath = imagePath;
        this.position = position;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               course != null && !course.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", course='" + course + '\'' +
                ", imagePath='" + imagePath + '\'' +
                ", position=" + position +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Student student = (Student) obj;
        return id == student.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}