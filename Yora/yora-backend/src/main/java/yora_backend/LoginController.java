
package yora_backend;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(
    origins = "http://127.0.0.1:5500",
    allowCredentials = "true"
)
public class LoginController {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginController(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest sessionRequest) {

        if (request.getEmail() == null ||
            request.getPassword() == null) {

            return ResponseEntity.badRequest()
                .body(Map.of(
                    "message",
                    "Email and password are required."
                ));
        }

        String email = request.getEmail()
            .trim()
            .toLowerCase();

        var student = studentRepository.findByEmail(email);

        if (student.isEmpty() ||
            !passwordEncoder.matches(
                request.getPassword(),
                student.get().getPassword())) {

            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "message",
                    "Invalid email or password."
                ));
        }

        Student loggedInStudent = student.get();

        // Invalidate an existing session, if one exists
        HttpSession oldSession = sessionRequest.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Create a new session
        HttpSession newSession = sessionRequest.getSession(true);

        newSession.setAttribute(
            "studentId",
            loggedInStudent.getId()
        );

        LoginResponse response = new LoginResponse(
            "Login successful!",
            loggedInStudent.getId(),
            loggedInStudent.getFullName(),
            loggedInStudent.getEmail()
        );

        return ResponseEntity.ok(response);
    }
}
