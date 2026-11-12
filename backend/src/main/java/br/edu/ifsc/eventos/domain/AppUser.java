package br.edu.ifsc.eventos.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="app_users", uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=190) private String email;
    @Column(nullable=false, length=100) private String name;
    @Column(nullable=false, length=100) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private AppRole role = AppRole.STUDENT;
    @Column(nullable=false) private boolean enabled = true;
    @Column(nullable=false) private LocalDateTime createdAt = LocalDateTime.now();
    public AppUser() {}
    public AppUser(String name,String email,String passwordHash,AppRole role){this.name=name;this.email=email;this.passwordHash=passwordHash;this.role=role;}
    public Long getId(){return id;} public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public AppRole getRole(){return role;} public void setRole(AppRole v){role=v;}
    public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
