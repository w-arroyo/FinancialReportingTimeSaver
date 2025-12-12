package org.example;

import javax.swing.*;
import java.io.File;
import java.nio.file.Path;

public class FilePickerService {

    private static File defaultDirectory;

    private static void setDefaultDirectory(File file){
        defaultDirectory=file;
    }

    public static Path getTextFile(){
        File file=pickFile(JFileChooser.FILES_ONLY, "the text file with the list of state owners.");
        checkIfFileExists(file);
        setDefaultDirectory(file);
        checkIfAFileIsATextFile(file);
        return file.toPath();
    }

    public static Path getDirectory(){
        File file=pickFile(JFileChooser.DIRECTORIES_ONLY, "the directory containing the custom files. (Settlements, individual accounting status, etc...)");
        checkIfFileExists(file);
        setDefaultDirectory(file);
        checkDirectory(file);
        return file.toPath();
    }

    public static Path getPdfFile(){
        File file=pickFile(JFileChooser.FILES_ONLY,"the common PDF file you wish to attach. Example: Yearly financial report.");
        checkIfFileExists(file);
        setDefaultDirectory(file);
        checkIfFileIsPdf(file);
        return file.toPath();
    }

    private static File pickFile(int code, String title){
        //int result;
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch(Exception e){
            throw new RuntimeException("There was an error setting the file picker up.");
        }
        JFileChooser jFileChooser= jFileChooser= (defaultDirectory==null)
                ? new JFileChooser()
                : new JFileChooser(defaultDirectory);
        jFileChooser.setDialogTitle("Choose "+title);
        jFileChooser.setFileSelectionMode(code);
        jFileChooser.showOpenDialog(null);
        //if(result==JFileChooser.APPROVE_OPTION){
        return jFileChooser.getSelectedFile();
        //}
    }

    private static void checkIfFileExists(File file){
        if(file==null || !file.exists()){
            throw new IllegalArgumentException("You didn't pick any file.");
        }
    }

    private static void checkIfAFileIsATextFile(File file){
        if(!file.getName().endsWith("txt")){
            throw new IllegalArgumentException(file.getName()+" is not a text file.");
        }
    }

    private static void checkDirectory(File file){
        if(!file.isDirectory()){
            throw new IllegalArgumentException(file.getName()+" is not a directory.");
        }
    }

    private static void checkIfFileIsPdf(File file){
        if(!file.getName().endsWith("pdf")){
            throw new IllegalArgumentException(file.getName()+" is not a PDF file.");
        }
    }

}
