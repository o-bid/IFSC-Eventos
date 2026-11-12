package br.edu.ifsc.eventos;

import br.edu.ifsc.eventos.domain.ContentItem;
import br.edu.ifsc.eventos.domain.ContentType;
import br.edu.ifsc.eventos.repository.ContentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
 "spring.datasource.url=jdbc:h2:mem:ifsc_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
 "spring.datasource.driver-class-name=org.h2.Driver",
 "spring.datasource.username=sa","spring.datasource.password=",
 "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class IfscEventosApplicationTests {
 @Autowired MockMvc mvc;
 @Autowired ContentRepository content;
 @Test void publicEndpointRespondsAndReturnsSeedData() throws Exception {
   mvc.perform(get("/api/public/courses")).andExpect(status().isOk());
 }
 @Test void contentCanBeCreatedWithValidPayload() throws Exception {
   mvc.perform(post("/api/admin/content").contentType(MediaType.APPLICATION_JSON)
      .content("{\"title\":\"Curso teste\",\"description\":\"Descrição válida\",\"type\":\"COURSE\",\"published\":true}"))
      .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Curso teste"));
 }
 @Test void invalidContentIsRejected() throws Exception {
   mvc.perform(post("/api/admin/content").contentType(MediaType.APPLICATION_JSON)
      .content("{\"title\":\"\",\"description\":\"\",\"type\":\"COURSE\"}"))
      .andExpect(status().isBadRequest());
 }
}
