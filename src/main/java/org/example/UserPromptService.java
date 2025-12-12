package org.example;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class UserPromptService {

    private static BufferedReader bufferedReader=new BufferedReader(new InputStreamReader(System.in));

    public static String readLine(String prompt) throws IOException {
        System.out.println(prompt);
        return bufferedReader.readLine();
    }

    public static int readUserOption(String prompt){
        return JOptionPane.showConfirmDialog(null,prompt,"Confirmation",JOptionPane.YES_NO_OPTION);
    }

}
