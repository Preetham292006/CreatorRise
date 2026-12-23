package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "lessons")
public class LessonEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "course_id")
    private long courseId;

    @ColumnInfo(name = "module_title")
    private String moduleTitle;

    @ColumnInfo(name = "lesson_order")
    private int lessonOrder;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "duration_minutes")
    private int durationMinutes;

    @ColumnInfo(name = "overview")
    private String overview;

    @ColumnInfo(name = "step_by_step")
    private String stepByStep;

    @ColumnInfo(name = "practical_example")
    private String practicalExample;

    @ColumnInfo(name = "common_mistakes")
    private String commonMistakes;

    @ColumnInfo(name = "tutorial_url")
    private String tutorialUrl;

    @ColumnInfo(name = "practical_assignment")
    private String practicalAssignment;

    @ColumnInfo(name = "quiz_question")
    private String quizQuestion;

    @ColumnInfo(name = "quiz_options")
    private String quizOptions; // Comma or pipe separated: "Option A|Option B|Option C|Option D"

    @ColumnInfo(name = "correct_option_index")
    private int correctOptionIndex;

    @ColumnInfo(name = "quiz_explanation")
    private String quizExplanation;

    public LessonEntity(long courseId, String moduleTitle, int lessonOrder, @NonNull String title,
                        int durationMinutes, String overview, String stepByStep,
                        String practicalExample, String commonMistakes, String tutorialUrl,
                        String practicalAssignment, String quizQuestion, String quizOptions,
                        int correctOptionIndex, String quizExplanation) {
        this.courseId = courseId;
        this.moduleTitle = moduleTitle;
        this.lessonOrder = lessonOrder;
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.overview = overview;
        this.stepByStep = stepByStep;
        this.practicalExample = practicalExample;
        this.commonMistakes = commonMistakes;
        this.tutorialUrl = tutorialUrl;
        this.practicalAssignment = practicalAssignment;
        this.quizQuestion = quizQuestion;
        this.quizOptions = quizOptions;
        this.correctOptionIndex = correctOptionIndex;
        this.quizExplanation = quizExplanation;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCourseId() { return courseId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }

    public String getModuleTitle() { return moduleTitle; }
    public void setModuleTitle(String moduleTitle) { this.moduleTitle = moduleTitle; }

    public int getLessonOrder() { return lessonOrder; }
    public void setLessonOrder(int lessonOrder) { this.lessonOrder = lessonOrder; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public String getStepByStep() { return stepByStep; }
    public void setStepByStep(String stepByStep) { this.stepByStep = stepByStep; }

    public String getPracticalExample() { return practicalExample; }
    public void setPracticalExample(String practicalExample) { this.practicalExample = practicalExample; }

    public String getCommonMistakes() { return commonMistakes; }
    public void setCommonMistakes(String commonMistakes) { this.commonMistakes = commonMistakes; }

    public String getTutorialUrl() { return tutorialUrl; }
    public void setTutorialUrl(String tutorialUrl) { this.tutorialUrl = tutorialUrl; }

    public String getPracticalAssignment() { return practicalAssignment; }
    public void setPracticalAssignment(String practicalAssignment) { this.practicalAssignment = practicalAssignment; }

    public String getQuizQuestion() { return quizQuestion; }
    public void setQuizQuestion(String quizQuestion) { this.quizQuestion = quizQuestion; }

    public String getQuizOptions() { return quizOptions; }
    public void setQuizOptions(String quizOptions) { this.quizOptions = quizOptions; }

    public int getCorrectOptionIndex() { return correctOptionIndex; }
    public void setCorrectOptionIndex(int correctOptionIndex) { this.correctOptionIndex = correctOptionIndex; }

    public String getQuizExplanation() { return quizExplanation; }
    public void setQuizExplanation(String quizExplanation) { this.quizExplanation = quizExplanation; }
}
