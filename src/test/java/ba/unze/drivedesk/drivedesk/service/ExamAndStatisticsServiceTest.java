package ba.unze.drivedesk.drivedesk.service;

import ba.unze.drivedesk.drivedesk.dao.ExamDAO;
import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.Exam;
import ba.unze.drivedesk.drivedesk.model.ExamStatus;
import ba.unze.drivedesk.drivedesk.model.ExamType;
import ba.unze.drivedesk.drivedesk.model.Instructor;
import ba.unze.drivedesk.drivedesk.model.Lesson;
import ba.unze.drivedesk.drivedesk.model.LessonStatus;
import ba.unze.drivedesk.drivedesk.model.LessonType;
import ba.unze.drivedesk.drivedesk.model.Payment;
import ba.unze.drivedesk.drivedesk.model.TrainingStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ExamAndStatisticsServiceTest {

    private static final ExamDAO NO_OP_EXAM_DAO = new ExamDAO() {
        @Override public List<Exam> findAll() { return List.of(); }
        @Override public Optional<Exam> findById(int examId) { return Optional.empty(); }
        @Override public List<Exam> findByCandidateId(int candidateId) { return List.of(); }
        @Override public List<Exam> findByInstructorId(int instructorId) { return List.of(); }
        @Override public int insert(Exam exam) { return 1; }
        @Override public boolean update(Exam exam) { return true; }
        @Override public boolean deleteById(int examId) { return true; }
        @Override public List<CategoryOption> findAllCategories() { return List.of(); }
        @Override public Map<Integer, List<CategoryOption>> findCandidateCategories() { return Map.of(); }
    };

    private Exam makeExam(int id, int candidateId, String candidateName, int instructorId,
                          ExamType type, LocalDateTime date, ExamStatus status, String score) {
        Exam exam = new Exam(id, candidateId, 1, type, date, status, score == null ? null : new BigDecimal(score));
        exam.setCandidateName(candidateName);
        exam.setCandidateJmbg("101099815000" + candidateId);
        exam.setInstructorId(instructorId);
        exam.setCategoryCode("B");
        exam.setNotes("Napomena " + id);
        return exam;
    }

    @Test
    void examServiceComputesSummaryAndFiltersCorrectly() {
        ExamService service = new ExamService(NO_OP_EXAM_DAO);
        LocalDate refDate = LocalDate.of(2026, 12, 10);

        List<Exam> exams = List.of(
                makeExam(1, 10, "Haris Begić", 1, ExamType.THEORY, refDate.minusDays(5).atTime(9, 0), ExamStatus.PASSED, "95.00"),
                makeExam(2, 11, "Lejla Delić", 1, ExamType.FIRST_AID, refDate.minusDays(2).atTime(10, 0), ExamStatus.FAILED, "48.00"),
                makeExam(3, 12, "Tarik Musa", 2, ExamType.PRACTICAL, refDate.plusDays(3).atTime(11, 30), ExamStatus.SCHEDULED, null),
                makeExam(4, 13, "Selma Kadić", 2, ExamType.PRACTICAL, refDate.plusDays(12).atTime(13, 0), ExamStatus.POSTPONED, null)
        );

        ExamService.ExamSummary summary = service.computeSummary(exams, refDate);
        assertEquals(4, summary.totalExams());
        assertEquals(1, summary.passedCount());
        assertEquals(1, summary.failedCount());
        assertEquals(1, summary.scheduledCount());
        assertEquals(1, summary.postponedCount());
        assertEquals(50.0, summary.passRatePercent(), 0.01);
        assertEquals(1, summary.upcomingNext7DaysCount());
        assertEquals(1, summary.theoryCount());
        assertEquals(1, summary.firstAidCount());
        assertEquals(2, summary.practicalCount());

        List<Exam> filtered = service.filterExams(
                exams,
                "tarik",
                ExamType.PRACTICAL,
                ExamStatus.SCHEDULED,
                2,
                refDate,
                refDate.plusDays(7)
        );
        assertEquals(1, filtered.size());
        assertEquals(3, filtered.get(0).getExamId());
    }

    @Test
    void statisticsServiceCalculatesRoleScopedBentoMetrics() {
        StatisticsService stats = new StatisticsService();
        LocalDate refDate = LocalDate.of(2026, 12, 15);

        Instructor i1 = new Instructor(1, 101, "Adnan", "Babić", "061111111", "adnan@drivedesk.ba");
        Instructor i2 = new Instructor(2, 102, "Mirza", "Čolić", "061222222", "mirza@drivedesk.ba");

        Candidate c1 = new Candidate(10, 1, "Amra", "Hodžić", "0101000150001", LocalDate.of(2000, 1, 1),
                "Zenica", "061", "a@b.ba", TrainingStatus.ACTIVE, new BigDecimal("1200.00"), refDate.minusMonths(2).atStartOfDay());
        Candidate c2 = new Candidate(11, 2, "Dino", "Šahin", "0202000150002", LocalDate.of(2000, 2, 2),
                "Zenica", "062", "d@b.ba", TrainingStatus.COMPLETED, new BigDecimal("1000.00"), refDate.minusMonths(3).atStartOfDay());

        Lesson l1 = new Lesson(1, 10, 1, 1, refDate.minusDays(2).atTime(9, 0), LessonType.THEORY, LessonStatus.COMPLETED);
        Lesson l2 = new Lesson(2, 10, 1, 1, refDate.minusDays(1).atTime(10, 0), LessonType.PRACTICAL, LessonStatus.COMPLETED);
        Lesson l3 = new Lesson(3, 11, 2, 1, refDate.minusDays(1).atTime(12, 0), LessonType.PRACTICAL, LessonStatus.COMPLETED);

        Payment p1 = new Payment();
        p1.setPaymentId(1);
        p1.setCandidateId(10);
        p1.setAmount(new BigDecimal("600.00"));
        p1.setPaymentDate(refDate.minusDays(3).atTime(14, 0));
        p1.setDescription("[Gotovina] Prva rata");

        Payment p2 = new Payment();
        p2.setPaymentId(2);
        p2.setCandidateId(10);
        p2.setAmount(new BigDecimal("300.00"));
        p2.setPaymentDate(refDate.minusMonths(1).withDayOfMonth(5).atTime(11, 0));
        p2.setDescription("[Žiralno] Druga rata");

        Payment p3 = new Payment();
        p3.setPaymentId(3);
        p3.setCandidateId(11);
        p3.setAmount(new BigDecimal("1000.00"));
        p3.setPaymentDate(refDate.minusDays(2).atTime(15, 0));
        p3.setDescription("[Kartica] Kompletna uplata");

        Exam e1 = makeExam(1, 10, "Amra Hodžić", 1, ExamType.THEORY, refDate.minusDays(4).atTime(9, 0), ExamStatus.PASSED, "94.00");
        Exam e2 = makeExam(2, 11, "Dino Šahin", 2, ExamType.PRACTICAL, refDate.minusDays(1).atTime(10, 0), ExamStatus.FAILED, "55.00");

        StatisticsService.StatisticsSnapshot adminMonth = stats.calculate(
                List.of(c1, c2), List.of(i1, i2), List.of(l1, l2, l3),
                List.of(p1, p2, p3), List.of(e1, e2),
                StatisticsService.TimePeriod.THIS_MONTH, null, refDate
        );

        assertEquals(new BigDecimal("1600.00"), adminMonth.totalRevenue());
        assertEquals(new BigDecimal("300.00"), adminMonth.previousPeriodRevenue());
        assertNotNull(adminMonth.revenueTrendPercent());
        assertEquals(1, adminMonth.activeCandidatesCount());
        assertEquals(1, adminMonth.completedCandidatesCount());
        assertEquals(3, adminMonth.completedLessonsCount());
        assertEquals(50.0, adminMonth.examPassRatePercent(), 0.01);
        assertEquals(2, adminMonth.instructorPerformances().size());
        assertEquals(new BigDecimal("2200.00"), adminMonth.financialSummary().totalContractedTuition());
        assertEquals(new BigDecimal("1900.00"), adminMonth.financialSummary().totalCollected());
        assertEquals(new BigDecimal("300.00"), adminMonth.financialSummary().remainingDebt());

        StatisticsService.StatisticsSnapshot instructorScoped = stats.calculate(
                List.of(c1, c2), List.of(i1, i2), List.of(l1, l2, l3),
                List.of(p1, p2, p3), List.of(e1, e2),
                StatisticsService.TimePeriod.ALL_TIME, 1, refDate
        );

        assertEquals(new BigDecimal("900.00"), instructorScoped.totalRevenue());
        assertEquals(1, instructorScoped.totalCandidatesCount());
        assertEquals(2, instructorScoped.completedLessonsCount());
        assertEquals(100.0, instructorScoped.examPassRatePercent(), 0.01);
        assertEquals(1, instructorScoped.instructorPerformances().size());
    }
}
