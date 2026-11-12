package br.edu.ifsc.eventos.service;
import br.edu.ifsc.eventos.domain.Enrollment;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
@Service
public class CertificateService {
    public byte[] generate(Enrollment e) {
        try (PDDocument doc=new PDDocument(); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            PDPage page=new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs=new PDPageContentStream(doc,page)) {
                PDType1Font bold=new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
                PDType1Font regular=new PDType1Font(Standard14Fonts.FontName.HELVETICA);
                text(cs,bold,24,95,700,"CERTIFICADO DE PARTICIPAÇÃO");
                text(cs,regular,13,70,635,"Certificamos que");
                text(cs,bold,19,70,600,safe(e.getStudent().getName()));
                text(cs,regular,13,70,555,"participou da atividade acadêmica:");
                text(cs,bold,16,70,520,safe(e.getContent().getTitle()));
                String hours=e.getContent().getWorkloadHours()==null?"carga horária não informada":e.getContent().getWorkloadHours()+" hora(s)";
                text(cs,regular,12,70,480,"Carga horária: "+hours);
                String date=e.getCheckedInAt()==null?"":e.getCheckedInAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                text(cs,regular,12,70,455,"Presença registrada em: "+date);
                text(cs,regular,10,70,400,"Código de validação: IFSC-EVENTOS-"+e.getId());
                text(cs,regular,10,70,365,"Documento emitido automaticamente pelo sistema IFSC-EVENTOS.");
            }
            doc.save(out); return out.toByteArray();
        } catch(Exception ex) { throw new IllegalStateException("Falha ao gerar certificado PDF",ex); }
    }
    private void text(PDPageContentStream cs,PDType1Font font,int size,float x,float y,String value)throws Exception {
        cs.beginText(); cs.setFont(font,size); cs.newLineAtOffset(x,y); cs.showText(value); cs.endText();
    }
    private String safe(String value) {
        if(value==null)return "";
        // Standard PDF fonts do not support every Unicode character.
        return value.replace("ã","a").replace("á","a").replace("â","a").replace("é","e")
          .replace("ê","e").replace("í","i").replace("ó","o").replace("ô","o").replace("õ","o")
          .replace("ú","u").replace("ç","c").replace("Ã","A").replace("Á","A").replace("É","E").replace("Ç","C");
    }
}
