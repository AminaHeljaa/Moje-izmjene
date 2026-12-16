package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Exam;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ExamDAO {

    record CategoryOption(int categoryId, String categoryCode, String categoryName) {
        @Override
        public String toString() {
            return categoryCode + " — " + categoryName;
        }
    }

    List<Exam> findAll();

    Optional<Exam> findById(int examId);

    List<Exam> findByCandidateId(int candidateId);

    List<Exam> findByInstructorId(int instructorId);

    int insert(Exam exam);

    boolean update(Exam exam);

    boolean deleteById(int examId);

    List<CategoryOption> findAllCategories();

    Map<Integer, List<CategoryOption>> findCandidateCategories();
}
