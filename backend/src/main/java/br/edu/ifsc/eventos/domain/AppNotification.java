package br.edu.ifsc.eventos.domain;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="app_notifications", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","content_id","kind"}))
public class AppNotification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Student student;
 @ManyToOne(optional=false) private ContentItem content;
 @Column(nullable=false,length=30) private String kind;
 @Column(nullable=false,length=240) private String title;
 @Column(nullable=false,length=1000) private String message;
 private LocalDateTime createdAt=LocalDateTime.now(); private boolean read=false;
 public AppNotification(){}
 public AppNotification(Student s,ContentItem c,String k,String t,String m){student=s;content=c;kind=k;title=t;message=m;}
 public Long getId(){return id;} public Student getStudent(){return student;} public ContentItem getContent(){return content;} public String getKind(){return kind;} public String getTitle(){return title;} public String getMessage(){return message;} public LocalDateTime getCreatedAt(){return createdAt;} public boolean isRead(){return read;} public void setRead(boolean r){read=r;}
}
