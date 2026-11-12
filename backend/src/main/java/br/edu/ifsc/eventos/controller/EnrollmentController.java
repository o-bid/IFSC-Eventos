package br.edu.ifsc.eventos.controller;

import br.edu.ifsc.eventos.domain.*;
import br.edu.ifsc.eventos.repository.*;
import br.edu.ifsc.eventos.service.EnrollmentService;
import br.edu.ifsc.eventos.service.CertificateService;
import br.edu.ifsc.eventos.service.QrCodeService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class EnrollmentController {
    private final EnrollmentRepository enrollments; private final StudentRepository students;
    private final TaskRepository tasks; private final EnrollmentService enrollmentService;
    private final QrCodeService qr; private final CertificateService certificates; private final AppUserRepository users;
    public EnrollmentController(EnrollmentRepository e,StudentRepository s,ContentRepository c,TaskRepository t,
      EnrollmentService es,QrCodeService qr,CertificateService cs,AppUserRepository users){
        enrollments=e;students=s;tasks=t;enrollmentService=es;this.qr=qr;certificates=cs;this.users=users;
    }
    @PostMapping("/enrollments") @ResponseStatus(HttpStatus.CREATED)
    public Enrollment enroll(@RequestBody Map<String,Long> body, Authentication auth){
        AppUser user=currentUser(auth);
        Long studentId=studentFor(user).getId();
        return enrollmentService.enroll(studentId,required(body,"contentId"));
    }
    @GetMapping("/students/{studentId}/enrollments")
    public List<Enrollment> listEnrollments(@PathVariable Long studentId, Authentication auth){
        authorizeStudent(studentId,auth); return enrollments.findByStudentIdOrderByEnrolledAtDesc(studentId);
    }
    @PostMapping("/check-in/{token}") @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
    public Enrollment checkIn(@PathVariable String token){return enrollmentService.checkIn(token);}
    @GetMapping(value="/enrollments/{id}/qr", produces=MediaType.IMAGE_PNG_VALUE)
    public byte[] qr(@PathVariable Long id, Authentication auth){
        Enrollment e=enrollmentService.get(id); authorizeStudent(e.getStudent().getId(),auth);
        return qr.generate(e.getCheckInToken());
    }
    @GetMapping(value="/enrollments/{id}/certificate", produces=MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> certificate(@PathVariable Long id, Authentication auth){
        Enrollment e=enrollmentService.get(id); authorizeStudent(e.getStudent().getId(),auth);
        if(e.getCheckedInAt()==null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Certificado disponível após presença confirmada.");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=certificado-ifsc-eventos-"+id+".pdf")
            .contentType(MediaType.APPLICATION_PDF).body(certificates.generate(e));
    }
    @GetMapping("/students/{studentId}/tasks") public List<StudentTask> tasks(@PathVariable Long studentId, Authentication auth){
        authorizeStudent(studentId,auth); return tasks.findByStudentIdOrderByCreatedAtDesc(studentId);
    }
    @PostMapping("/tasks") public StudentTask addTask(@Valid @RequestBody Map<String,String> body, Authentication auth){
        Student student=studentFor(currentUser(auth));
        String title=body.getOrDefault("title","").trim();
        if(title.isBlank()||title.length()>180)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Título obrigatório (até 180 caracteres)");
        return tasks.save(new StudentTask(student,title,body.getOrDefault("notes","")));
    }
    @PatchMapping("/tasks/{id}/complete") public StudentTask completeTask(@PathVariable Long id, Authentication auth){
        StudentTask t=tasks.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Tarefa não encontrada"));
        authorizeStudent(t.getStudent().getId(),auth); t.setCompleted(true);t.setCompletedAt(java.time.LocalDateTime.now());return tasks.save(t);
    }
    @GetMapping("/students/{studentId}/summary") public Map<String,Object> summary(@PathVariable Long studentId, Authentication auth){
        authorizeStudent(studentId,auth);
        Student s=students.findById(studentId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Aluno não encontrado"));
        List<Enrollment> es=enrollments.findByStudentIdOrderByEnrolledAtDesc(studentId);
        long courses=es.stream().filter(e->e.isCompleted()&&e.getContent().getType()==ContentType.COURSE).count();
        long completedTasks=tasks.findByStudentIdOrderByCreatedAtDesc(studentId).stream().filter(StudentTask::isCompleted).count();
        return Map.of("studentId",s.getId(),"name",s.getName(),"completedCourses",courses,"completedTasks",completedTasks,"points",courses*100+completedTasks*10);
    }
    private AppUser currentUser(Authentication auth){
        if(auth==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Autenticação obrigatória");
        return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private Student studentFor(AppUser user){
        return students.findByEmailIgnoreCase(user.getEmail()).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Cadastro de estudante não vinculado"));
    }
    private void authorizeStudent(Long id, Authentication auth){
        AppUser u=currentUser(auth);
        if(!u.getRole().name().equals("ADMIN")&&!u.getRole().name().equals("ORGANIZER")&&
          !studentFor(u).getId().equals(id))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Acesso negado");
    }
    private Long required(Map<String,Long> map,String key){Long v=map.get(key);if(v==null||v<1)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,key+" obrigatório");return v;}
}
