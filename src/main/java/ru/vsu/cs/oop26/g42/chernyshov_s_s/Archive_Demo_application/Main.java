package ru.vsu.cs.oop26.g42.chernyshov_s_s.Archive_Demo_application;

import ru.vsu.cs.oop26.g42.chernyshov_s_s.my_archive_lib.Archiver;
import ru.vsu.cs.oop26.g42.chernyshov_s_s.my_archive_lib.compression.Compression;
import ru.vsu.cs.oop26.g42.chernyshov_s_s.my_archive_lib.compression.CompressionType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final String LINE = "==========================================";

    public static void main(String[] args) throws IOException {
        Archiver archiver = new Archiver();

        System.out.println("Archiver App Demo using my archive library");
        System.out.println(LINE);

        boolean running = true;
        while (running) {
            int choice = readInt("""
                    1 - Create archive
                    2 - Extract archive
                    0 - Exit
                    >\s""");
            switch (choice) {
                case 1 -> createArchiveFlow(archiver);
                case 2 -> extractArchiveFlow(archiver);
                default -> running = false;
            }
        }
        System.out.println("bye bye");
    }

    private static void createArchiveFlow(Archiver archiver) throws IOException {
        String name = null;
        int compressionID = 0;
        List<String> files = new ArrayList<>();
        boolean nextStep = false;

        while (!nextStep) {
            System.out.println(LINE);
            System.out.println("Files: " + (files.isEmpty() ? "None" : String.join(", ", files)));
            System.out.println("Choosen compression: " + switch (compressionID) {case 0 -> "None"; case 1 -> "RLE"; case 2 -> "LZW"; default -> "Unknown";});
            System.out.println("Choosen name: " + (name == null ? "archive.myar" : name));
            System.out.println("""
                    
                    Create archive menu:
                      1 - Add file
                      2 - Remove file
                      3 - Set compression (0-None, 1-RLE, 2-LZW)
                      4 - Set name
                      5 - Create
                      0 - Exit""");
            int choice = readInt("> ");
            switch (choice) {
                case 1 -> {
                    String path = readLine("Path to file: ");
                    if (!Files.isRegularFile(Path.of(path))) {
                        System.out.println("File not found: " + path);
                    } else {
                        files.add(path);
                        System.out.println("Added: " + path);
                    }
                }
                case 2 -> {
                    int filesCount = files.size();
                    for (int index = 0; index < filesCount; index++) {
                        System.out.println("  " + (index + 1) + " - " + files.get(index));
                    }
                    System.out.println("  0 - Exit");

                    int fileID = readInt("Number to remove: ");
                    if (fileID <= filesCount && fileID > 0) {
                        System.out.println("Removed: " + files.get(fileID - 1));
                        files.remove(fileID - 1);
                    } else if (fileID > filesCount || fileID < 0) {
                        System.err.println("No file with this ID");
                    }
                }
                case 3 -> {
                    compressionID = readInt("Compression (0-None, 1-RLE, 2-LZW): ");
                    if (compressionID < 0 || compressionID > 2) {
                        System.out.println("Compression must be 0-2, reset to 0");
                        compressionID = 0;
                    }
                }
                case 4 -> {
                    name = readLine("Archive name: ");
                    if (name.isEmpty()) name = "archive.myar";
                    if (name.length() < 6) name = name + ".myar";
                    if (!name.endsWith(".myar")) name = name + ".myar";
                }
                case 5 -> nextStep = true;
                case 0 -> System.exit(0);
                default -> System.out.println("Unknown option.");
            }
        }


        if (files.isEmpty()) {
            System.out.println("No files added - nothing to archive.");
            return;
        }
        if (name == null || name.isBlank()) {
            System.out.println("Name not set - defaulting to 'archive.myar'.");
            name = "archive.myar";
        }

        System.out.printf("Creating archive '%s' (compression=%d) with %d file(s)...%n",
                name, compressionID, files.size());
        archiver.createArchiveToFile(files, name, CompressionType.fromId(compressionID).getCompression());
        System.out.println("Done");
    }

    private static void extractArchiveFlow(Archiver archiver) throws IOException {
        String archivePath = null;
        String outputDir = null;
        boolean nextStep = false;

        while (!nextStep) {
            System.out.println(LINE);
            System.out.println("Choosen archive: " + (archivePath == null ? "None" : archivePath));
            System.out.println("Choosen directory: " + (outputDir == null ? "./" : outputDir));
            System.out.println("""
                    
                    Extract archive menu:
                      1 - Choose archive
                      2 - Set output directory
                      3 - Extract
                      0 - Exit""");
            int choice = readInt("> ");
            switch (choice) {
                case 1 -> {
                    String p = readLine("Archive path: ");
                    if (!Files.isRegularFile(Path.of(p))) {
                        System.out.println("Archive not found: " + p);
                    } else {
                        archivePath = p;
                    }
                }
                case 2 -> outputDir = readLine("Output directory: ");
                case 3 -> nextStep = true;
                case 0 -> System.exit(0);
                default -> System.out.println("Unknown option");
            }
        }

        if (archivePath == null || outputDir == null) {
            System.out.println("Archive path and output directory are required");
            return;
        }
        System.out.printf("Extracting '%s' to '%s'...%n", archivePath, outputDir);
        archiver.extractArchiveFromFile(archivePath, outputDir);
        System.out.println("Done");
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }
        }
    }
}