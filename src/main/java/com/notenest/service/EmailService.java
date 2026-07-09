package com.notenest.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendResetLink(String toEmail, String resetLink) {
        System.out.println(" Mail gönderiliyor: " + toEmail);      // 🔺 BURAYA
        System.out.println(" Reset link içeriği: " + resetLink);   // 🔺 BURAYA

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("NoteNest - Şifre Sıfırlama");
        message.setText("Şifrenizi sıfırlamak için aşağıdaki bağlantıya tıklayın:\n\n" + resetLink + "\n\nBağlantı 30 dakika geçerlidir.");
        mailSender.send(message);
    }


    public void sendInviteEmail(String toEmail, String groupName, String inviteLink) {
        System.out.println("Grup daveti maili gönderiliyor: " + toEmail);
        System.out.println("Davet linki: " + inviteLink);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("NoteNest Grup Daveti: " + groupName);
        message.setText("Merhaba!\n\n"
                + groupName + " grubuna katılmak için bir davet aldınız.\n"
                + "Katılmak için bu bağlantıya tıklayın: " + inviteLink + "\n\n"
                + "NoteNest Ekibi");

        mailSender.send(message);
    }


}
