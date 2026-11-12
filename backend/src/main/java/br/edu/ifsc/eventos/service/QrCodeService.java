package br.edu.ifsc.eventos.service;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
@Service
public class QrCodeService {
    public byte[] generate(String token) {
        try {
            BitMatrix matrix=new QRCodeWriter().encode(token, BarcodeFormat.QR_CODE, 320, 320);
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix,"PNG",out);
            return out.toByteArray();
        } catch(Exception ex) { throw new IllegalStateException("Não foi possível gerar QR Code",ex); }
    }
}
