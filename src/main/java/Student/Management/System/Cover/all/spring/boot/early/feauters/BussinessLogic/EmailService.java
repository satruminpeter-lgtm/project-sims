package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    public void send(String to,String subject,String body){
        SimpleMailMessage message=new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
    public void sendTemporaryPassword(String to, String tempPassword) {
        String subject = "Your Temporary Password";
        String body = "Hello,\n\nYour temporary password is: " + tempPassword +
                "\n\nPlease log in and change your password immediately.";
        send(to, subject, body);
    }
    public void notifyAdminPasswordResetRequest(User user) {
        log.info("🔔 Admin Notification: {} requested a password reset for course {}",
                user.getEmail());
        // In real app -> send email to admin here.
    }
    public void sendTemporaryPasswordApprove(User user) {
        String subject = "Temporary Password Approved";
        String message = "Your temporary password has been approved. " +
                "Use the following password to log in and change it immediately: " +
                "\n\n[temporary password hidden for security]";
        mailSender.send(createMessage(user.getEmail(), subject, message));
    }

    public void sendTemporaryPasswordToUser(User user, String tempPassword) {
        log.info("📧 Email sent to {} with temporary password: {}", user.getEmail(), tempPassword);
        // In real app -> send actual email here.
    }
    public void sendPasswordResetRejection(User user) {
        String subject = "Password Reset Request Rejected";
        String message = "Your password reset request has been rejected. Please contact the admin.";
        mailSender.send(createMessage(user.getEmail(), subject, message));
    }

    private SimpleMailMessage createMessage(String to,String subject,String text){
        SimpleMailMessage message=new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        return message;
    }
}

