package org.example;

public record EmailConfig(
        String host, String port, String emailAddress, String password, boolean useTls
) {
}
