package dev.hytable.hytables.jobs;

import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class JobRegistry {

    private final File jobsFile;
    private final Yaml yaml;
    private final List<JobDefinition> jobs = new ArrayList<>();
    // jobId -> (triggerKey -> triggerConfigMap)
    private final Map<String, JobDefinition> byId = new HashMap<>();

    // jobId -> (triggerKey -> triggerConfig)
    private final Map<String, Map<String, Map<String, Object>>> triggers = new HashMap<>();

    public JobRegistry(File rootFolder, Yaml yaml) {
        this.yaml = yaml;
        this.jobsFile = new File(rootFolder, "jobs.yml");
    }

    public void loadOrCreateDefaults() {
        if (!jobsFile.exists()) {
            writeDefaultFile();
        }
    }

    public Map<String, Map<String, Object>> trigger(String jobId) {
        if (jobId == null) return null;
        return triggers.get(jobId.toLowerCase(Locale.ROOT));
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> trigger(String jobId, String key) {
        if (jobId == null || key == null) return null;
        Map<String, Map<String, Object>> byKey = triggers.get(jobId.toLowerCase(Locale.ROOT));
        if (byKey == null) return null;
        return byKey.get(key.toLowerCase(Locale.ROOT));
    }


    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        jobs.clear();
        byId.clear();
        triggers.clear();

        if (!jobsFile.exists()) return;

        try (FileInputStream fis = new FileInputStream(jobsFile)) {
            Object loaded = yaml.load(fis);
            if (!(loaded instanceof Map)) return;

            Map<String, Object> root = (Map<String, Object>) loaded;
            Object jobsObj = root.get("jobs");
            if (!(jobsObj instanceof List)) return;

            List<?> list = (List<?>) jobsObj;

            for (Object entryObj : list) {
                if (!(entryObj instanceof Map)) continue;

                Map<?, ?> m = (Map<?, ?>) entryObj;

                String id = str(m.get("id")).toLowerCase(Locale.ROOT).trim();
                if (id.isBlank()) continue;

                Object displayObj = m.get("display");
                String display = str(displayObj != null ? displayObj : id);

                Object descObj = m.get("description");
                String description = str(descObj != null ? descObj : "");

                double rate = num(m.get("rate"), 0.10);

                Object typeObj = m.get("type");
                String type = str(typeObj != null ? typeObj : "NONE");

                JobDefinition def = new JobDefinition(id, display, description, rate, type);
                jobs.add(def);
                byId.put(id, def);

                // ---------------------------
                // TRIGGERS (optional per job)
                // ---------------------------
                Object triggersObj = m.get("triggers");
                if (triggersObj instanceof Map) {
                    Map<String, Map<String, Object>> jobTrig = new HashMap<>();

                    Map<?, ?> trigMap = (Map<?, ?>) triggersObj;
                    for (Map.Entry<?, ?> te : trigMap.entrySet()) {
                        String key = str(te.getKey()).toLowerCase(Locale.ROOT).trim();
                        if (key.isBlank()) continue;

                        Object cfgObj = te.getValue();
                        Map<String, Object> cfg;

                        if (cfgObj instanceof Map) {
                            cfg = new HashMap<>();
                            Map<?, ?> rawCfg = (Map<?, ?>) cfgObj;
                            for (Map.Entry<?, ?> ce : rawCfg.entrySet()) {
                                cfg.put(str(ce.getKey()), ce.getValue());
                            }
                        } else {
                            // allow "triggerKey: true" or "triggerKey: 1" etc
                            cfg = new HashMap<>();
                            cfg.put("value", cfgObj);
                        }

                        jobTrig.put(key, cfg);
                    }

                    if (!jobTrig.isEmpty()) {
                        triggers.put(id, jobTrig);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asStringObjectMap(Object obj) {
        if (!(obj instanceof Map)) return null;

        Map<?, ?> raw = (Map<?, ?>) obj;
        Map<String, Object> out = new LinkedHashMap<>();

        for (Map.Entry<?, ?> en : raw.entrySet()) {
            String k = str(en.getKey());
            if (k.isBlank()) continue;
            out.put(k, en.getValue());
        }

        return out;
    }

    public List<JobDefinition> getAll() {
        return Collections.unmodifiableList(jobs);
    }

    public JobDefinition getById(String id) {
        if (id == null) return null;
        return byId.get(id.toLowerCase(Locale.ROOT));
    }

    private void writeDefaultFile() {
        try {
            jobsFile.getParentFile().mkdirs();

            // Simple human-editable YAML
            String content =
                    "jobs:\n" +
                            "  - id: miner\n" +
                            "    display: Miner\n" +
                            "    description: Earn money by breaking blocks.\n" +
                            "    rate: 0.10\n" +
                            "    type: BREAK_BLOCK\n" +
                            "  - id: builder\n" +
                            "    display: Builder\n" +
                            "    description: Earn money by placing blocks.\n" +
                            "    rate: 0.15\n" +
                            "    type: PLACE_BLOCK\n" +
                            "  - id: explorer\n" +
                            "    display: Explorer\n" +
                            "    description: Earn money by walking around.\n" +
                            "    rate: 0.05\n" +
                            "    type: WALK\n";

            try (FileWriter fw = new FileWriter(jobsFile, StandardCharsets.UTF_8)) {
                fw.write(content);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static double num(Object o, double fallback) {
        if (o == null) return fallback;
        if (o instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
