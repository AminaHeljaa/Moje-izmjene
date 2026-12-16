package ba.unze.drivedesk.drivedesk.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Exam {

    private int examId;
    private int candidateId;
    private String candidateName;
    private String candidateJmbg;
    private int instructorId;
    private String instructorName;
    private int categoryId;
    private String categoryCode;
    private ExamType examType;
    private LocalDateTime examDate;
    private ExamStatus status;
    private BigDecimal score;
    private int attemptNumber = 1;
    private String notes;

    public Exam() {
    }

    public Exam(int examId,
                int candidateId,
                int categoryId,
                ExamType examType,
                LocalDateTime examDate,
                ExamStatus status,
                BigDecimal score) {
        this.examId = examId;
        this.candidateId = candidateId;
        this.categoryId = categoryId;
        this.examType = examType;
        this.examDate = examDate;
        this.status = status;
        this.score = score;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getCandidateJmbg() {
        return candidateJmbg;
    }

    public void setCandidateJmbg(String candidateJmbg) {
        this.candidateJmbg = candidateJmbg;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(int instructorId) {
        this.instructorId = instructorId;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public ExamType getExamType() {
        return examType;
    }

    public void setExamType(ExamType examType) {
        this.examType = examType;
    }

    public LocalDateTime getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDateTime examDate) {
        this.examDate = examDate;
    }

    public ExamStatus getStatus() {
        return status;
    }

    public void setStatus(ExamStatus status) {
        this.status = status;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(int attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
