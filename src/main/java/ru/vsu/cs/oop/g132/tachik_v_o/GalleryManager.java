package ru.vsu.cs.oop.g132.tachik_v_o;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GalleryManager {

    private final List<PhotoInfo> photos = new ArrayList<>();
    private final Map<String, TagBinding> bindings = new LinkedHashMap<>();
    private final GalleryDfsWalker walker = new GalleryDfsWalker();
    private final JsonCodec codec = new JsonCodec();
    private List<TraversalLogEntry> lastTraversalLogs = new ArrayList<>();

    public List<PhotoInfo> getPhotos() { return photos; }
    public List<TraversalLogEntry> getLastTraversalLogs() { return lastTraversalLogs; }

    public void bindTagToFolder(String tag, String folder, String description) {
        String key = tag.trim().toLowerCase();
        bindings.put(key, new TagBinding(key, folder, description));
    }

    public Map<String, TagBinding> getBindings() { return bindings; }

    public void scanFolderDfs(String sourceFolder) throws IOException {
        File root = new File(sourceFolder);
        if (!root.exists() || !root.isDirectory()) {
            throw new IOException("Папка не найдена: " + sourceFolder);
        }

        GalleryDfsWalker.WalkResult result = walker.walkDfs(root);
        lastTraversalLogs = result.logs;

        Map<String, PhotoInfo> hashToOriginal = new LinkedHashMap<>();
        for (PhotoInfo existing : photos) {
            if (!existing.isDuplicate()) {
                hashToOriginal.put(existing.getHash(), existing);
            }
        }

        for (File f : result.files) {
            if (findByPath(f.getAbsolutePath()) != null) continue;
            long size = f.length();
            Date date = new Date(f.lastModified());
            String hash = computeHash(f);

            PhotoInfo info = new PhotoInfo(
                    UUID.randomUUID().toString().substring(0, 8),
                    f.getAbsolutePath(),
                    f.getName(),
                    size,
                    hash,
                    date
            );
            PhotoInfo orig = hashToOriginal.get(hash);
            if (orig != null) {
                info.setDuplicate(true);
                info.setDuplicateOfId(orig.getId());
            } else {
                hashToOriginal.put(hash, info);
            }
            photos.add(info);
        }
    }

    public boolean addTagToPhoto(String idOrName, String tag) {
        PhotoInfo p = findPhoto(idOrName);
        if (p == null) return false;
        p.addTag(tag);
        return true;
    }

    public boolean setRating(String idOrName, int rating) {
        PhotoInfo p = findPhoto(idOrName);
        if (p == null) return false;
        p.setRating(rating);
        return true;
    }

    public List<PhotoInfo> filterPhotos(String requiredTag, Integer minRating, Long minSizeBytes, Boolean onlyDuplicates) {
        List<PhotoInfo> out = new ArrayList<>();
        for (PhotoInfo p : photos) {
            if (requiredTag != null && !requiredTag.isBlank() && !p.hasTag(requiredTag)) continue;
            if (minRating != null && p.getRating() < minRating) continue;
            if (minSizeBytes != null && p.getSize() < minSizeBytes) continue;
            if (onlyDuplicates != null && p.isDuplicate() != onlyDuplicates) continue;
            out.add(p);
        }
        return out;
    }

    public int uploadPhotosByTagToFolder(String tag, String explicitFolderOrNull) throws IOException {
        String key = tag.trim().toLowerCase();
        TagBinding binding = bindings.get(key);
        String targetPath = (explicitFolderOrNull != null && !explicitFolderOrNull.isBlank())
                ? explicitFolderOrNull
                : (binding != null ? binding.getTargetFolder() : null);
        if (targetPath == null || targetPath.isBlank()) {
            throw new IOException("Для ярлыка '" + key + "' не задана папка загрузки.");
        }

        File targetDir = new File(targetPath);
        if (!targetDir.exists()) targetDir.mkdirs();

        int count = 0;
        for (PhotoInfo p : photos) {
            if (p.hasTag(key) && !p.isDuplicate()) {
                File src = new File(p.getPath());
                if (src.exists()) {
                    copyFile(src, new File(targetDir, p.getFileName()));
                    count++;
                }
            }
        }
        return count;
    }

    public void saveToJsonFile(File jsonFile) throws IOException {
        String json = codec.toJson(photos, bindings);
        if (jsonFile.getParentFile() != null && !jsonFile.getParentFile().exists()) {
            jsonFile.getParentFile().mkdirs();
        }
        try (FileOutputStream out = new FileOutputStream(jsonFile)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    public void loadFromJsonFile(File jsonFile) throws IOException {
        if (!jsonFile.exists()) return;
        byte[] bytes;
        try (FileInputStream in = new FileInputStream(jsonFile)) {
            bytes = in.readAllBytes();
        }
        JsonCodec.DecodedState state = codec.fromJson(new String(bytes, StandardCharsets.UTF_8));
        photos.clear();
        photos.addAll(state.photos);
        bindings.clear();
        bindings.putAll(state.bindings);
    }

    private PhotoInfo findByPath(String path) {
        for (PhotoInfo p : photos) {
            if (p.getPath().equalsIgnoreCase(path)) return p;
        }
        return null;
    }

    private PhotoInfo findPhoto(String idOrName) {
        for (PhotoInfo p : photos) {
            if (p.getId().equals(idOrName) || p.getFileName().equalsIgnoreCase(idOrName)) return p;
        }
        return null;
    }

    private String computeHash(File f) throws IOException {
        long sum = 0;
        int first = -1, last = -1, idx = 0;
        try (FileInputStream in = new FileInputStream(f)) {
            int b;
            while ((b = in.read()) != -1) {
                if (idx == 0) first = b;
                last = b;
                sum = sum * 31 + b;
                idx++;
            }
        }
        return f.length() + "_" + first + "_" + last + "_" + sum;
    }

    private void copyFile(File src, File dest) throws IOException {
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        }
    }
}
