package br.edu.ifsc.eventos.controller;
import br.edu.ifsc.eventos.domain.*;import br.edu.ifsc.eventos.repository.*;
import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api/notifications")
public class NotificationController {
 private final NotificationRepository notifications; private final AppUserRepository users; private final StudentRepository students;
 public NotificationController(NotificationRepository n,AppUserRepository u,StudentRepository s){notifications=n;users=u;students=s;}
 @GetMapping public List<AppNotification> list(Authentication auth){return notifications.findByStudentIdOrderByCreatedAtDesc(student(auth).getId());}
 @PatchMapping("/{id}/read") public AppNotification read(@PathVariable Long id,Authentication auth){
  AppNotification n=notifications.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  if(!n.getStudent().getId().equals(student(auth).getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  n.setRead(true);return notifications.save(n);
 }
 private Student student(Authentication a){if(a==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);AppUser u=users.findByEmailIgnoreCase(a.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));return students.findByEmailIgnoreCase(u.getEmail()).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Estudante não vinculado"));}
}
