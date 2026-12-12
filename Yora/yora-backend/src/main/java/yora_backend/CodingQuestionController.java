
package yora_backend;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coding/questions")
@CrossOrigin(
    origins = "http://127.0.0.1:5500",
    allowCredentials = "true"
)
public class CodingQuestionController {

    private final CodingQuestionRepository questionRepository;

    public CodingQuestionController(
            CodingQuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @GetMapping
    public List<CodingQuestion> getAllQuestions() {
        return questionRepository.findAll();
    }

    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<CodingQuestion>> getQuestionsByDifficulty(
            @PathVariable String difficulty) {

        if (!List.of("beginner", "intermediate", "advanced")
                .contains(difficulty.toLowerCase())) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                questionRepository.findByDifficultyIgnoreCase(difficulty)
        );
    }
}
