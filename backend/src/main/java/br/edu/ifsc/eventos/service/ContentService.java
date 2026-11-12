package br.edu.ifsc.eventos.service;

import br.edu.ifsc.eventos.domain.*;
import br.edu.ifsc.eventos.repository.ContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@Service
public class ContentService {
    private final ContentRepository repo;
    public ContentService(ContentRepository repo){this.repo=repo;}
    public List<ContentItem> publicByType(ContentType type){return type==null?repo.findByPublishedTrueOrderByCreatedAtDesc():repo.findByTypeAndPublishedTrueOrderByStartsAtAsc(type);}
    public List<ContentItem> allForAdmin(){return repo.findAll();}
    public ContentItem save(ContentItem item){
        validateLifecycle(item);
        return repo.save(item);
    }
    private void validateLifecycle(ContentItem item) {
        if (item.getStartsAt()!=null && item.getEndsAt()!=null && !item.getEndsAt().isAfter(item.getStartsAt()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"O término deve ocorrer depois do início.");
        if (item.getCapacity()!=null && item.getCapacity()<1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A capacidade deve ser maior que zero.");
        if (item.isPublished() && item.getStartsAt()!=null && item.getEndsAt()!=null && item.getEndsAt().isBefore(java.time.LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Não é possível publicar uma atividade já encerrada.");
    }
    public ContentItem update(Long id,ContentItem input){
        ContentItem old=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Conteúdo não encontrado"));
        validateLifecycle(input);
        old.setTitle(input.getTitle());old.setDescription(input.getDescription());old.setType(input.getType());old.setLocation(input.getLocation());old.setStartsAt(input.getStartsAt());old.setEndsAt(input.getEndsAt());old.setWorkloadHours(input.getWorkloadHours());old.setPublished(input.isPublished());
        return repo.save(old);
    }
    public void delete(Long id){if(!repo.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Conteúdo não encontrado");repo.deleteById(id);}
}
