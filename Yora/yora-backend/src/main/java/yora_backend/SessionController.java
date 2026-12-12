
package yora_backend;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(
    origins = "http://127.0.0.1:5500",
    allowCredentials = "true"
)
public class SessionController {

    private final StudentRepository studentRepository;

    public SessionController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentStudent(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Please login first."));
        }

        Optional<Student> student =
            studentRepository.findById(studentId);

        if (student.isEmpty()) {
            session.invalidate();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Student account not found."));
        }

        Student studentData = student.get();

        return ResponseEntity.ok(Map.of(
            "studentId", studentData.getId(),
            "fullName", studentData.getFullName(),
            "email", studentData.getEmail()
        ));
    }
}
