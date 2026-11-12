package br.edu.ifsc.eventos.service;
import br.edu.ifsc.eventos.domain.*;
import br.edu.ifsc.eventos.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
@Service
public class ReminderService {
 private final ContentRepository contents; private final EnrollmentRepository enrollments; private final NotificationRepository notifications;
 public ReminderService(ContentRepository c,EnrollmentRepository e,NotificationRepository n){contents=c;enrollments=e;notifications=n;}
 @Scheduled(cron="0 0 * * * *") public void createEventReminders(){
  LocalDateTime now=LocalDateTime.now();
  for(Enrollment e:enrollments.findAll()){
   ContentItem c=e.getContent(); if(!c.isPublished()||c.getStartsAt()==null||e.getCheckedInAt()!=null)continue;
   if(c.getStartsAt().isAfter(now)&&!c.getStartsAt().isAfter(now.plusHours(25))&&c.getStartsAt().isAfter(now.plusHours(23))){
    if(!notifications.existsByStudentIdAndContentIdAndKind(e.getStudent().getId(),c.getId(),"EVENT_REMINDER"))
     notifications.save(new AppNotification(e.getStudent(),c,"EVENT_REMINDER","Lembrete de evento", "O evento '"+c.getTitle()+"' começa em aproximadamente 24 horas."));
   }
  }
 }
}
