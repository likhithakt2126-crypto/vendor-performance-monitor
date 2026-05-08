package com.internship.tool.service;

import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailTemplateService {

    private final TemplateEngine templateEngine;

    public EmailTemplateService(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public String buildVendorReminderContent(String vendorName) {
        Context context = new Context();
        context.setVariable("vendorName", vendorName);
        return templateEngine.process("reminder-email", context);
    }
}
