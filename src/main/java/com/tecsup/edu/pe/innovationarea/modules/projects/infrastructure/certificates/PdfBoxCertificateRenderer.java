package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.certificates;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.CertificatePdfPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectCertificate;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class PdfBoxCertificateRenderer implements CertificatePdfPort {
    private static final PDRectangle PAGE = new PDRectangle(760, 510);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-PE"));

    @Override
    public byte[] render(ProjectCertificate certificate) throws IOException {
        try (var doc = new PDDocument(); var output = new ByteArrayOutputStream()) {
            var page = new PDPage(PAGE);
            doc.addPage(page);
            var bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            var regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            try (var content = new PDPageContentStream(doc, page)) {
                content.setStrokingColor(0.12f, 0.15f, 0.25f);
                content.setLineWidth(2);
                content.addRect(10, 10, 740, 490);
                content.stroke();
                content.setLineWidth(0.6f);
                content.addRect(24, 24, 712, 462);
                content.stroke();

                content.setNonStrokingColor(0.12f, 0.15f, 0.25f);
                content.addRect(24, 24, 176, 462);
                content.fill();
                polygon(content, 0.09f, 0.13f, 0.22f, 24, 486, 200, 440, 24, 190);
                polygon(content, 0.18f, 0.22f, 0.34f, 200, 460, 200, 110, 24, 240);
                polygon(content, 0.14f, 0.18f, 0.29f, 24, 255, 200, 75, 140, 24, 24, 24);

                try (var logoResource = getClass().getResourceAsStream("/certificates/tecsup.png")) {
                    if (logoResource != null) {
                        var logo = PDImageXObject.createFromByteArray(doc, logoResource.readAllBytes(), "Tecsup");
                        content.drawImage(logo, 232, 409, 47f * logo.getWidth() / logo.getHeight(), 47);
                    }
                }
                try (var medallionResource = getClass().getResourceAsStream("/certificates/medallion.png")) {
                    if (medallionResource == null) throw new IOException("Falta el medallón del certificado");
                    var medallion = PDImageXObject.createFromByteArray(doc, medallionResource.readAllBytes(), "Medallón");
                    float height = 104f;
                    float width = height * medallion.getWidth() / medallion.getHeight();
                    content.drawImage(medallion, 684 - width / 2, 486 - height, width, height);
                }

                var serif = new PDType1Font(Standard14Fonts.FontName.TIMES_ROMAN);
                var italic = new PDType1Font(Standard14Fonts.FontName.TIMES_ITALIC);
                content.setNonStrokingColor(0.12f, 0.15f, 0.25f);
                block(content, serif, 24, 376, "CERTIFICADO");
                block(content, regular, 13, 345, "Otorgado a");
                int nameSize = certificate.recipientName().length() > 70 ? 19 : 30;
                float y = block(content, italic, nameSize, 314, certificate.recipientName());
                content.moveTo(232, y + 4);
                content.lineTo(704, y + 4);
                content.stroke();
                int titleSize = certificate.title().length() > 95 ? 14 : 20;
                y = block(content, bold, titleSize, y - 14, certificate.title());
                block(content, regular, certificate.description().length() > 280 ? 10 : 12, y - 12, certificate.description());

                content.moveTo(232, 96);
                content.lineTo(435, 96);
                content.moveTo(482, 96);
                content.lineTo(704, 96);
                content.stroke();
                draw(content, regular, 11, 232, 79, "Fecha de emisión");
                draw(content, regular, 11, 482, 79, "Código");
                draw(content, bold, 12, 232, 61, DATE.format(certificate.issuedOn()));
                draw(content, bold, certificate.code().length() > 30 ? 6 : 12, 482, 61, certificate.code());
            }
            doc.save(output);
            return output.toByteArray();
        }
    }

    private void polygon(PDPageContentStream content, float red, float green, float blue, float... points) throws IOException {
        content.setNonStrokingColor(red, green, blue);
        content.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            content.lineTo(points[i], points[i + 1]);
        }
        content.closePath();
        content.fill();
    }

    private float block(PDPageContentStream content, PDType1Font font, int size, float y, String value) throws IOException {
        var supported = new StringBuilder();
        for (var iterator = value.codePoints().iterator(); iterator.hasNext();) {
            String glyph = new String(Character.toChars(iterator.nextInt()));
            try { font.encode(glyph); supported.append(glyph); }
            catch (IllegalArgumentException ex) { supported.append('?'); }
        }
        String line = "";
        for (String word : supported.toString().split("\\s+")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && width(font, size, next) > 472) {
                draw(content, font, size, 232, y, line);
                y -= size + 6;
                line = word;
            } else {
                line = next;
            }
        }
        draw(content, font, size, 232, y, line);
        return y - size - 6;
    }

    private float width(PDType1Font font, int size, String text) throws IOException {
        return font.getStringWidth(text) * size / 1000;
    }

    private void draw(PDPageContentStream content, PDType1Font font, int size, float x, float y, String line) throws IOException {
        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset(x, y);
        content.showText(line);
        content.endText();
    }
}
