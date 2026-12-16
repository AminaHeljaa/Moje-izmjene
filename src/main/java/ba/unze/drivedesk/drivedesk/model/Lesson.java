
package ba.unze.drivedesk.drivedesk.model;

import java.time.LocalDateTime;

public class Lesson {

    private int lessonId;
    private int candidateId;
    private int instructorId;
    private int categoryId;
    private LocalDateTime lessonDate;
    private LessonType lessonType;
    private LessonStatus lessonStatus;

    public Lesson() {
    }

    public Lesson(int lessonId, int candidateId, int instructorId,
                  int categoryId, LocalDateTime lessonDate,
                  LessonType lessonType, LessonStatus lessonStatus) {
        this.lessonId = lessonId;
        this.candidateId = candidateId;
        this.instructorId = instructorId;
        this.categoryId = categoryId;
        this.lessonDate = lessonDate;
        this.lessonType = lessonType;
        this.lessonStatus = lessonStatus;
    }

    public int getLessonId() {
        return lessonId;
    }

    public void setLessonId(int lessonId) {
        this.lessonId = lessonId;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(int instructorId) {
        this.instructorId = instructorId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public LocalDateTime getLessonDate() {
        return lessonDate;
    }

    public void setLessonDate(LocalDateTime lessonDate) {
        this.lessonDate = lessonDate;
    }

    public LessonType getLessonType() {
        return lessonType;
    }

    public void setLessonType(LessonType lessonType) {
        this.lessonType = lessonType;
    }

    public LessonStatus getLessonStatus() {
        return lessonStatus;
    }

    public void setLessonStatus(LessonStatus lessonStatus) {
        this.lessonStatus = lessonStatus;
    }
}
