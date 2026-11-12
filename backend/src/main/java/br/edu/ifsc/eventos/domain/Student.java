package br.edu.ifsc.eventos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name="students", uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=120) private String name;
    @NotBlank @Email @Size(max=180) private String email;
    @Size(max=40) private String registrationNumber;
    private LocalDateTime createdAt = LocalDateTime.now();
    public Student() {}
    public Student(String name,String email,String registrationNumber){this.name=name;this.email=email;this.registrationNumber=registrationNumber;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getRegistrationNumber(){return registrationNumber;} public void setRegistrationNumber(String registrationNumber){this.registrationNumber=registrationNumber;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
}
