package br.edu.ifsc.eventos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name="content_items")
public class ContentItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max=160)
    private String title;
    @NotBlank @Size(max=4000)
    @Column(columnDefinition="TEXT")
    private String description;
    @NotBlank
    @Enumerated(EnumType.STRING)
    private ContentType type;
    @Size(max=160)
    private String location;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Integer workloadHours;
    @Min(1) private Integer capacity = 100;
    private boolean published = true;
    private LocalDateTime createdAt = LocalDateTime.now();

    public ContentItem() {}
    public ContentItem(String title, String description, ContentType type, String location, LocalDateTime startsAt, Integer workloadHours) {
        this.title=title; this.description=description; this.type=type; this.location=location; this.startsAt=startsAt; this.workloadHours=workloadHours; this.published=true;
    }
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public ContentType getType(){return type;} public void setType(ContentType type){this.type=type;}
    public String getLocation(){return location;} public void setLocation(String location){this.location=location;}
    public LocalDateTime getStartsAt(){return startsAt;} public void setStartsAt(LocalDateTime startsAt){this.startsAt=startsAt;}
    public LocalDateTime getEndsAt(){return endsAt;} public void setEndsAt(LocalDateTime endsAt){this.endsAt=endsAt;}
    public Integer getWorkloadHours(){return workloadHours;} public void setWorkloadHours(Integer workloadHours){this.workloadHours=workloadHours;}
    public Integer getCapacity(){return capacity;} public void setCapacity(Integer capacity){this.capacity=capacity;}
    public boolean isPublished(){return published;} public void setPublished(boolean published){this.published=published;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
}
