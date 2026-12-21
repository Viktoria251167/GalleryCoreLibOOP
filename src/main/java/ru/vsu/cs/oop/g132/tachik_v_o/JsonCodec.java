package ru.vsu.cs.oop.g132.tachik_v_o;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonCodec {

    public String toJson(List<PhotoInfo> photos, Map<String, TagBinding> bindings) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"photos\": [\n");
        for (int i = 0; i < photos.size(); i++) {
            PhotoInfo p = photos.get(i);
            sb.append("    {")
                    .append("\"id\":\"").append(escape(p.getId())).append("\",")
                    .append("\"path\":\"").append(escape(p.getPath())).append("\",")
                    .append("\"fileName\":\"").append(escape(p.getFileName())).append("\",")
                    .append("\"size\":").append(p.getSize()).append(",")
                    .append("\"hash\":\"").append(escape(p.getHash())).append("\",")
                    .append("\"dateMs\":").append(p.getDate() != null ? p.getDate().getTime() : 0L).append(",")
                    .append("\"rating\":").append(p.getRating()).append(",")
                    .append("\"duplicate\":").append(p.isDuplicate()).append(",")
                    .append("\"duplicateOfId\":").append(p.getDuplicateOfId() == null ? "null" : "\"" + escape(p.getDuplicateOfId()) + "\"").append(",")
                    .append("\"tags\":").append(listToJson(p.getTags()))
                    .append("}");
            if (i + 1 < photos.size()) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n  \"bindings\": [\n");
        List<TagBinding> bindingList = new ArrayList<>(bindings.values());
        for (int i = 0; i < bindingList.size(); i++) {
            TagBinding b = bindingList.get(i);
            sb.append("    {")
                    .append("\"tag\":\"").append(escape(b.getTag())).append("\",")
                    .append("\"targetFolder\":\"").append(escape(b.getTargetFolder())).append("\",")
                    .append("\"description\":\"").append(escape(b.getDescription())).append("\"")
                    .append("}");
            if (i + 1 < bindingList.size()) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n}");
        return sb.toString();
    }

    public static class DecodedState {
        public final List<PhotoInfo> photos = new ArrayList<>();
        public final Map<String, TagBinding> bindings = new LinkedHashMap<>();
    }

    public DecodedState fromJson(String json) {
        DecodedState state = new DecodedState();
        if (json == null || json.isBlank()) return state;

        String photosSection = extractArraySection(json, "\"photos\"");
        for (String obj : splitTopObjects(photosSection)) {
            String id = readString(obj, "id");
            String path = readString(obj, "path");
            String fileName = readString(obj, "fileName");
            long size = readLong(obj, "size");
            String hash = readString(obj, "hash");
            long dateMs = readLong(obj, "dateMs");
            int rating = (int) readLong(obj, "rating");
            boolean dup = readBoolean(obj, "duplicate");
            String dupOf = readNullableString(obj, "duplicateOfId");
            List<String> tags = readStringArray(obj, "tags");

            PhotoInfo p = new PhotoInfo(id, path, fileName, size, hash, new Date(dateMs));
            p.setRating(rating);
            p.setDuplicate(dup);
            p.setDuplicateOfId(dupOf);
            p.setTags(tags);
            state.photos.add(p);
        }

        String bindingsSection = extractArraySection(json, "\"bindings\"");
        for (String obj : splitTopObjects(bindingsSection)) {
            String tag = readString(obj, "tag");
            String folder = readString(obj, "targetFolder");
            String desc = readString(obj, "description");
            if (!tag.isEmpty()) {
                state.bindings.put(tag.toLowerCase(), new TagBinding(tag, folder, desc));
            }
        }
        return state;
    }

    private String listToJson(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escape(list.get(i))).append("\"");
        }
        return sb.append("]").toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\");
    }

    private String extractArraySection(String json, String key) {
        int k = json.indexOf(key);
        if (k < 0) return "";
        int start = json.indexOf('[', k);
        if (start < 0) return "";
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) return json.substring(start + 1, i);
            }
        }
        return "";
    }

    private List<String> splitTopObjects(String section) {
        List<String> res = new ArrayList<>();
        int depth = 0, start = -1;
        boolean inStr = false, esc = false;
        for (int i = 0; i < section.length(); i++) {
            char c = section.charAt(i);
            if (esc) { esc = false; continue; }
            if (c == '\\' && inStr) { esc = true; continue; }
            if (c == '"') inStr = !inStr;
            if (inStr) continue;
            if (c == '{') { if (depth == 0) start = i; depth++; }
            else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    res.add(section.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return res;
    }

    private String readString(String obj, String key) {
        String s = readNullableString(obj, key);
        return s == null ? "" : s;
    }

    private String readNullableString(String obj, String key) {
        String token = "\"" + key + "\":";
        int idx = obj.indexOf(token);
        if (idx < 0) return null;
        int i = idx + token.length();
        while (i < obj.length() && Character.isWhitespace(obj.charAt(i))) i++;
        if (obj.startsWith("null", i)) return null;
        if (i >= obj.length() || obj.charAt(i) != '"') return null;
        i++;
        StringBuilder sb = new StringBuilder();
        boolean esc = false;
        for (; i < obj.length(); i++) {
            char c = obj.charAt(i);
            if (esc) { sb.append(c); esc = false; }
            else if (c == '\\') esc = true;
            else if (c == '"') break;
            else sb.append(c);
        }
        return unescape(sb.toString());
    }

    private long readLong(String obj, String key) {
        String token = "\"" + key + "\":";
        int idx = obj.indexOf(token);
        if (idx < 0) return 0L;
        int i = idx + token.length();
        while (i < obj.length() && !Character.isDigit(obj.charAt(i)) && obj.charAt(i) != '-') i++;
        int start = i;
        while (i < obj.length() && (Character.isDigit(obj.charAt(i)) || obj.charAt(i) == '-')) i++;
        if (start == i) return 0L;
        return Long.parseLong(obj.substring(start, i));
    }

    private boolean readBoolean(String obj, String key) {
        String token = "\"" + key + "\":";
        int idx = obj.indexOf(token);
        if (idx < 0) return false;
        return obj.substring(idx + token.length()).trim().startsWith("true");
    }

    private List<String> readStringArray(String obj, String key) {
        List<String> list = new ArrayList<>();
        String arr = extractArraySection(obj, "\"" + key + "\"");
        int i = 0;
        while (i < arr.length()) {
            int q1 = arr.indexOf('"', i);
            if (q1 < 0) break;
            StringBuilder sb = new StringBuilder();
            boolean esc = false;
            int j = q1 + 1;
            for (; j < arr.length(); j++) {
                char c = arr.charAt(j);
                if (esc) { sb.append(c); esc = false; }
                else if (c == '\\') esc = true;
                else if (c == '"') break;
                else sb.append(c);
            }
            list.add(unescape(sb.toString()));
            i = j + 1;
        }
        return list;
    }
}
