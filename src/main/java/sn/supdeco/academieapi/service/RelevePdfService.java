package sn.supdeco.academieapi.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Inscription;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.util.CalculMoyenne;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Transactional(readOnly = true)
public class RelevePdfService {

    private final EtudiantRepository etudiantRepository;

    public RelevePdfService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    public byte[] genererPourMatricule(String matricule) {
        Etudiant etudiant = etudiantRepository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant introuvable"));
        return construirePdf(etudiant);
    }

    public byte[] genererPourId(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant introuvable"));
        return construirePdf(etudiant);
    }

    private byte[] construirePdf(Etudiant e) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(27, 54, 93));
            Font sousTitreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font headerTableFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            Paragraph header = new Paragraph("SUPDECO DAKAR – SCHOOL OF ENGINEERING & TECHNOLOGY", sousTitreFont);
            header.setAlignment(Element.ALIGN_CENTER);
            doc.add(header);

            Paragraph titre = new Paragraph("RELEVÉ DE NOTES OFFICIEL", titreFont);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(15);
            doc.add(titre);

            doc.add(new Paragraph("Matricule : " + e.getMatricule(), normalFont));
            doc.add(new Paragraph("Étudiant(e) : " + e.getPrenom() + " " + e.getNom(), normalFont));
            doc.add(new Paragraph("Filière : " + e.getFiliere().getLibelle() + " (" + e.getFiliere().getCode() + ")", normalFont));
            doc.add(new Paragraph("Date d'édition : " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), normalFont));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{1.5f, 4.5f, 1.2f, 1.8f});
            table.setWidthPercentage(100);

            String[] colonnes = {"Code", "Intitulé du cours", "Crédits", "Note / 20"};
            for (String col : colonnes) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerTableFont));
                cell.setBackgroundColor(new Color(27, 54, 93));
                cell.setPadding(6);
                table.addCell(cell);
            }

            for (Inscription i : e.getInscriptions()) {
                table.addCell(new PdfPCell(new Phrase(i.getCours().getCode(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(i.getCours().getIntitule(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(i.getCours().getCredits()), normalFont)));
                String noteTxt = i.getNote() != null ? i.getNote().toPlainString() : "Non noté";
                table.addCell(new PdfPCell(new Phrase(noteTxt, normalFont)));
            }
            doc.add(table);

            Paragraph pMoy = new Paragraph();
            pMoy.setSpacingBefore(15);
            BigDecimal moyenne = CalculMoyenne.ponderee(e.getInscriptions()).orElse(null);
            String texteMoyenne = moyenne != null ? moyenne.toPlainString() + " / 20" : "Non disponible";
            pMoy.add(new Chunk("Moyenne générale pondérée : " + texteMoyenne, sousTitreFont));
            doc.add(pMoy);

            doc.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Erreur lors de la génération du relevé PDF", ex);
        }
    }
}