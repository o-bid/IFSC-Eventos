package br.edu.ifsc.eventos.controller;

import br.edu.ifsc.eventos.domain.*;
import br.edu.ifsc.eventos.repository.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {
  private final ContentRepository contents; private final EnrollmentRepository enrollments; private final StudentRepository students;
  public AdminDashboardController(ContentRepository c, EnrollmentRepository e, StudentRepository s){contents=c;enrollments=e;students=s;}
  @GetMapping public Map<String,Object> metrics(){
    List<ContentItem> all=contents.findAll(); List<Enrollment> es=enrollments.findAll();
    return Map.of("eventsTotal",all.stream().filter(c->c.getType()==ContentType.EVENT).count(),
      "publishedEvents",all.stream().filter(c->c.getType()==ContentType.EVENT&&c.isPublished()).count(),
      "enrollmentsTotal",es.size(),"checkInsTotal",es.stream().filter(e->e.getCheckedInAt()!=null).count(),
      "certificatesEligible",es.stream().filter(e->e.getCheckedInAt()!=null).count(),"studentsTotal",students.count(),
      "occupancy",all.stream().filter(c->c.getType()==ContentType.EVENT).map(c->Map.of("eventId",c.getId(),"title",c.getTitle(),"capacity",c.getCapacity()==null?100:c.getCapacity(),"enrollments",es.stream().filter(e->e.getContent().getId().equals(c.getId())).count())).toList());
  }
  @GetMapping(value="/export.csv", produces="text/csv; charset=UTF-8")
  public ResponseEntity<byte[]> exportCsv(){
    StringBuilder out=new StringBuilder("inscricao_id;aluno;email;atividade;tipo;inscrito_em;check_in_em;certificado_elegivel\n");
    for(Enrollment e:enrollments.findAll()){
      out.append(e.getId()).append(';').append(csv(e.getStudent().getName())).append(';').append(csv(e.getStudent().getEmail())).append(';')
       .append(csv(e.getContent().getTitle())).append(';').append(e.getContent().getType()).append(';').append(e.getEnrolledAt()).append(';')
       .append(e.getCheckedInAt()==null?"":e.getCheckedInAt()).append(';').append(e.getCheckedInAt()!=null).append('\n');
    }
    return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=relatorio-eventos.csv")
      .contentType(new MediaType("text","csv",StandardCharsets.UTF_8)).body(("\uFEFF"+out).toString().getBytes(StandardCharsets.UTF_8));
  }
  private String csv(String s){return "\""+(s==null?"":s.replace("\"","\"\""))+"\"";}
}
