package org.example;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;

import java.io.InputStream;
import java.util.Properties;

public class EmailSessionGenerator {

    public static Session logIn(){
        EmailConfig emailConfig=setEmailConfiguration();
        Properties properties=setProperties(emailConfig);
        Authenticator authenticator=authenticate(emailConfig.emailAddress(),emailConfig.password());
        return Session.getInstance(properties,authenticator);
    }

    private static EmailConfig setEmailConfiguration(){
        try (InputStream inputStream= EmailSessionGenerator.class.getClassLoader().getResourceAsStream("application.properties")) {
           Properties properties=new Properties();
           properties.load(inputStream);
           return new EmailConfig(properties.getProperty("host"),
                   properties.getProperty("port"),
                   properties.getProperty("email-address"),
                   properties.getProperty("password"),true);
        } catch(Exception e){
            System.err.println(e.getMessage());
        }
        throw new RuntimeException("There was an error reading the application properties.");
    }

    private static Properties setProperties(EmailConfig emailConfig){
        Properties properties=new Properties();
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", emailConfig.host());
        properties.put("mail.smtp.emailAddress", emailConfig.emailAddress());
        properties.put("mail.smtp.password", emailConfig.password());
        properties.put("mail.smtp.port", emailConfig.port());
        properties.put("mail.smtp.auth", "true");
        if(emailConfig.useTls()){
            properties.put("mail.smtp.starttls.enable", "true");
        }
        return properties;
    }

    private static Authenticator authenticate(String emailAddress, String password){
        return new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(emailAddress,password);
            }
        };
    }

}
