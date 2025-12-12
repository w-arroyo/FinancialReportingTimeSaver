package org.example;

public record Client(
        String code, String emailAddress
) {
    public Client(String fullLine){
        this(getCode(fullLine),getEmail(fullLine));
        if(code==null || emailAddress==null || !emailAddress.contains("@")){
            throw new IllegalArgumentException("Invalid email format.");
        }
    }

    public static String getCode(String fullLine){
        return fullLine.split(";")[0];
    }

    public static String getEmail(String fullLine){
        return fullLine.split(";")[1];
    }

}
