package com.cpplatform.service;

import com.cpplatform.model.SubmitRequest;
import com.cpplatform.model.SubmitResponse;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class JudgeService {

    private static final long MAX_OUTPUT_SIZE = 1024 * 1024; // 1 MB

    public Map<String, Object> checkHealth() {
        return Map.of(
                "status", "UP",
                "gcc", isAvailable("gcc --version"),
                "gpp", isAvailable("g++ --version"),
                "javac", isAvailable("javac -version"),
                "python", isAvailable("python --version") || isAvailable("python3 --version")
        );
    }

    private boolean isAvailable(String command) {
        try {
            Process process = Runtime.getRuntime().exec(command);
            boolean finished = process.waitFor(2, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public SubmitResponse judge(SubmitRequest request) {
        SubmitResponse response = new SubmitResponse();
        String submissionId = UUID.randomUUID().toString();
        Path workDir = Paths.get(System.getProperty("java.io.tmpdir"), "submissions", submissionId);

        try {
            Files.createDirectories(workDir);

            String lang = request.getLanguage().toLowerCase();
            String sourceFile = getSourceFileName(lang);
            Path sourcePath = workDir.resolve(sourceFile);
            Files.writeString(sourcePath, request.getSourceCode());

            // Compile
            if (needsCompilation(lang)) {
                ProcessBuilder pb = getCompilationCommand(lang, workDir.toString(), sourceFile);
                pb.directory(workDir.toFile());
                pb.redirectErrorStream(true);
                Process compileProcess = pb.start();
                
                String compileOutput = readOutput(compileProcess.getInputStream(), MAX_OUTPUT_SIZE);
                boolean finished = compileProcess.waitFor(10, TimeUnit.SECONDS);
                
                if (!finished || compileProcess.exitValue() != 0) {
                    if (!finished) compileProcess.destroyForcibly();
                    response.setVerdict("CE");
                    response.setCompilerLogs(compileOutput);
                    return response;
                }
            }

            // Execute
            ProcessBuilder execPb = getExecutionCommand(lang, workDir.toString());
            execPb.directory(workDir.toFile());
            
            // To pass input, we would write to output stream of process. For phase 0, assuming no input or expected output check.
            long startTime = System.currentTimeMillis();
            Process execProcess = execPb.start();

            // Read output asynchronously to prevent blocking if output buffer fills up
            OutputReader outputReader = new OutputReader(execProcess.getInputStream(), MAX_OUTPUT_SIZE);
            outputReader.start();
            
            int timeLimit = request.getTimeLimit() > 0 ? request.getTimeLimit() : 2;
            boolean finished = execProcess.waitFor(timeLimit, TimeUnit.SECONDS);
            long executionTime = System.currentTimeMillis() - startTime;
            response.setExecutionTimeMs(executionTime);

            if (!finished) {
                execProcess.destroyForcibly();
                response.setVerdict("TLE");
                return response;
            }
            
            outputReader.join();
            
            if (outputReader.isLimitExceeded()) {
                response.setVerdict("OLE");
                return response;
            }

            if (execProcess.exitValue() != 0) {
                response.setVerdict("RE");
                return response;
            }

            String actualOutput = outputReader.getOutput().trim();
            String expected = request.getExpectedOutput() != null ? request.getExpectedOutput().trim() : "";

            if (!actualOutput.equals(expected)) {
                response.setVerdict("WA");
            } else {
                response.setVerdict("AC");
            }

            return response;

        } catch (Exception e) {
            response.setVerdict("RE");
            response.setCompilerLogs(e.getMessage());
            return response;
        } finally {
            // Clean up
            try {
                Files.walk(workDir)
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            } catch (IOException e) {
                // Ignore cleanup errors
            }
        }
    }

    private String getSourceFileName(String lang) {
        switch (lang) {
            case "c": return "Main.c";
            case "cpp": return "Main.cpp";
            case "java": return "Main.java";
            case "python": return "Main.py";
            default: throw new IllegalArgumentException("Unsupported language");
        }
    }

    private boolean needsCompilation(String lang) {
        return !lang.equals("python");
    }

    private ProcessBuilder getCompilationCommand(String lang, String workDir, String sourceFile) {
        switch (lang) {
            case "c": return new ProcessBuilder("gcc", sourceFile, "-o", "Main");
            case "cpp": return new ProcessBuilder("g++", sourceFile, "-o", "Main");
            case "java": return new ProcessBuilder("javac", sourceFile);
            default: throw new IllegalArgumentException("No compilation step");
        }
    }

    private ProcessBuilder getExecutionCommand(String lang, String workDir) {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String execPrefix = isWindows ? "" : "./";
        String mainExe = isWindows ? "Main.exe" : "Main";
        switch (lang) {
            case "c":
            case "cpp": return new ProcessBuilder(execPrefix + mainExe);
            case "java": return new ProcessBuilder("java", "Main");
            case "python": return new ProcessBuilder("python", "Main.py");
            default: throw new IllegalArgumentException("Unsupported language");
        }
    }

    private String readOutput(InputStream is, long limit) throws IOException {
        StringBuilder sb = new StringBuilder();
        byte[] buffer = new byte[8192];
        int read;
        long totalRead = 0;
        while ((read = is.read(buffer)) != -1) {
            totalRead += read;
            if (totalRead > limit) {
                return sb.toString(); // Return what we have
            }
            sb.append(new String(buffer, 0, read));
        }
        return sb.toString();
    }

    private static class OutputReader extends Thread {
        private final InputStream is;
        private final long limit;
        private final StringBuilder sb = new StringBuilder();
        private boolean limitExceeded = false;

        public OutputReader(InputStream is, long limit) {
            this.is = is;
            this.limit = limit;
        }

        @Override
        public void run() {
            try {
                byte[] buffer = new byte[8192];
                int read;
                long totalRead = 0;
                while ((read = is.read(buffer)) != -1) {
                    totalRead += read;
                    if (totalRead > limit) {
                        limitExceeded = true;
                        break;
                    }
                    sb.append(new String(buffer, 0, read));
                }
            } catch (IOException e) {
                // Ignore
            }
        }

        public String getOutput() {
            return sb.toString();
        }

        public boolean isLimitExceeded() {
            return limitExceeded;
        }
    }
}
