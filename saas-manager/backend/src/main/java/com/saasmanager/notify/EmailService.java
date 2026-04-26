package com.saasmanager.notify;

import jakarta.mail.internet.MimeMessage;
import java.util.List;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
  private final JavaMailSender mailSender;

  public EmailService(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  public void send(String from, List<String> to, String subject, String text) {
    if (to == null || to.isEmpty()) return;
    try {
      MimeMessage msg = mailSender.createMimeMessage();
      MimeMessageHelper h = new MimeMessageHelper(msg, "UTF-8");
      if (from != null && !from.isBlank()) h.setFrom(from);
      h.setTo(to.toArray(String[]::new));
      h.setSubject(subject);
      h.setText(text, false);
      mailSender.send(msg);
    } catch (Exception ignored) {
      // SMTP is optional in local/dev; failures should not crash scheduled jobs
    }
  }
}

