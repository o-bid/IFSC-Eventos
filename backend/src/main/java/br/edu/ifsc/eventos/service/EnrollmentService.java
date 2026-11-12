package br.edu.ifsc.eventos.service;

import br.edu.ifsc.eventos.domain.*;
import br.edu.ifsc.eventos.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollments; private final StudentRepository students; private final ContentRepository contents;
    public EnrollmentService(EnrollmentRepository e,StudentRepository s,ContentRepository c){enrollments=e;students=s;contents=c;}
    @Transactional
    public Enrollment enroll(Long studentId, Long contentId) {
        ContentItem content=contents.findByIdForUpdate(contentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Atividade não encontrada"));
        Student student=students.findById(studentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Aluno não encontrado"));
        if(enrollments.findByStudentIdAndContentId(studentId,contentId).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Aluno já inscrito");
        if(!content.isPublished()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Atividade não publicada");
        if(enrollments.countByContentId(contentId) >= (content.getCapacity()==null?100:content.getCapacity()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Não há vagas disponíveis");
        Enrollment e=new Enrollment(student,content);
        e.setCheckInToken(UUID.randomUUID().toString());
        return enrollments.save(e);
    }
    @Transactional
    public Enrollment checkIn(String token) {
        Enrollment e=enrollments.findAll().stream().filter(x -> token.equals(x.getCheckInToken())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"QR Code inválido"));
        if(e.getCheckedInAt()!=null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Presença já registrada");
        e.setCheckedInAt(LocalDateTime.now());
        e.setCompleted(true); e.setCompletedAt(LocalDateTime.now());
        return enrollments.save(e);
    }
    @Transactional(readOnly=true)
    public Enrollment get(Long id) {
        return enrollments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Inscrição não encontrada"));
    }
}
