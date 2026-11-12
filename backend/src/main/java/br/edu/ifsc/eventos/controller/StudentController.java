package br.edu.ifsc.eventos.controller;

import br.edu.ifsc.eventos.domain.ContentType;
import br.edu.ifsc.eventos.domain.Enrollment;
import br.edu.ifsc.eventos.domain.Student;
import br.edu.ifsc.eventos.repository.EnrollmentRepository;
import br.edu.ifsc.eventos.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRepository repo;
    private final EnrollmentRepository enrollments;
    public StudentController(StudentRepository repo, EnrollmentRepository enrollments){this.repo=repo;this.enrollments=enrollments;}
    @PostMapping public Student create(@Valid @RequestBody Student s){
        if(repo.findByEmailIgnoreCase(s.getEmail()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"E-mail já cadastrado");
        return repo.save(s);
    }
    @GetMapping public List<Student> list(){return repo.findAll();}
    @GetMapping("/{id}") public Student get(@PathVariable Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Aluno não encontrado"));}
    @GetMapping("/ranking") public List<Map<String,Object>> ranking(){
        return repo.findAll().stream().map(s -> {
            long completedCourses = enrollments.findByStudentIdOrderByEnrolledAtDesc(s.getId()).stream()
                .filter(Enrollment::isCompleted)
                .filter(e -> e.getContent().getType() == ContentType.COURSE).count();
            return Map.<String,Object>of("studentId",s.getId(),"name",s.getName(),"completedCourses",completedCourses);
        }).sorted(Comparator.<Map<String,Object>>comparingLong(m -> ((Number)m.get("completedCourses")).longValue())
            .reversed().thenComparing(m -> (String)m.get("name"))).toList();
    }
}
