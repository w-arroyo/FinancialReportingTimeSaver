package org.example;

import jakarta.mail.Session;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {

    private static EmailService emailService;
    private static List<Path> directories;
    private static List<Path> attachedFiles;
    private static List<Path> commonFiles;
    private static TemplateService templateService;

    private static void setEmailConfiguration(){
        Session emailSession=EmailSessionGenerator.logIn();
        emailService=new EmailService(emailSession);
    }

    private static void getCustomFileDirectories(){
        do {
            directories.add(FilePickerService.getDirectory());
        }while(UserPromptService.readUserOption("Do you wish to attach any more custom files?")==JOptionPane.OK_OPTION);
    }

    private static void getCommonFiles(){
        do {
            commonFiles.add(FilePickerService.getPdfFile());
        }while(UserPromptService.readUserOption("Do you wish to attach any more common files?")==JOptionPane.OK_OPTION);
    }

    private static void setCustomFilesFromDirectory(List<Path> files, Client client, Path directory){
        if(files.isEmpty()){
            throw new IllegalArgumentException("There are no files with code "+client.code()+" inside "+directory);
        }
        attachedFiles.addAll(files);
    }

    private static void setClientFilesUp(Client client){
        attachedFiles.clear();
        directories.forEach(
                directory-> {
                    try {
                        setCustomFilesFromDirectory(FileReaderService.getCustomFilesFromDirectory(client.code(),directory),client,directory);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
        );
        attachedFiles.addAll(commonFiles);
    }

    private static String getUserTextReply(String prompt) throws IOException {
        String reply;
        do {
            reply=UserPromptService.readLine(prompt);
        }while(reply.isBlank());
        return reply;
    }

    private static Email createEmail(String recipient, String subject, String message){
        String html= templateService.create(Map.of("message",message));
        return new Email(recipient,subject,html,attachedFiles);
    }

    private static void setUpBasicConfig(){
        setEmailConfiguration();
        commonFiles=new ArrayList<>();
        directories=new ArrayList<>();
        attachedFiles=new ArrayList<>();
        templateService=new TemplateService();
    }

    private static void askForConfirmation(File file, String subject, String message){
        StringBuilder prompt=new StringBuilder();
        prompt.append("You chose ").append(file.getPath()).append(" as the list of state owners. \n");
        prompt.append("You picked the following custom files: \n");
        directories.forEach(directory-> prompt.append(directory.toString()).append("\n"));
        prompt.append("You picked the following common files to every email:\n");
        commonFiles.forEach(common-> prompt.append(common.toString()).append("\n"));
        prompt.append("'").append(subject).append(" 'will be the subject of the email.\n");
        prompt.append("'").append(message).append(" 'will be the content of the email.\n");
        prompt.append("Do you wish to proceed?");
        if(UserPromptService.readUserOption(prompt.toString())!=JOptionPane.OK_OPTION){
            throw new RuntimeException("User chose not to proceed with the script.");
        }
    }

    public static void main(String[] args) throws IOException{
        setUpBasicConfig();
        File file=FilePickerService.getTextFile().toFile();
        List<Client> clients=FileReaderService.readFile(file.getPath());
        getCustomFileDirectories();
        getCommonFiles();
        String emailSubject= getUserTextReply("Type the subject of the email.");
        String emailMessage= getUserTextReply("Type the message of the email.");
        askForConfirmation(file,emailSubject,emailMessage);
        clients.forEach(
                client -> {
                    setClientFilesUp(client);
                    try {
                        Email email=createEmail(client.emailAddress(),emailSubject,emailMessage);
                        emailService.sendEmail(email);
                        System.out.println("Email successfully sent to client: "+client.code()+" / "+client.emailAddress());
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                        System.err.println("There was an error sending email to client: "+client.code()+" / "+client.emailAddress());
                    }
                }
        );
        System.out.println("Process finished.");

    }
}