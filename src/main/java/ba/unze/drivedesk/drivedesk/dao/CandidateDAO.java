
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Candidate;

import java.util.List;
import java.util.Optional;

public interface CandidateDAO {

    int insert(Candidate candidate);

    Optional<Candidate> findById(int candidateId);

    Optional<Candidate> findByJmbg(String jmbg);

    List<Candidate> findAll();

    boolean update(Candidate candidate);

    boolean deleteById(int candidateId);
}
