package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileReaderService {

    public static List<Client> readFile(String path) throws IOException {
        final BufferedReader fileReader;
        fileReader= Files.newBufferedReader(Path.of(path));
        final List<Client> clients=fileReader.lines()
                .map(String::strip)
                .filter(client -> !client.isEmpty())
                .map(Client::new)
                .toList();
        fileReader.close();
        return clients;
    }

    public static List<Path> getCustomFilesFromDirectory(String code, Path file) throws IOException {
        return Files.list(file)
                .filter(foundFile -> foundFile.getFileName().toString().startsWith(code))
                .toList();
    }

}
