package dev.hytable.hytables.utils;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import dev.hytable.hytables.jobs.JobDefinition;
import dev.hytable.hytables.jobs.JobRegistry;
import dev.hytable.hytables.utils.DataManager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central payout logic.
 *
 * New model:
 * - Jobs are defined in jobs.yml
 * - Each job declares a set of trigger keys (e.g. break_block, place_block, walk)
 * - Systems emit trigger keys when actions happen
 * - If the player's selected job has that trigger, they get paid job.rate
 */
public class JobManager {

    private static JobManager instance;

    public static JobManager getInstance() {
        if (instance == null) instance = new JobManager();
        return instance;
    }

    private static class EarningSession {
        long windowStart;
        double amount;
        EarningSession(long start, double amount) { this.windowStart = start; this.amount = amount; }
    }

    // Rate limiter per player: max $1 per 5 seconds (same as your previous code)
    private final Map<UUID, EarningSession> earnings = new ConcurrentHashMap<>();

    /**
     * Preferred entry point for all systems.
     */
    public void handleTrigger(PlayerRef player, String triggerKey) {
        if (player == null) return;

        String uuid = player.getUuid().toString();
        DataManager.UserData data = DataManager.getInstance().getUser(uuid);
        if (data == null) return;

        JobRegistry reg = DataManager.getInstance().getJobRegistry();
        if (reg == null) return;

        JobDefinition job = reg.getById(data.job);
        if (job == null) return;

// Check YAML triggers for this job
        Map<String, Object> trigCfg = reg.trigger(job.id, triggerKey);
        if (trigCfg == null) return;

        long now = System.currentTimeMillis();
        EarningSession session = earnings.getOrDefault(
                player.getUuid(),
                new EarningSession(now, 0)
        );

// Reset window every 5s
        if (now - session.windowStart > 5000) {
            session.windowStart = now;
            session.amount = 0;
        }


// Get rate safely (works whether you use a field or getter)
        double reward = job.pay;


        // Prevent exceeding cap
        double remaining = 1.0 - session.amount;
        if (reward > remaining) reward = remaining;
        if (reward <= 0) return;

        session.amount += reward;
        earnings.put(player.getUuid(), session);

        data.balance += reward;
        DataManager.getInstance().saveUser(uuid);
    }
    private double getJobRate(JobDefinition job) {
        // If your JobDefinition has a getter, use it.
        // If it's public field in your version, use that.
        try {
            return (double) job.getClass().getMethod("getRate").invoke(job);
        } catch (Exception ignored) {}

        try {
            return (double) job.getClass().getField("rate").get(job);
        } catch (Exception ignored) {}

        // fallback
        return 0.10;
    }

    /**
     * Backwards compatible method (older systems called this with a job name).
     * We now interpret the input as a trigger key first, and if that fails,
     * we interpret it as a job id (legacy behaviour).
     */
    public void handleAction(PlayerRef player, String requiredJobOrTrigger) {
        if (player == null) return;

        // First: treat as trigger
        handleTrigger(player, requiredJobOrTrigger);

        // Legacy fallback: if they passed "Miner"/"Builder", only pay if the player's job id matches.
        String uuid = player.getUuid().toString();
        DataManager.UserData data = DataManager.getInstance().getUser(uuid);
        if (data == null) return;

        if (requiredJobOrTrigger == null) return;
        if (!data.job.equalsIgnoreCase(requiredJobOrTrigger)) return;

        // Use the job's configured rate
        JobRegistry reg = DataManager.getInstance().getJobRegistry();
        JobDefinition job = reg != null ? reg.getById(data.job) : null;
        if (job == null) return;

        long now = System.currentTimeMillis();
        EarningSession session = earnings.getOrDefault(player.getUuid(), new EarningSession(now, 0));

        if (now - session.windowStart > 5000) {
            session.windowStart = now;
            session.amount = 0;
        }
        if (session.amount >= 1.0) {
            earnings.put(player.getUuid(), session);
            return;
        }

        double reward = job.pay;
        double remaining = 1.0 - session.amount;
        if (reward > remaining) reward = remaining;
        if (reward <= 0) return;

        session.amount += reward;
        earnings.put(player.getUuid(), session);

        data.balance += reward;
        DataManager.getInstance().saveUser(uuid);
    }

    /**
     * Traveler/Walk payout runner (keep if you already schedule it somewhere).
     * Emits "walk" trigger for every player in every world periodically.
     */
    public void runExplorerTask() {
        for (World world : Universe.get().getWorlds().values()) {
            world.execute(() -> {
                for (PlayerRef p : world.getPlayerRefs()) {
                    if (p == null || !p.isValid() || p.getReference() == null) continue;
                    handleTrigger(p, "walk");
                }
            });
        }
    }
}
