package br.edu.ifsc.eventos.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name="enrollments", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","content_id"}))
public class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Student student;
    @ManyToOne(optional=false) private ContentItem content;
    private LocalDateTime enrolledAt=LocalDateTime.now();

    private boolean completed=false;
    private LocalDateTime checkedInAt;
    @Column(unique = true)
    private String checkInToken;
    private LocalDateTime completedAt;
    public Enrollment(){}
    public Enrollment(Student s,ContentItem c){student=s;content=c;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Student getStudent(){return student;} public void setStudent(Student s){student=s;}
    public ContentItem getContent(){return content;} public void setContent(ContentItem c){content=c;}
    public LocalDateTime getEnrolledAt(){return enrolledAt;} public void setEnrolledAt(LocalDateTime d){enrolledAt=d;}
    public boolean isCompleted(){return completed;} public void setCompleted(boolean b){completed=b;}
    public LocalDateTime getCompletedAt(){return completedAt;} public void setCompletedAt(LocalDateTime d){completedAt=d;}
}
