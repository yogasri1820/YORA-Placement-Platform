
package yora_backend;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CodingQuestionRepository
        extends JpaRepository<CodingQuestion, Long> {

    List<CodingQuestion> findByDifficultyIgnoreCase(String difficulty);
}
