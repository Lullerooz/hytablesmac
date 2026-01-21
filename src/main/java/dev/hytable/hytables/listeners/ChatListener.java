package dev.hytable.hytables.listeners;

import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import dev.hytable.hytables.utils.ColorUtil;
import dev.hytable.hytables.utils.DataManager;

import java.util.function.Consumer;

public class ChatListener implements Consumer<PlayerChatEvent> {

    @Override
    public void accept(PlayerChatEvent event) {
        if (!DataManager.getInstance().isRanksEnabled()) {
            return;
        }

        String rawContent = event.getContent();

        event.setFormatter((sender, ignored) -> {

            String uuid = sender.getUuid().toString();
            DataManager.Rank rank = DataManager.getInstance().getPlayerRank(uuid);

            String finalContent;
            if (DataManager.getInstance().hasPermission(uuid, "hytables.chatcolors")) {
                finalContent = rawContent;
            } else {
                finalContent = ColorUtil.stripColor(rawContent);
            }

            String format = rank.chatFormat;
            String prefix = rank.prefix;
            String player = sender.getUsername();

            String formatted = format
                    .replace("%prefix%", prefix)
                    .replace("%player%", player)
                    .replace("%message%", finalContent);

            return ColorUtil.colorize(formatted);
        });
    }
}