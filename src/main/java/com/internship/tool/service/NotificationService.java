package com.internship.tool.service;

import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final JavaMailSender mailSender;
    private final EmailTemplateService templateService;

    public NotificationService(JavaMailSender mailSender,
            EmailTemplateService templateService) {
        this.mailSender = mailSender;
        this.templateService = templateService;
        @Scheduled(cron = "0 0 8 * * ?")
        public void sendDailyVendorReviewReminder
            
        () {
        log.info("Running scheduled vendor performance reminder task");
        }

    

    public void sendVendorReminder(String recipientEmail, String subject, String vendorName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name());

            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(templateService.buildVendorReminderContent(vendorName), true);
            mailSender.send(message);
            log.info("Vendor reminder email sent to {}", recipientEmail);
        } catch (MailException | MessagingException e) {
            log.error("Unable to send email reminder to {}", recipientEmail, e);
        }
    }
}
