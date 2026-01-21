package dev.hytable.hytables.gui;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.hytable.hytables.jobs.JobDefinition;
import dev.hytable.hytables.utils.DataManager;
import dev.hytable.hytables.utils.LanguageManager;

import javax.annotation.Nonnull;
import java.util.List;

public class JobGUI extends InteractiveCustomUIPage<JobGUI.JobData> {

    public static class JobData {
        public String jobId;
        public JobData(String jobId) { this.jobId = jobId; }
    }

    @Nonnull
    @Override
    public String getDocumentPath() {
        return "Pages/Jobs.ui";
    }

    @Nonnull
    @Override
    public CustomPageLifetime getLifetime() {
        return CustomPageLifetime.Unique;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref,
                      @Nonnull UICommandBuilder builder,
                      @Nonnull UIEventBuilder eventBuilder,
                      @Nonnull Store<EntityStore> store,
                      @Nonnull JobData data) {

        // Player
        PlayerRef player = (PlayerRef) store.getComponent(ref, PlayerRef.getComponentType());
        if (player == null) return;

        String uuid = player.getUuid().toString();
        DataManager.UserData user = DataManager.getInstance().getUser(uuid);
        String currentJob = (user != null && user.job != null) ? user.job : "none";

        // Jobs list (from jobs.yml)
        List<JobDefinition> jobs = DataManager.getInstance().getJobRegistry().getAll();

        // Build rows
        for (int i = 0; i < jobs.size(); i++) {
            JobDefinition def = jobs.get(i);

            // Append a row
            builder.append("#JobList", "Pages/JobEntry.ui");

            String row = "#JobList[" + i + "]";

            builder.set(row + "#JobName.Text", def.name);
            builder.set(row + "#JobDesc.Text", def.desc);

            // Rate text (language.yml: jobs.rate-format)
            String rateTxt = LanguageManager.getRaw("jobs.rate-format", "%price%");
            rateTxt = rateTxt.replace("%price%", String.format("%.2f", def.pay));
            builder.set(row + "#JobRate.Text", rateTxt);

            boolean isCurrent = currentJob.equalsIgnoreCase(def.id);

            if (isCurrent) {
                builder.set(row + "#SelectButton.Visible", false);
                builder.set(row + "#SelectedButton.Visible", true);
                builder.set(row + "#SelectedButton.Text", LanguageManager.getRaw("gui.current", "Current"));
            } else {
                builder.set(row + "#SelectButton.Visible", true);
                builder.set(row + "#SelectedButton.Visible", false);
                builder.set(row + "#SelectButton.Text", LanguageManager.getRaw("gui.select", "Select"));

                eventBuilder.addEventBinding(
                        CustomUIEventBindingType.Activating,
                        row + "#SelectButton",
                        EventData.of("JobId", def.id)
                );
            }
        }

        // Close
        eventBuilder.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#CloseButton",
                EventData.of("JobId", "CLOSE")
        );
    }

    @Override
    public void handleEvent(@Nonnull Ref<EntityStore> ref,
                            @Nonnull Store<EntityStore> store,
                            @Nonnull JobData data) {

        if (data == null || data.jobId == null) return;

        PlayerRef player = (PlayerRef) store.getComponent(ref, PlayerRef.getComponentType());
        if (player == null) return;

        if ("CLOSE".equalsIgnoreCase(data.jobId)) {
            this.close();
            return;
        }

        String uuid = player.getUuid().toString();
        DataManager.UserData user = DataManager.getInstance().getUser(uuid);
        if (user == null) return;

        // Validate job exists
        JobDefinition def = DataManager.getInstance().getJobRegistry().getById(data.jobId);
        if (def == null) return;

        user.job = def.id;
        DataManager.getInstance().saveUser(uuid);

        // Re-open to refresh UI state
        this.open(player, new JobData(def.id));
    }
}
