package com.global.email;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {
	
	private final JavaMailSender mailSender;
	private final SpringTemplateEngine templateEngine;

	@Async
	public void sendEmail(
			String to,
			String userName,
			EmailTemplateName emailTemplate,
			String confirmationUrl,
			String activationCode,
			String subject
	) throws MessagingException {
		String templateName;
		if (emailTemplate == null) {
			templateName = "confirm_email";
		} else {
			templateName = emailTemplate.getName();
		}
		
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(
				mimeMessage,
				MimeMessageHelper.MULTIPART_MODE_MIXED,
				StandardCharsets.UTF_8.name()
		);
		
		
		Map<String, Object> pro = new HashMap<>();
		pro.put("userName", userName);
		pro.put("confirmationUrl", confirmationUrl);
		pro.put("activation_code", activationCode);
		
		Context context = new Context();
		context.setVariables(pro);
		
		String template = templateEngine.process(templateName, context);
		
		helper.setText(template, true);
		helper.setFrom("mohamedAmer@gmail.com");
		helper.setTo(to);
		helper.setSubject(subject);
		
		mailSender.send(mimeMessage);
		
		
	}
}
