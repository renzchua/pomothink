package com.example.pomothink;

public class ExerciseModel {
    String name;
    String reps;
    String title;
    int gif;

    public ExerciseModel(String name, String reps, String title, int gif) {
        this.name = name;
        this.reps = reps;
        this.title = title;
        this.gif = gif;
    }

    public String getName() {
        return name;
    }

    public String getReps() {
        return reps;
    }

    public String getTitle() {
        return title;
    }

    public int getGif() {
        return gif;
    }
}

