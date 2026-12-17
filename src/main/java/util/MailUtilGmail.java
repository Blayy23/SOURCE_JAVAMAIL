package util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class MailUtilGmail {

    public static void sendMail(String to, String from,
            String subject, String body, boolean bodyIsHTML)
            throws MessagingException {

        // 1. Lấy mail session cho Gmail SMTP (SMTPS port 465)
        Properties props = new Properties();
        props.put("mail.transport.protocol", "smtps");
        props.put("mail.smtps.host", "smtp.gmail.com");
        props.put("mail.smtps.port", 465);
        props.put("mail.smtps.auth", "true");
        props.put("mail.smtps.quitwait", "false");

        Session session = Session.getDefaultInstance(props);
        session.setDebug(true);

        // 2. Tạo nội dung email
        Message message = new MimeMessage(session);
        message.setSubject(subject);
        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body);
        }

        // 3. Đặt địa chỉ người gửi / người nhận
        Address fromAddress = new InternetAddress(from);
        Address toAddress = new InternetAddress(to);
        message.setFrom(fromAddress);
        message.setRecipient(Message.RecipientType.TO, toAddress);

        // 4. Xác thực và gửi mail qua biến môi trường
        String mailUser = System.getenv("MAIL_USER");
        String mailPass = System.getenv("MAIL_PASS");

        // Hỗ trợ trường hợp chạy local bằng VM arguments (-DMAIL_USER=...)
        if (mailUser == null || mailUser.isEmpty()) {
            mailUser = System.getProperty("MAIL_USER");
        }
        if (mailPass == null || mailPass.isEmpty()) {
            mailPass = System.getProperty("MAIL_PASS");
        }

        Transport transport = session.getTransport();
        transport.connect(mailUser, mailPass);
        transport.sendMessage(message, message.getAllRecipients());
        transport.close();
    }
}