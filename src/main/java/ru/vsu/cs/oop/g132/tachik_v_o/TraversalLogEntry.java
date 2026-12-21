package ru.vsu.cs.oop.g132.tachik_v_o;

public class TraversalLogEntry {
    private String folderPath;
    private int depth;
    private long enteredAtMs;
    private long exitedAtMs;
    private int filesFound;

    public TraversalLogEntry(String folderPath, int depth, long enteredAtMs) {
        this.folderPath = folderPath;
        this.depth = depth;
        this.enteredAtMs = enteredAtMs;
    }

    public void finish(long exitedAtMs, int filesFound) {
        this.exitedAtMs = exitedAtMs;
        this.filesFound = filesFound;
    }

    public String getFolderPath() { return folderPath; }
    public int getDepth() { return depth; }
    public long getEnteredAtMs() { return enteredAtMs; }
    public long getExitedAtMs() { return exitedAtMs; }
    public long getDurationMs() { return Math.max(0, exitedAtMs - enteredAtMs); }
    public int getFilesFound() { return filesFound; }
}
