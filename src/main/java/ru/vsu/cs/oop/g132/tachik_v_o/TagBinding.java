package ru.vsu.cs.oop.g132.tachik_v_o;

public class TagBinding {
    private String tag;
    private String targetFolder;
    private String description;

    public TagBinding(String tag, String targetFolder, String description) {
        this.tag = tag.trim().toLowerCase();
        this.targetFolder = targetFolder;
        this.description = description;
    }

    public String getTag() { return tag; }
    public String getTargetFolder() { return targetFolder; }
    public String getDescription() { return description; }
    public void setTargetFolder(String targetFolder) { this.targetFolder = targetFolder; }
    public void setDescription(String description) { this.description = description; }
}
