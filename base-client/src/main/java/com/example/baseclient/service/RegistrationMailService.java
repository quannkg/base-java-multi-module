package com.example.baseclient.service;

import com.example.baseclient.messaging.RegistrationMailPayload;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RegistrationMailService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationMailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public RegistrationMailService(JavaMailSender mailSender,
                                   @Value("${app.mail.from:no-reply@prompt-base.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendRegistrationOtp(@Nullable RegistrationMailPayload payload) {
        if (payload == null || !StringUtils.hasText(payload.email())) {
            log.debug("Skip registration email because recipient is blank");
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setTo(payload.email());
            helper.setFrom(fromAddress);
            helper.setSubject("Xác nhận đăng ký tài khoản Prompt Base");
            String content = """
                Xin chào %s,

                Mã OTP của bạn là: %s
                OTP này sẽ hết hạn vào %s.

                Nếu bạn không thực hiện đăng ký, vui lòng bỏ qua email này.

                Trân trọng,
                Prompt Base
                """.formatted(
                StringUtils.hasText(payload.fullName()) ? payload.fullName() : payload.username(),
                payload.otp(),
                payload.expiresAt());
            helper.setText(content, false);
            mailSender.send(message);
        } catch (MessagingException | MailException ex) {
            log.warn("Failed to send registration email to {}", payload.email(), ex);
        }
    }
}
