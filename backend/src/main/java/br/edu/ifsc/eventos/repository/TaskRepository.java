package br.edu.ifsc.eventos.repository;
import br.edu.ifsc.eventos.domain.StudentTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TaskRepository extends JpaRepository<StudentTask,Long> { List<StudentTask> findByStudentIdOrderByCreatedAtDesc(Long studentId); }
