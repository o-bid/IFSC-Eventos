package br.edu.ifsc.eventos.controller;

import br.edu.ifsc.eventos.domain.Enrollment;
import br.edu.ifsc.eventos.repository.EnrollmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController
@RequestMapping("/api/public/certificates")
public class PublicCertificateController {
  private final EnrollmentRepository enrollments;
  public PublicCertificateController(EnrollmentRepository e){enrollments=e;}
  @GetMapping("/{code}") public Map<String,Object> verify(@PathVariable String code){
    long id;
    try{id=Long.parseLong(code);}catch(NumberFormatException ex){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Certificado não encontrado.");}
    Enrollment e=enrollments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Certificado não encontrado."));
    boolean valid=e.getCheckedInAt()!=null && e.isCompleted();
    return Map.of("valid",valid,"certificateCode",String.valueOf(e.getId()),"student",e.getStudent().getName(),
      "activity",e.getContent().getTitle(),"type",e.getContent().getType().name(),"workloadHours",e.getContent().getWorkloadHours()==null?0:e.getContent().getWorkloadHours(),
      "issuedAt",valid?e.getCompletedAt().toString():"","message",valid?"Certificado válido":"Certificado ainda não emitido: presença não confirmada.");
  }
}
