package org.example;

import java.nio.file.Path;
import java.util.List;

public record Email(
        String recipient, String subject, String htmlContent, List<Path> attachedFiles
) {
}
