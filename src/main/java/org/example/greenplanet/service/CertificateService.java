package org.example.greenplanet.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.example.greenplanet.entity.Adoption;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class CertificateService {

    public String generateCertificate(Adoption adoption)
            throws Exception {

        Path certificateDirectory =
                Paths.get("uploads", "certificates");

        Files.createDirectories(certificateDirectory);

        String fileName =
                adoption.getCertificateNumber() + ".pdf";

        Path filePath =
                certificateDirectory.resolve(fileName);

        Document document =
                new Document(PageSize.A4);

        PdfWriter.getInstance(
                document,
                new FileOutputStream(filePath.toFile())
        );

        document.open();

        Font titleFont =
                new Font(
                        Font.HELVETICA,
                        26,
                        Font.BOLD
                );

        Font subtitleFont =
                new Font(
                        Font.HELVETICA,
                        18,
                        Font.BOLD
                );

        Font normalFont =
                new Font(
                        Font.HELVETICA,
                        13
                );

        Font nameFont =
                new Font(
                        Font.HELVETICA,
                        24,
                        Font.BOLD
                );

        Paragraph title =
                new Paragraph(
                        "GREEN PLANET",
                        titleFont
                );

        title.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(title);

        Paragraph certificateTitle =
                new Paragraph(
                        "PLANT ADOPTION CERTIFICATE",
                        subtitleFont
                );

        certificateTitle.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(certificateTitle);

        document.add(
                new Paragraph(" ")
        );

        Paragraph presentedTo =
                new Paragraph(
                        "This certificate is proudly presented to",
                        normalFont
                );

        presentedTo.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(presentedTo);

        Paragraph userName =
                new Paragraph(
                        adoption.getUser().getName(),
                        nameFont
                );

        userName.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(userName);

        Paragraph adoptionText =
                new Paragraph(
                        "for successfully adopting and supporting the growth of",
                        normalFont
                );

        adoptionText.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(adoptionText);

        Paragraph plantName =
                new Paragraph(
                        adoption.getPlant().getName(),
                        subtitleFont
                );

        plantName.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(plantName);

        Paragraph scientificName =
                new Paragraph(
                        adoption.getPlant().getScientificName(),
                        normalFont
                );

        scientificName.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(scientificName);

        document.add(
                new Paragraph(" ")
        );

        PdfPTable table =
                new PdfPTable(2);

        table.setWidthPercentage(80);

        addRow(
                table,
                "Certificate Number",
                adoption.getCertificateNumber()
        );

        addRow(
                table,
                "Adoption Date",
                String.valueOf(
                        adoption.getAdoptionDate()
                )
        );

        addRow(
                table,
                "Certificate Date",
                String.valueOf(
                        adoption.getCertificateDate()
                )
        );

        addRow(
                table,
                "Location",
                adoption.getPlant().getLocation()
        );

        document.add(table);

        document.add(
                new Paragraph(" ")
        );

        Paragraph thankYou =
                new Paragraph(
                        "Thank you for contributing to a greener planet.",
                        subtitleFont
                );

        thankYou.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(thankYou);

        document.add(
                new Paragraph(" ")
        );

        Paragraph footer =
                new Paragraph(
                        "Green Planet Environmental Initiative",
                        normalFont
                );

        footer.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(footer);

        document.close();

        return "certificates/" + fileName;
    }

    private void addRow(
            PdfPTable table,
            String label,
            String value) {

        PdfPCell labelCell =
                new PdfPCell(
                        new Phrase(label)
                );

        PdfPCell valueCell =
                new PdfPCell(
                        new Phrase(value)
                );

        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}