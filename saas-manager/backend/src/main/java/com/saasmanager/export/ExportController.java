package com.saasmanager.export;

import com.saasmanager.domain.model.Subscription;
import com.saasmanager.domain.repo.SubscriptionRepository;
import com.saasmanager.security.CurrentUser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
public class ExportController {
  private final SubscriptionRepository subscriptionRepository;

  public ExportController(SubscriptionRepository subscriptionRepository) {
    this.subscriptionRepository = subscriptionRepository;
  }

  @GetMapping(value = "/subscriptions.csv", produces = "text/csv")
  public ResponseEntity<byte[]> exportCsv() throws IOException {
    Long orgId = CurrentUser.require().orgId();
    List<Subscription> subs = subscriptionRepository.findAllByOrganization_Id(orgId);

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    OutputStreamWriter w = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
    CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT.builder()
        .setHeader("id", "tool_name", "vendor", "category", "status", "billing_cycle", "cost", "currency", "seats_total", "seats_used", "renewal_date", "department")
        .build());
    for (Subscription s : subs) {
      p.printRecord(
          s.getId(),
          s.getToolName(),
          s.getVendor() == null ? "" : s.getVendor().getName(),
          s.getCategory(),
          s.getStatus().name(),
          s.getBillingCycle().name(),
          s.getCost(),
          s.getCurrency(),
          s.getSeatsTotal(),
          s.getSeatsUsed(),
          s.getRenewalDate(),
          s.getDepartment()
      );
    }
    p.flush();

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=subscriptions.csv")
        .contentType(MediaType.parseMediaType("text/csv"))
        .body(baos.toByteArray());
  }

  @GetMapping(value = "/spend-report.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
  public ResponseEntity<byte[]> spendReportPdf() throws IOException {
    Long orgId = CurrentUser.require().orgId();
    List<Subscription> subs = subscriptionRepository.findAllByOrganization_Id(orgId);

    try (PDDocument doc = new PDDocument()) {
      PDPage page = new PDPage(PDRectangle.LETTER);
      doc.addPage(page);
      try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
        cs.newLineAtOffset(50, 740);
        cs.showText("Spend Report");
        cs.endText();

        float y = 710;
        cs.setFont(PDType1Font.HELVETICA, 10);
        DateTimeFormatter df = DateTimeFormatter.ISO_DATE;
        for (Subscription s : subs) {
          if (y < 60) break;
          String line = s.getToolName() + " | " + s.getCategory() + " | " + s.getCost() + " " + s.getCurrency() + " | renewal " + (s.getRenewalDate() == null ? "-" : df.format(s.getRenewalDate()));
          cs.beginText();
          cs.newLineAtOffset(50, y);
          cs.showText(line.length() > 110 ? line.substring(0, 110) : line);
          cs.endText();
          y -= 14;
        }
      }

      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      doc.save(baos);
      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=spend-report.pdf")
          .contentType(MediaType.APPLICATION_PDF)
          .body(baos.toByteArray());
    }
  }
}

