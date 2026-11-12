package br.edu.ifsc.eventos.config;

import br.edu.ifsc.eventos.domain.*;
import br.edu.ifsc.eventos.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDateTime;

@Configuration
public class DemoData {
    @Bean CommandLineRunner seed(ContentRepository content,StudentRepository students,EnrollmentRepository enrollments,TaskRepository tasks) {
        return args -> {
            if(content.count()==0){
                ContentItem c1=content.save(new ContentItem("Introdução à Programação Kotlin","Fundamentos de Kotlin, tipos, funções e orientação a objetos.",ContentType.COURSE,"Online",LocalDateTime.now().plusDays(7),12));
                content.save(new ContentItem("Desenvolvimento Web com APIs","REST, HTTP, integração de aplicações e boas práticas.",ContentType.COURSE,"Laboratório 04",LocalDateTime.now().plusDays(14),20));
                content.save(new ContentItem("Semana de Tecnologia IFSC","Mostra de projetos, oficinas e networking acadêmico.",ContentType.EVENT,"Auditório",LocalDateTime.now().plusDays(21),null));
                content.save(new ContentItem("Acessibilidade Digital na Prática","Palestra sobre inclusão e acessibilidade em interfaces.",ContentType.LECTURE,"Sala 12",LocalDateTime.now().plusDays(10),2));
                content.save(new ContentItem("Inscrições abertas para a Semana de Tecnologia","Confira a programação e participe das atividades do campus.",ContentType.NEWS,"Portal IFSC",LocalDateTime.now(),null));
            }
            if(students.count()==0){
                Student a=students.save(new Student("Marina Souza","marina@ifsc.local","2026001"));
                Student b=students.save(new Student("Lucas Martins","lucas@ifsc.local","2026002"));
                Enrollment ea = enrollments.save(new Enrollment(a, content.findById(1L).orElseThrow()));
                ea.setCompleted(true); ea.setCompletedAt(LocalDateTime.now()); enrollments.save(ea);
                tasks.save(new StudentTask(a,"Concluir módulo de Kotlin","Revisar funções e classes"));
                tasks.save(new StudentTask(a,"Participar da palestra","Levar perguntas"));
                tasks.save(new StudentTask(b,"Ler material de APIs","Estudar métodos HTTP"));
            }
        };
    }
}
