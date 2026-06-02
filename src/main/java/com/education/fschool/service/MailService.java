package com.education.fschool.service;


import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailService {

    JavaMailSender mailSender;

    public void sendMail(String to, String subject, String html) throws AppException {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            helper.setFrom("g.trung.hieu.08@gmail.com");

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new AppException(ErrorCode.CANOT_SEND_EMAIL);
        }
    }
}

