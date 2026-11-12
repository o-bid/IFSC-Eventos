package br.edu.ifsc.eventos.repository;
import br.edu.ifsc.eventos.domain.AppNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<AppNotification,Long>{
 List<AppNotification> findByStudentIdOrderByCreatedAtDesc(Long studentId);
 boolean existsByStudentIdAndContentIdAndKind(Long studentId,Long contentId,String kind);
}
