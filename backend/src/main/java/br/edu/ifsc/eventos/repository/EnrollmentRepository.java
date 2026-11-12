package br.edu.ifsc.eventos.repository;
import br.edu.ifsc.eventos.domain.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
    Optional<Enrollment> findByStudentIdAndContentId(Long studentId,Long contentId);
    List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(Long studentId);
    long countByContentId(Long contentId);
}
