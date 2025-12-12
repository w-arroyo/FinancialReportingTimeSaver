package org.example;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.*;

import java.io.IOException;

public class EmailService {

    private final Session session;

    public EmailService(Session session) {
        this.session= session;
    }

    private InternetAddress parseInternetAddress(String recipient) throws AddressException {
        return InternetAddress.parse(recipient)[0];
    }

    private MimeMultipart createMultipart(String type){
        return new MimeMultipart(type);
    }

    private MimeBodyPart createHtmlPart(String content) throws MessagingException {
        MimeBodyPart htmlContent=new MimeBodyPart();
        htmlContent.setContent(content,"text/html; charset=UTF-8"); // this is just to make sure gmail and hotmail display it correctly. html is html and not plain text
        return htmlContent;
    }

    private void attachFilesToEmail(MimeMultipart emailStructure, Email email){
        email.attachedFiles().forEach(
                file -> {
                    MimeBodyPart attachment=new MimeBodyPart();
                    try {
                        attachment.attachFile(file.toFile());
                        attachment.setDisposition(MimeBodyPart.ATTACHMENT);
                        emailStructure.addBodyPart(attachment);
                    } catch (MessagingException | IOException e) {
                        System.out.println(e.getMessage());
                        throw new RuntimeException(e);
                    }
                }
        );
    }

    private MimeMessage createEmail(Email email) throws MessagingException {
        MimeMessage mimeMessage=new MimeMessage(session);
        mimeMessage.setFrom(new InternetAddress(session.getProperty("mail.smtp.emailAddress")));
        mimeMessage.setRecipient(Message.RecipientType.TO,parseInternetAddress(email.recipient()));
        mimeMessage.setSubject(email.subject(),"UTF-8");
        MimeMultipart completeEmail=createMultipart("mixed");

        attachFilesToEmail(completeEmail,email);

        mimeMessage.setContent(completeEmail);
        MimeBodyPart relatedPart = new MimeBodyPart();
        MimeMultipart relatedMultiPart=createMultipart("related");
        relatedPart.setContent(relatedMultiPart);
        completeEmail.addBodyPart(relatedPart);


        MimeBodyPart alternativePart=new MimeBodyPart();
        MimeMultipart alternativeContent=createMultipart("alternative"); // gmail and hotmail expect "alternative" content in case the main one can't be displayed correctly
        alternativePart.setContent(alternativeContent);
        relatedMultiPart.addBodyPart(alternativePart);

        MimeBodyPart htmlContent=createHtmlPart(email.htmlContent());
        //MimeBodyPart wrapper=new MimeBodyPart();
        alternativeContent.addBodyPart(htmlContent);


        //wrapper.setContent(alternativeContent);
        //completeEmail.addBodyPart(wrapper);

        mimeMessage.setContent(completeEmail);
        mimeMessage.saveChanges();
        return mimeMessage;
    }

    public void sendEmail(Email email) throws MessagingException {
        MimeMessage mimeMessage=createEmail(email);
        Transport.send(mimeMessage);
    }

}
