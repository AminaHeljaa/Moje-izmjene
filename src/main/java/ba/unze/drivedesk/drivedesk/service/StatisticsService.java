package ba.unze.drivedesk.drivedesk.service;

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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class StatisticsService {

    private static final Locale BS_LOCALE = Locale.forLanguageTag("bs-BA");

    public enum TimePeriod {
        THIS_MONTH("Ovaj mjesec"),
        LAST_3_MONTHS("Zadnja 3 mjeseca"),
        THIS_YEAR("Ova godina"),
        ALL_TIME("Sve vrijeme");

        private final String label;

        TimePeriod(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public record MonthlyRevenuePoint(
            YearMonth month,
            String label,
            BigDecimal amount,
            int paymentCount
    ) {
    }

    public record ExamTypePassStat(
            ExamType examType,
            String label,
            int passedCount,
            int failedCount,
            int totalEvaluated,
            double passRatePercent
    ) {
    }

    public record InstructorPerformance(
            int instructorId,
            String fullName,
            String initials,
            int activeCandidates,
            int totalCandidates,
            int completedLessons,
            int passedExams,
            int evaluatedExams,
            double passRatePercent
    ) {
    }

    public record FinancialSummary(
            BigDecimal totalContractedTuition,
            BigDecimal totalCollected,
            BigDecimal remainingDebt,
            double collectionPercent,
            BigDecimal cashAmount,
            int cashCount,
            BigDecimal bankAmount,
            int bankCount,
            BigDecimal cardAmount,
            int cardCount
    ) {
    }

    public record StatisticsSnapshot(
            BigDecimal totalRevenue,
            BigDecimal previousPeriodRevenue,
            Double revenueTrendPercent,
            int paymentsInPeriodCount,
            int activeCandidatesCount,
            int totalCandidatesCount,
            int completedCandidatesCount,
            int completedLessonsCount,
            int theoryLessonsCount,
            int practicalLessonsCount,
            double examPassRatePercent,
            int passedExamsCount,
            int evaluatedExamsCount,
            List<MonthlyRevenuePoint> monthlyRevenue,
            List<ExamTypePassStat> examTypeStats,
            List<InstructorPerformance> instructorPerformances,
            FinancialSummary financialSummary
    ) {
    }

    public StatisticsSnapshot calculate(List<Candidate> allCandidates,
                                          List<Instructor> allInstructors,
                                          List<Lesson> allLessons,
                                          List<Payment> allPayments,
                                          List<Exam> allExams,
                                          TimePeriod period,
                                          Integer scopedInstructorId,
                                          LocalDate referenceDate) {
        LocalDate today = referenceDate == null ? LocalDate.now() : referenceDate;
        TimePeriod safePeriod = period == null ? TimePeriod.ALL_TIME : period;

        List<Candidate> scopedCandidates = (allCandidates == null ? List.<Candidate>of() : allCandidates)
                .stream()
                .filter(c -> scopedInstructorId == null || c.getInstructorId() == scopedInstructorId)
                .toList();

        Set<Integer> allowedCandidateIds = scopedCandidates.stream()
                .map(Candidate::getCandidateId)
                .collect(Collectors.toSet());

        List<Instructor> scopedInstructors = (allInstructors == null ? List.<Instructor>of() : allInstructors)
                .stream()
                .filter(i -> scopedInstructorId == null || i.getInstructorId() == scopedInstructorId)
                .toList();

        List<Lesson> scopedLessons = (allLessons == null ? List.<Lesson>of() : allLessons)
                .stream()
                .filter(l -> scopedInstructorId == null || l.getInstructorId() == scopedInstructorId
                        || allowedCandidateIds.contains(l.getCandidateId()))
                .toList();

        List<Payment> scopedPayments = (allPayments == null ? List.<Payment>of() : allPayments)
                .stream()
                .filter(p -> scopedInstructorId == null || allowedCandidateIds.contains(p.getCandidateId()))
                .toList();

        List<Exam> scopedExams = (allExams == null ? List.<Exam>of() : allExams)
                .stream()
                .filter(e -> scopedInstructorId == null || e.getInstructorId() == scopedInstructorId
                        || allowedCandidateIds.contains(e.getCandidateId()))
                .toList();

        DateRange currentRange = resolveRange(safePeriod, today);
        DateRange previousRange = resolvePreviousRange(safePeriod, currentRange);

        List<Payment> periodPayments = scopedPayments.stream()
                .filter(p -> isWithinRange(p.getPaymentDate(), currentRange))
                .toList();
        BigDecimal totalRevenue = periodPayments.stream()
                .map(Payment::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal previousRevenue = BigDecimal.ZERO;
        Double revenueTrend = null;
        if (previousRange != null) {
            previousRevenue = scopedPayments.stream()
                    .filter(p -> isWithinRange(p.getPaymentDate(), previousRange))
                    .map(Payment::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (previousRevenue.compareTo(BigDecimal.ZERO) > 0) {
                revenueTrend = totalRevenue.subtract(previousRevenue)
                        .divide(previousRevenue, 4, RoundingMode.HALF_UP)
                        .doubleValue() * 100.0;
            } else if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
                revenueTrend = 100.0;
            } else {
                revenueTrend = 0.0;
            }
        }

        int activeCandidates = 0;
        int completedCandidates = 0;
        for (Candidate c : scopedCandidates) {
            if (c.getTrainingStatus() == TrainingStatus.ACTIVE) {
                activeCandidates++;
            } else if (c.getTrainingStatus() == TrainingStatus.COMPLETED) {
                completedCandidates++;
            }
        }

        List<Lesson> periodCompletedLessons = scopedLessons.stream()
                .filter(l -> l.getLessonStatus() == LessonStatus.COMPLETED)
                .filter(l -> isWithinRange(l.getLessonDate(), currentRange))
                .toList();
        int theoryLessons = 0;
        int practicalLessons = 0;
        for (Lesson lesson : periodCompletedLessons) {
            if (lesson.getLessonType() == LessonType.THEORY) {
                theoryLessons++;
            } else if (lesson.getLessonType() == LessonType.PRACTICAL) {
                practicalLessons++;
            }
        }

        List<Exam> periodExams = scopedExams.stream()
                .filter(e -> isWithinRange(e.getExamDate(), currentRange))
                .toList();

        int passedExams = 0;
        int failedExams = 0;
        for (Exam exam : periodExams) {
            if (exam.getStatus() == ExamStatus.PASSED) {
                passedExams++;
            } else if (exam.getStatus() == ExamStatus.FAILED) {
                failedExams++;
            }
        }
        int evaluatedExams = passedExams + failedExams;
        double passRate = evaluatedExams > 0 ? (passedExams * 100.0) / evaluatedExams : 0.0;

        List<MonthlyRevenuePoint> monthlyRevenue = buildMonthlyRevenue(scopedPayments, safePeriod, today);
        List<ExamTypePassStat> examTypeStats = buildExamTypeStats(periodExams);
        List<InstructorPerformance> instructorPerformances = buildInstructorPerformances(
                scopedInstructors, scopedCandidates, periodCompletedLessons, periodExams
        );
        FinancialSummary financialSummary = buildFinancialSummary(scopedCandidates, scopedPayments, periodPayments);

        return new StatisticsSnapshot(
                totalRevenue,
                previousRevenue,
                revenueTrend,
                periodPayments.size(),
                activeCandidates,
                scopedCandidates.size(),
                completedCandidates,
                periodCompletedLessons.size(),
                theoryLessons,
                practicalLessons,
                passRate,
                passedExams,
                evaluatedExams,
                monthlyRevenue,
                examTypeStats,
                instructorPerformances,
                financialSummary
        );
    }

    private record DateRange(LocalDate start, LocalDate end) {
    }

    private DateRange resolveRange(TimePeriod period, LocalDate today) {
        return switch (period) {
            case THIS_MONTH -> new DateRange(today.withDayOfMonth(1), today);
            case LAST_3_MONTHS -> new DateRange(today.minusMonths(2).withDayOfMonth(1), today);
            case THIS_YEAR -> new DateRange(today.withDayOfYear(1), today);
            case ALL_TIME -> null;
        };
    }

    private DateRange resolvePreviousRange(TimePeriod period, DateRange current) {
        if (current == null || period == TimePeriod.ALL_TIME) {
            return null;
        }
        return switch (period) {
            case THIS_MONTH -> {
                LocalDate prevStart = current.start().minusMonths(1);
                LocalDate prevEnd = prevStart.withDayOfMonth(
                        Math.min(current.end().getDayOfMonth(), prevStart.lengthOfMonth()));
                yield new DateRange(prevStart, prevEnd);
            }
            case LAST_3_MONTHS -> {
                LocalDate prevStart = current.start().minusMonths(3);
                LocalDate prevEnd = current.start().minusDays(1);
                yield new DateRange(prevStart, prevEnd);
            }
            case THIS_YEAR -> {
                long days = ChronoUnit.DAYS.between(current.start(), current.end());
                LocalDate prevStart = current.start().minusYears(1);
                yield new DateRange(prevStart, prevStart.plusDays(days));
            }
            case ALL_TIME -> null;
        };
    }

    private boolean isWithinRange(LocalDateTime dateTime, DateRange range) {
        if (range == null) {
            return true;
        }
        if (dateTime == null) {
            return false;
        }
        LocalDate date = dateTime.toLocalDate();
        return !date.isBefore(range.start()) && !date.isAfter(range.end());
    }

    private List<MonthlyRevenuePoint> buildMonthlyRevenue(List<Payment> allScopedPayments,
                                                          TimePeriod period,
                                                          LocalDate today) {
        Map<YearMonth, List<Payment>> byMonth = new HashMap<>();
        for (Payment p : allScopedPayments) {
            if (p.getPaymentDate() != null) {
                YearMonth ym = YearMonth.from(p.getPaymentDate());
                byMonth.computeIfAbsent(ym, ignored -> new ArrayList<>()).add(p);
            }
        }

        YearMonth endMonth = YearMonth.from(today);
        YearMonth startMonth;
        if (period == TimePeriod.THIS_MONTH) {
            startMonth = endMonth.minusMonths(5);
        } else if (period == TimePeriod.LAST_3_MONTHS) {
            startMonth = endMonth.minusMonths(2);
        } else if (period == TimePeriod.THIS_YEAR) {
            startMonth = YearMonth.of(today.getYear(), 1);
        } else {
            YearMonth earliestData = byMonth.keySet().stream().min(YearMonth::compareTo).orElse(endMonth.minusMonths(5));
            YearMonth sixMonthsBack = endMonth.minusMonths(5);
            startMonth = earliestData.isAfter(sixMonthsBack) ? sixMonthsBack : earliestData;
            if (ChronoUnit.MONTHS.between(startMonth, endMonth) > 11) {
                startMonth = endMonth.minusMonths(11);
            }
        }

        List<MonthlyRevenuePoint> points = new ArrayList<>();
        YearMonth cursor = startMonth;
        while (!cursor.isAfter(endMonth)) {
            List<Payment> monthPayments = byMonth.getOrDefault(cursor, List.of());
            BigDecimal sum = monthPayments.stream()
                    .map(Payment::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            points.add(new MonthlyRevenuePoint(
                    cursor,
                    formatMonthShort(cursor),
                    sum,
                    monthPayments.size()
            ));
            cursor = cursor.plusMonths(1);
        }
        return points;
    }

    private List<ExamTypePassStat> buildExamTypeStats(List<Exam> periodExams) {
        List<ExamTypePassStat> stats = new ArrayList<>();
        for (ExamType type : ExamType.values()) {
            int passed = 0;
            int failed = 0;
            for (Exam exam : periodExams) {
                if (exam.getExamType() == type) {
                    if (exam.getStatus() == ExamStatus.PASSED) {
                        passed++;
                    } else if (exam.getStatus() == ExamStatus.FAILED) {
                        failed++;
                    }
                }
            }
            int evaluated = passed + failed;
            double rate = evaluated > 0 ? (passed * 100.0) / evaluated : 0.0;
            stats.add(new ExamTypePassStat(type, type.getBadgeLabel(), passed, failed, evaluated, rate));
        }
        return stats;
    }

    private List<InstructorPerformance> buildInstructorPerformances(List<Instructor> instructors,
                                                                      List<Candidate> candidates,
                                                                      List<Lesson> completedLessons,
                                                                      List<Exam> periodExams) {
        Map<Integer, List<Candidate>> candidatesByInstructor = candidates.stream()
                .collect(Collectors.groupingBy(Candidate::getInstructorId));
        Map<Integer, Long> lessonsByInstructor = completedLessons.stream()
                .collect(Collectors.groupingBy(Lesson::getInstructorId, Collectors.counting()));

        Map<Integer, Integer> candidateInstructorMap = new HashMap<>();
        for (Candidate c : candidates) {
            candidateInstructorMap.put(c.getCandidateId(), c.getInstructorId());
        }

        Map<Integer, int[]> examCountsByInstructor = new HashMap<>();
        for (Exam exam : periodExams) {
            int instId = exam.getInstructorId() > 0
                    ? exam.getInstructorId()
                    : candidateInstructorMap.getOrDefault(exam.getCandidateId(), 0);
            if (instId <= 0) {
                continue;
            }
            int[] counts = examCountsByInstructor.computeIfAbsent(instId, ignored -> new int[2]);
            if (exam.getStatus() == ExamStatus.PASSED) {
                counts[0]++;
                counts[1]++;
            } else if (exam.getStatus() == ExamStatus.FAILED) {
                counts[1]++;
            }
        }

        List<InstructorPerformance> list = new ArrayList<>();
        for (Instructor inst : instructors) {
            List<Candidate> instCandidates = candidatesByInstructor.getOrDefault(inst.getInstructorId(), List.of());
            int active = (int) instCandidates.stream()
                    .filter(c -> c.getTrainingStatus() == TrainingStatus.ACTIVE)
                    .count();
            int completedLessonCount = lessonsByInstructor.getOrDefault(inst.getInstructorId(), 0L).intValue();
            int[] examCounts = examCountsByInstructor.getOrDefault(inst.getInstructorId(), new int[2]);
            double rate = examCounts[1] > 0 ? (examCounts[0] * 100.0) / examCounts[1] : 0.0;

            String fullName = inst.getFirstName() + " " + inst.getLastName();
            String initials = buildInitials(inst.getFirstName(), inst.getLastName());

            list.add(new InstructorPerformance(
                    inst.getInstructorId(),
                    fullName,
                    initials,
                    active,
                    instCandidates.size(),
                    completedLessonCount,
                    examCounts[0],
                    examCounts[1],
                    rate
            ));
        }

        list.sort(Comparator
                .comparingDouble(InstructorPerformance::passRatePercent).reversed()
                .thenComparingInt(InstructorPerformance::completedLessons).reversed()
                .thenComparing(InstructorPerformance::fullName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    private FinancialSummary buildFinancialSummary(List<Candidate> scopedCandidates,
                                                   List<Payment> allScopedPayments,
                                                   List<Payment> periodPayments) {
        BigDecimal totalContracted = scopedCandidates.stream()
                .map(Candidate::getTotalPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCollectedAllTime = allScopedPayments.stream()
                .map(Payment::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remaining = totalContracted.subtract(totalCollectedAllTime);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }
        double collectionPct = totalContracted.compareTo(BigDecimal.ZERO) > 0
                ? Math.min(100.0, totalCollectedAllTime.divide(totalContracted, 4, RoundingMode.HALF_UP).doubleValue() * 100.0)
                : (totalCollectedAllTime.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0);

        BigDecimal cash = BigDecimal.ZERO;
        int cashCount = 0;
        BigDecimal bank = BigDecimal.ZERO;
        int bankCount = 0;
        BigDecimal card = BigDecimal.ZERO;
        int cardCount = 0;

        for (Payment p : periodPayments) {
            BigDecimal amt = p.getAmount() == null ? BigDecimal.ZERO : p.getAmount();
            String desc = p.getDescription() == null ? "" : p.getDescription().trim();
            if (desc.startsWith("[Žiralno]")) {
                bank = bank.add(amt);
                bankCount++;
            } else if (desc.startsWith("[Kartica]")) {
                card = card.add(amt);
                cardCount++;
            } else {
                cash = cash.add(amt);
                cashCount++;
            }
        }

        return new FinancialSummary(
                totalContracted,
                totalCollectedAllTime,
                remaining,
                collectionPct,
                cash,
                cashCount,
                bank,
                bankCount,
                card,
                cardCount
        );
    }

    private String formatMonthShort(YearMonth ym) {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "Maj", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dec"};
        return months[ym.getMonthValue() - 1] + " '" + String.format("%02d", ym.getYear() % 100);
    }

    private String buildInitials(String firstName, String lastName) {
        String f = firstName == null || firstName.isBlank() ? "?" : firstName.trim().substring(0, 1);
        String l = lastName == null || lastName.isBlank() ? "" : lastName.trim().substring(0, 1);
        return (f + l).toUpperCase(BS_LOCALE);
    }
}
