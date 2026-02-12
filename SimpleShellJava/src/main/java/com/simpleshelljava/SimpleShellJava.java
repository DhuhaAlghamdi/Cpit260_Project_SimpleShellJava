package com.simpleshelljava;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.File;

/**
 *
 * @author dhuha - Group3
 */
public class SimpleShellJava {

    public static void main(String[] args) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String command;
        File currentDir = new File(System.getProperty("user.dir"));

        System.out.println("Welcome to Java General Purpose Shell. Type 'help' for available commands, 'exit' to quit.");

        while (true) {
            try {
                // Display current directory prompt
                System.out.print(currentDir.getAbsolutePath() + " $ ");
                command = reader.readLine();

                // ===== Exit shell =====
                if (command == null || command.trim().equalsIgnoreCase("exit")) {
                    break;
                }

                // ===== Show supported commands =====
                if (command.trim().equalsIgnoreCase("help")) {
                    System.out.println("""
====================                                      
Available commands:
====================
                                       
Basic OS commands:
- help                     : Show this help message
- clear                    : Clear the screen
- exit                     : Exit the shell
- dir                      : List directory contents (Windows)
- cd [folder]              : Change directory
- cat file.txt             : Display file contents
- echo [text]              : Print text to console

OR any valid OS command (e.g., dir, ls, cd, mkdir, touch, grep, wc ...) 
___________________________________________________________________________

""");
                    continue;
                }

                // ===== Clear screen (simulate by printing new lines) =====
                if (command.trim().equalsIgnoreCase("clear")) {
                    for (int i = 0; i < 50; i++) {
                        System.out.println();
                    }
                    continue;
                }

                // ===== Change Directory =====
                if (command.startsWith("cd ")) {
                    String path = command.substring(3).trim();
                    File newDir = new File(path);
                    if (!newDir.isAbsolute()) {
                        newDir = new File(currentDir, path);
                    }
                    if (newDir.exists() && newDir.isDirectory()) {
                        currentDir = newDir;
                    } else {
                        System.out.println("Directory does not exist: " + path);
                    }
                    continue;
                }

                // ===== Word Count (wc) =====
                if (command.startsWith("wc ")) {
                    String[] parts = command.trim().split("\\s+");
                    if (parts.length < 2) {
                        System.out.println("Usage: wc [-l|-w|-c] filename");
                        continue;
                    }

                    String option = "", filename = parts[1];
                    if (parts.length == 3) {
                        option = parts[1];
                        filename = parts[2];
                    }

                    File targetFile = new File(currentDir, filename);
                    if (!targetFile.exists()) {
                        System.out.println("File does not exist: " + filename);
                        continue;
                    }

                    int lines = 0, words = 0, chars = 0;
                    try (BufferedReader br = new BufferedReader(new java.io.FileReader(targetFile))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            lines++;
                            words += line.trim().split("\\s+").length;
                            chars += line.length() + 1;
                        }
                    }

                    switch (option) {
                        case "-l" ->
                            System.out.println(lines);
                        case "-w" ->
                            System.out.println(words);
                        case "-c" ->
                            System.out.println(chars);
                        case "" ->
                            System.out.printf("%d %d %d%n", lines, words, chars);
                        default ->
                            System.out.println("Invalid option for wc");
                    }
                    continue;
                }

                // ===== grep command =====
                if (command.startsWith("grep ")) {
                    String[] parts = command.trim().split("\\s+", 3);
                    boolean ignoreCase = false;
                    String pattern, fileName;

                    if (parts[1].equals("-i")) {
                        ignoreCase = true;
                        String[] rest = parts[2].split("\\s+", 2);
                        if (rest.length < 2) {
                            System.out.println("Usage: grep [-i] pattern filename");
                            continue;
                        }
                        pattern = rest[0].replaceAll("^\"|\"$", "");
                        fileName = rest[1];
                    } else {
                        if (parts.length < 3) {
                            System.out.println("Usage: grep pattern filename");
                            continue;
                        }
                        pattern = parts[1].replaceAll("^\"|\"$", "");
                        fileName = parts[2];
                    }

                    File f = new File(currentDir, fileName);
                    if (!f.exists()) {
                        System.out.println("File not found: " + fileName);
                        continue;
                    }

                    try (BufferedReader br = new BufferedReader(new java.io.FileReader(f))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            if ((ignoreCase && line.toLowerCase().contains(pattern.toLowerCase()))
                                    || (!ignoreCase && line.contains(pattern))) {
                                System.out.println(line);
                            }
                        }
                    }
                    continue;
                }
                
                    // ====== touch command ======
                // touch file.txt : Create a new empty file if it doesn't exist
                if (command.startsWith("touch ")) {
                    String[] parts = command.split("\\s+");
                    if (parts.length != 2) {
                        System.out.println("Usage: touch filename");
                        continue;
                    }

                    String fileName = parts[1];
                    File newFile = new File(currentDir, fileName);

                    try {
                        if (newFile.exists()) {
                            System.out.println("File already exists: " + fileName);
                        } else {
                            if (newFile.createNewFile()) {
                                System.out.println("File created: " + fileName);
                            } else {
                                System.out.println("Failed to create file: " + fileName);
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("Error creating file: " + e.getMessage());
                    }
                    continue;
                }

                // ===== echo with redirection (overwrite or append) =====
                if (command.startsWith("echo ")) {
                    boolean appendMode = command.contains(">>");
                    if (appendMode || command.contains(">")) {
                        String[] parts = command.split(appendMode ? ">>" : ">", 2);
                        String text = parts[0].replaceFirst("echo", "").trim();
                        String fileName = parts[1].trim();
                        File outFile = new File(currentDir, fileName);
                        try (java.io.FileWriter fw = new java.io.FileWriter(outFile, appendMode)) {
                            fw.write(text.replaceAll("^\"|\"$", "") + System.lineSeparator());
                        }
                        continue;
                    }
                }

                // ===== cat command =====
                if (command.startsWith("cat ")) {
                    String[] parts = command.trim().split("\\s+");
                    if (parts.length != 2) {
                        System.out.println("Usage: cat filename");
                        continue;
                    }

                    File f = new File(currentDir, parts[1]);
                    if (!f.exists()) {
                        System.out.println("File not found: " + parts[1]);
                        continue;
                    }

                    try (BufferedReader br = new BufferedReader(new java.io.FileReader(f))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            System.out.println(line);
                        }
                    }
                    continue;
                }

                // ===== Default: Execute native OS command (Windows cmd) =====
                ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", command);
                pb.directory(currentDir);
                Process process = pb.start();

                try (BufferedReader output = new BufferedReader(new InputStreamReader(process.getInputStream())); BufferedReader error = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                    String line;
                    while ((line = output.readLine()) != null) {
                        System.out.println(line);
                    }
                    while ((line = error.readLine()) != null) {
                        System.err.println(line);
                    }
                }

                process.waitFor();

            } catch (IOException | InterruptedException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        // Exit message
        System.out.println("Goodbye!");
    }

}