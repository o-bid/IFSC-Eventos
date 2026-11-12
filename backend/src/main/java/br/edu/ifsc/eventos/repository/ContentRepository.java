package br.edu.ifsc.eventos.repository;
import br.edu.ifsc.eventos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ContentRepository extends JpaRepository<ContentItem,Long> {
    List<ContentItem> findByTypeAndPublishedTrueOrderByStartsAtAsc(ContentType type);
    List<ContentItem> findByPublishedTrueOrderByCreatedAtDesc();
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from ContentItem c where c.id = :id")
    java.util.Optional<br.edu.ifsc.eventos.domain.ContentItem> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
