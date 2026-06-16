package com.cpplatform.model;

public class SubmitResponse {
    private String verdict;
    private long executionTimeMs;
    private String compilerLogs;

    // Getters and Setters
    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }
    public long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
    public String getCompilerLogs() { return compilerLogs; }
    public void setCompilerLogs(String compilerLogs) { this.compilerLogs = compilerLogs; }
}
