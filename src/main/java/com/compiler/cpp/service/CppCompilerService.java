package com.compiler.cpp.service;

import com.compiler.cpp.dto.CodeRequest;
import com.compiler.cpp.dto.CodeResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Service
public class CppCompilerService {
    private static final String WORK_DIR = "/tmp/cpp-compiler/";
    private static final String DOCKER_IMAGE = "cpp-compiler";

    private String runDockerContainer(String workDir) throws IOException, InterruptedException {
        String command = String.format("docker run --rm -v \"%s:/usr/src/app\" %s",
                new File(workDir).getAbsolutePath(), DOCKER_IMAGE);

        ProcessBuilder processBuilder;
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            processBuilder = new ProcessBuilder("cmd", "/c", command);
        } else {
            processBuilder = new ProcessBuilder("sh", "-c", command);
        }

        processBuilder.directory(new File(workDir));

        Process process = processBuilder.start();
        boolean finished = process.waitFor(30, TimeUnit.SECONDS);

        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("Compilation timed out");
        }

        if (process.exitValue() != 0) {
            String error = new String(process.getErrorStream().readAllBytes());
            throw new RuntimeException(error);
        }

        return new String(process.getInputStream().readAllBytes());
    }

    private void cleanupFiles(String workDir) {
        try {
            Files.walk(Paths.get(workDir))
                    .map(Path::toFile)
                    .forEach(File::delete);
            Files.deleteIfExists(Paths.get(workDir));
        } catch (IOException e) {
            System.err.println("Error cleaning up files: " + e.getMessage());
        }
    }

    public ResponseEntity<?> compileCode(CodeRequest codeRequest) {
        try {
            Files.createDirectories(Paths.get(WORK_DIR));
            String codeFilePath = WORK_DIR + "user_code.cpp";
            Files.write(Paths.get(codeFilePath), codeRequest.getCode().getBytes());

            String inputFilePath = WORK_DIR + "input.txt";
            if (codeRequest.getInput() != null && !codeRequest.getInput().isEmpty()) {
                Files.write(Paths.get(inputFilePath), codeRequest.getInput().getBytes());
            }

            String output = runDockerContainer(WORK_DIR);

            CodeResponse response = new CodeResponse();
            response.setOutput(output);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error during compilation: " + e.getMessage());
        } finally {
            cleanupFiles(WORK_DIR);
        }
    }
}
