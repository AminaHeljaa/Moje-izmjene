package ba.unze.drivedesk.drivedesk.service;

import ba.unze.drivedesk.drivedesk.dao.ExamDAO;
import ba.unze.drivedesk.drivedesk.dao.MySQLExamDAO;
import ba.unze.drivedesk.drivedesk.model.Exam;
import ba.unze.drivedesk.drivedesk.model.ExamStatus;
import ba.unze.drivedesk.drivedesk.model.ExamType;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ExamService {

    private static final Locale BS_LOCALE = Locale.forLanguageTag("bs-BA");

    public record ExamSummary(
            int totalExams,
            int passedCount,
            int failedCount,
            int scheduledCount,
            int postponedCount,
            double passRatePercent,
            int upcomingNext7DaysCount,
            int theoryCount,
            int firstAidCount,
            int practicalCount
    ) {
    }

    private final ExamDAO examDAO;

    public ExamService() {
        this(new MySQLExamDAO());
    }

    public ExamService(ExamDAO examDAO) {
        this.examDAO = Objects.requireNonNull(examDAO, "ExamDAO je obavezan.");
    }

    public List<Exam> findAll() {
        return examDAO.findAll();
    }

    public List<Exam> findByInstructorId(int instructorId) {
        return examDAO.findByInstructorId(instructorId);
    }

    public int createExam(Exam exam) {
        return examDAO.insert(exam);
    }

    public boolean updateExam(Exam exam) {
        return examDAO.update(exam);
    }

    public boolean deleteExam(int examId) {
        return examDAO.deleteById(examId);
    }

    public List<ExamDAO.CategoryOption> findAllCategories() {
        return examDAO.findAllCategories();
    }

    public Map<Integer, List<ExamDAO.CategoryOption>> findCandidateCategories() {
        return examDAO.findCandidateCategories();
    }

    public List<Exam> filterExams(List<Exam> exams,
                                  String searchQuery,
                                  ExamType typeFilter,
                                  ExamStatus statusFilter,
                                  Integer instructorId,
                                  LocalDate fromDate,
                                  LocalDate toDate) {
        if (exams == null || exams.isEmpty()) {
            return List.of();
        }
        String query = searchQuery == null ? "" : searchQuery.trim().toLowerCase(BS_LOCALE);

        return exams.stream()
                .filter(exam -> {
                    if (query.isEmpty()) {
                        return true;
                    }
                    return containsIgnoreCase(exam.getCandidateName(), query)
                            || containsIgnoreCase(exam.getCandidateJmbg(), query)
                            || containsIgnoreCase(exam.getCategoryCode(), query)
                            || containsIgnoreCase(exam.getNotes(), query);
                })
                .filter(exam -> typeFilter == null || exam.getExamType() == typeFilter)
                .filter(exam -> statusFilter == null || exam.getStatus() == statusFilter)
                .filter(exam -> instructorId == null || exam.getInstructorId() == instructorId)
                .filter(exam -> fromDate == null || (exam.getExamDate() != null
                        && !exam.getExamDate().toLocalDate().isBefore(fromDate)))
                .filter(exam -> toDate == null || (exam.getExamDate() != null
                        && !exam.getExamDate().toLocalDate().isAfter(toDate)))
                .toList();
    }

    public ExamSummary computeSummary(List<Exam> exams) {
        return computeSummary(exams, LocalDate.now());
    }

    public ExamSummary computeSummary(List<Exam> exams, LocalDate referenceDate) {
        if (exams == null || exams.isEmpty()) {
            return new ExamSummary(0, 0, 0, 0, 0, 0.0, 0, 0, 0, 0);
        }
        LocalDate today = referenceDate == null ? LocalDate.now() : referenceDate;
        LocalDate next7Days = today.plusDays(7);

        int total = exams.size();
        int passed = 0;
        int failed = 0;
        int scheduled = 0;
        int postponed = 0;
        int upcoming7Days = 0;
        int theory = 0;
        int firstAid = 0;
        int practical = 0;

        for (Exam exam : exams) {
            if (exam.getStatus() == ExamStatus.PASSED) {
                passed++;
            } else if (exam.getStatus() == ExamStatus.FAILED) {
                failed++;
            } else if (exam.getStatus() == ExamStatus.POSTPONED) {
                postponed++;
            } else {
                scheduled++;
                if (exam.getExamDate() != null) {
                    LocalDate examDay = exam.getExamDate().toLocalDate();
                    if (!examDay.isBefore(today) && !examDay.isAfter(next7Days)) {
                        upcoming7Days++;
                    }
                }
            }

            if (exam.getExamType() == ExamType.THEORY) {
                theory++;
            } else if (exam.getExamType() == ExamType.FIRST_AID) {
                firstAid++;
            } else if (exam.getExamType() == ExamType.PRACTICAL) {
                practical++;
            }
        }

        int evaluated = passed + failed;
        double passRate = evaluated > 0 ? (passed * 100.0) / evaluated : 0.0;

        return new ExamSummary(
                total,
                passed,
                failed,
                scheduled,
                postponed,
                passRate,
                upcoming7Days,
                theory,
                firstAid,
                practical
        );
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(BS_LOCALE).contains(query);
    }
}
