package br.edu.ifsc.eventos.controller;

import br.edu.ifsc.eventos.domain.*;
import br.edu.ifsc.eventos.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class ContentController {
    private final ContentService service;
    public ContentController(ContentService service){this.service=service;}
    @GetMapping("/api/public/content") public List<ContentItem> all(){return service.publicByType(null);}
    @GetMapping("/api/public/{type}") public List<ContentItem> byType(@PathVariable String type){
        ContentType mapped = switch (type.toLowerCase()) {
            case "courses", "course" -> ContentType.COURSE;
            case "events", "event" -> ContentType.EVENT;
            case "lectures", "lecture", "palestras" -> ContentType.LECTURE;
            case "news", "noticias", "notícias" -> ContentType.NEWS;
            default -> null;
        };
        return mapped == null ? List.of() : service.publicByType(mapped);
    }
    @GetMapping("/api/admin/content") public List<ContentItem> adminAll(){return service.allForAdmin();}
    @PostMapping("/api/admin/content") public ContentItem create(@Valid @RequestBody ContentItem item){return service.save(item);}
    @PutMapping("/api/admin/content/{id}") public ContentItem update(@PathVariable Long id,@Valid @RequestBody ContentItem item){return service.update(id,item);}
    @DeleteMapping("/api/admin/content/{id}") public void delete(@PathVariable Long id){service.delete(id);}
}
