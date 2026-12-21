package ru.vsu.cs.oop.g132.tachik_v_o;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PhotoInfo {
    private String id;
    private String path;
    private String fileName;
    private long size;
    private String hash;
    private Date date;
    private int rating;
    private boolean duplicate;
    private String duplicateOfId;
    private List<String> tags = new ArrayList<>();

    public PhotoInfo(String id, String path, String fileName, long size, String hash, Date date) {
        this.id = id;
        this.path = path;
        this.fileName = fileName;
        this.size = size;
        this.hash = hash;
        this.date = date;
    }

    public String getId() { return id; }
    public String getPath() { return path; }
    public String getFileName() { return fileName; }
    public long getSize() { return size; }
    public String getHash() { return hash; }
    public Date getDate() { return date; }
    public int getRating() { return rating; }
    public boolean isDuplicate() { return duplicate; }
    public String getDuplicateOfId() { return duplicateOfId; }
    public List<String> getTags() { return tags; }

    public void setPath(String path) { this.path = path; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public void setSize(long size) { this.size = size; }
    public void setHash(String hash) { this.hash = hash; }
    public void setDate(Date date) { this.date = date; }
    public void setRating(int rating) { this.rating = rating; }
    public void setDuplicate(boolean duplicate) { this.duplicate = duplicate; }
    public void setDuplicateOfId(String duplicateOfId) { this.duplicateOfId = duplicateOfId; }
    public void setTags(List<String> tags) { this.tags = tags != null ? tags : new ArrayList<>(); }

    public void addTag(String tag) {
        String clean = tag == null ? "" : tag.trim().toLowerCase();
        if (!clean.isEmpty() && !tags.contains(clean)) {
            tags.add(clean);
        }
    }

    public boolean hasTag(String tag) {
        return tag != null && tags.contains(tag.trim().toLowerCase());
    }
}
