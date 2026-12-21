package ru.vsu.cs.oop.g132.tachik_v_o;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class GalleryDfsWalker {

    public static class WalkResult {
        public final List<File> files = new ArrayList<>();
        public final List<TraversalLogEntry> logs = new ArrayList<>();
    }

    public WalkResult walkDfs(File root) {
        WalkResult result = new WalkResult();
        if (root != null && root.exists() && root.isDirectory()) {
            dfs(root, 0, result);
        }
        return result;
    }

    private void dfs(File folder, int depth, WalkResult result) {
        TraversalLogEntry entry = new TraversalLogEntry(folder.getAbsolutePath(), depth, System.currentTimeMillis());
        File[] children = folder.listFiles();
        int countHere = 0;

        if (children != null) {
            for (File child : children) {
                if (child.isDirectory()) {
                    dfs(child, depth + 1, result);
                } else if (child.isFile() && isPhoto(child.getName())) {
                    result.files.add(child);
                    countHere++;
                }
            }
        }

        entry.finish(System.currentTimeMillis(), countHere);
        result.logs.add(entry);
    }

    private boolean isPhoto(String name) {
        String s = name.toLowerCase();
        return s.endsWith(".jpg") || s.endsWith(".jpeg") || s.endsWith(".png");
    }
}
