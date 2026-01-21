package dev.hytable.hytables.jobs;

import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@SuppressWarnings("unchecked")
public class JobConfig {

    public static Map<String, JobDefinition> load(File file) {
        if (!file.exists()) return new LinkedHashMap<>();

        Yaml yaml = new Yaml();
        try (InputStream in = new FileInputStream(file)) {
            Object rootObj = yaml.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            if (!(rootObj instanceof Map)) return new LinkedHashMap<>();

            Map<String, Object> root = (Map<String, Object>) rootObj;
            Object jobsObj = root.get("jobs");
            if (!(jobsObj instanceof Map)) return new LinkedHashMap<>();

            Map<String, Object> jobsMap = (Map<String, Object>) jobsObj;

            // LinkedHashMap keeps YAML order (for GUI ordering)
            Map<String, JobDefinition> out = new LinkedHashMap<>();

            for (Map.Entry<String, Object> e : jobsMap.entrySet()) {
                String id = e.getKey().toLowerCase(Locale.ROOT).trim();
                if (!(e.getValue() instanceof Map)) continue;

                Map<String, Object> def = (Map<String, Object>) e.getValue();
                String display = asString(def.get("display"), id);
                String description = asString(def.get("description"), "");
                double rate = asDouble(def.get("rate"), 0.0);

                out.put(id, new JobDefinition(id, display, description, rate));
            }

            return out;
        } catch (Exception ex) {
            ex.printStackTrace();
            return new LinkedHashMap<>();
        }
    }

    private static String asString(Object v, String dflt) {
        return v == null ? dflt : String.valueOf(v);
    }

    private static double asDouble(Object v, double dflt) {
        if (v == null) return dflt;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try { return Double.parseDouble(String.valueOf(v)); }
        catch (Exception ignored) { return dflt; }
    }
}
