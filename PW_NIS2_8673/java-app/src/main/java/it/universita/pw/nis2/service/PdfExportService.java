package it.universita.pw.nis2.service;

import it.universita.pw.nis2.domain.DocumentVersion;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.*;

@Service
public class PdfExportService {
    public byte[] generate(DocumentVersion d) {
        try (var pdf=new PDDocument(); var result=new ByteArrayOutputStream()) {
            List<String> lines=new ArrayList<>();
            lines.add("NIS2 DEMO - NON TRASMESSO AL CSIRT ITALIA");
            lines.add("Documento: "+d.getPhase()+" / Versione: "+d.getVersionNo());
            lines.add("Stato: "+d.getDocumentStatus());
            lines.add("Identificativo documento: "+d.getId());
            lines.add("Hash SHA-256: "+d.getSha256());
            lines.add("Contenuto strutturato (JSON):");
            lines.addAll(Arrays.asList(d.getJsonPayload().split("\\R")));
            PDPage page=null; PDPageContentStream stream=null;
            int y=0;
            for(String line:lines){
                for(String part:wrap(normalize(line),94)) {
                    if(stream==null || y<65){
                        if(stream!=null) stream.close();
                        page=new PDPage(); pdf.addPage(page);
                        stream=new PDPageContentStream(pdf,page); y=760;
                    }
                    stream.beginText();stream.setFont(PDType1Font.COURIER,9);
                    stream.newLineAtOffset(40,y);stream.showText(part);stream.endText();y-=13;
                }
            }
            if(stream!=null) stream.close();
            pdf.save(result);
            return result.toByteArray();
        } catch(IOException e){throw new IllegalStateException("Errore esportazione PDF",e);}
    }
    private String normalize(String s){
        String clean=Normalizer.normalize(s,Normalizer.Form.NFKD).replaceAll("\\p{M}","");
        return clean.replaceAll("[^\\x20-\\x7E]","?");
    }
    private List<String> wrap(String s,int width){
        if(s.length()<=width)return List.of(s);
        List<String> out=new ArrayList<>();
        for(int i=0;i<s.length();i+=width)out.add(s.substring(i,Math.min(i+width,s.length())));
        return out;
    }
}
