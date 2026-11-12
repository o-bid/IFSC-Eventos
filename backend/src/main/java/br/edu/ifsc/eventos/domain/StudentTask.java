package br.edu.ifsc.eventos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name="student_tasks")
public class StudentTask {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Student student;
    @NotBlank @Size(max=180) private String title;
    @Size(max=1000) private String notes;
    private boolean completed=false;
    private LocalDateTime createdAt=LocalDateTime.now();
    private LocalDateTime completedAt;
    public StudentTask(){}
    public StudentTask(Student s,String title,String notes){this.student=s;this.title=title;this.notes=notes;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Student getStudent(){return student;} public void setStudent(Student s){student=s;}
    public String getTitle(){return title;} public void setTitle(String t){title=t;}
    public String getNotes(){return notes;} public void setNotes(String n){notes=n;}
    public boolean isCompleted(){return completed;} public void setCompleted(boolean c){completed=c;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime d){createdAt=d;}
    public LocalDateTime getCompletedAt(){return completedAt;} public void setCompletedAt(LocalDateTime d){completedAt=d;}
}
