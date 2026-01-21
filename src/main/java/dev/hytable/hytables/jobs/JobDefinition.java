package dev.hytable.hytables.jobs;

import java.util.Locale;
import java.util.Map;

public class JobDefinition {
    public final String id;
    public final String name;
    public final String desc;
    public final double pay;
    public final String type;

    // Optional trigger config loaded from jobs.yml.
    // Keys like "break_block", "place_block", "walk", "kill", etc.
    private final Map<String, Object> triggers;

    public JobDefinition() {
        this("none", "None", "", 0.0, "NONE", null);
    }

    public JobDefinition(String id, String name, String desc, double pay, String type) {
        this(id, name, desc, pay, type, null);
    }

    public JobDefinition(String id, String name, String desc, double pay, String type, Map<String, Object> triggers) {
        this.id = id == null ? "none" : id.toLowerCase(Locale.ROOT).trim();
        this.name = name == null ? this.id : name;
        this.desc = desc == null ? "" : desc;
        this.pay = pay;
        this.type = type == null ? "NONE" : type;
        this.triggers = triggers;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> trigger(String key) {
        if (key == null || triggers == null) return null;
        Object v = triggers.get(key);
        return (v instanceof Map) ? (Map<String, Object>) v : null;
    }
}
