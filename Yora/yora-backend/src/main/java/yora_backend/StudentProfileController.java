
package yora_backend;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/student/profile")
@CrossOrigin(
    origins = {
        "https://yogasri1820.github.io",
        "http://127.0.0.1:5500",
        "http://localhost:5500"
    },
    allowCredentials = "true"
)
public class StudentProfileController {

    private final StudentProfileRepository profileRepository;
    private final StudentRepository studentRepository;

    public StudentProfileController(
            StudentProfileRepository profileRepository,
            StudentRepository studentRepository) {

        this.profileRepository = profileRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ResponseEntity<?> getProfile(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Please login first."));
        }

        Optional<StudentProfile> profile =
            profileRepository.findByStudentId(studentId);

        if (profile.isEmpty()) {
            return ResponseEntity.ok(Map.of());
        }

        StudentProfile p = profile.get();

        return ResponseEntity.ok(Map.of(
            "college", safe(p.getCollege()),
            "course", safe(p.getCourse()),
            "graduationYear", safe(p.getGraduationYear()),
            "skills", safe(p.getSkills()),
            "phone", safe(p.getPhone()),
            "github", safe(p.getGithub()),
            "linkedin", safe(p.getLinkedin())
        ));
    }

    @PostMapping
    public ResponseEntity<?> saveProfile(
            @RequestBody StudentProfileRequest request,
            HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Please login first."));
        }

        var studentOptional = studentRepository.findById(studentId);

        if (studentOptional.isEmpty()) {
            session.invalidate();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Student account not found."));
        }

        StudentProfile profile = profileRepository
            .findByStudentId(studentId)
            .orElseGet(StudentProfile::new);

        profile.setStudent(studentOptional.get());
        profile.setCollege(request.getCollege());
        profile.setCourse(request.getCourse());
        profile.setGraduationYear(request.getGraduationYear());
        profile.setSkills(request.getSkills());
        profile.setPhone(request.getPhone());
        profile.setGithub(request.getGithub());
        profile.setLinkedin(request.getLinkedin());

        profileRepository.save(profile);

        return ResponseEntity.ok(
            Map.of("message", "Profile saved successfully!")
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
