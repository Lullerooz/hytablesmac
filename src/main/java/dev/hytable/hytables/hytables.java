package dev.hytable.hytables;

import com.hypixel.hytale.component.ComponentRegistryProxy;
import com.hypixel.hytale.component.system.ISystem;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.event.events.ShutdownEvent;
import com.hypixel.hytale.server.core.event.events.player.AddPlayerToWorldEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.server.OpenCustomUIInteraction;
import com.hypixel.hytale.assetstore.AssetExtraInfo;

import dev.hytable.hytables.commands.*;
import dev.hytable.hytables.events.AfkSystem;
import dev.hytable.hytables.events.RegionProtectionSystem;
import dev.hytable.hytables.events.SpawnTeleportEvent;
import dev.hytable.hytables.listeners.ChatListener;
import dev.hytable.hytables.listeners.CrateListeners;
import dev.hytable.hytables.listeners.JoinMessageListener;
import dev.hytable.hytables.shop.ShopManager;
import dev.hytable.hytables.utils.*;

import javax.annotation.Nonnull;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class hytables extends JavaPlugin {

    public hytables(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        MobListManager.getInstance().loadMobs(this);
        DataManager.getInstance().loadConfig();

        registerInteractions();
        LanguageManager.getInstance().load();

        dev.hytable.hytables.holograms.HologramSerializer.loadAll();
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.HologramCommand());
        ShopManager.getInstance().loadShops();

        getCommandRegistry().registerCommand(new RegionCommands.RgCommand());
        getCommandRegistry().registerCommand(new SummonCommand());
        getCommandRegistry().registerCommand(new KillAllCommand("killall"));
        getCommandRegistry().registerCommand(new KillAllCommand("kill"));
        getCommandRegistry().registerCommand(new CoreCommand("hytable"));
        getCommandRegistry().registerCommand(new SpawnCommands.SetSpawnCommand());
        getCommandRegistry().registerCommand(new SpawnCommands.SpawnCommand());
        getCommandRegistry().registerCommand(new WarpCommands.SetWarpCommand());
        getCommandRegistry().registerCommand(new WarpCommands.DelWarpCommand());
        getCommandRegistry().registerCommand(new WarpCommands.WarpCommand());
        getCommandRegistry().registerCommand(new MultiWorldCommand());
        getCommandRegistry().registerCommand(new HomeCommands.SetHomeCommand());
        getCommandRegistry().registerCommand(new HomeCommands.HomeCommand());
        getCommandRegistry().registerCommand(new SetupCommand("hytablesetup"));
        getCommandRegistry().registerCommand(new SetupCommand("xqsetup"));
        getCommandRegistry().registerCommand(new SetupCommand("xqconfig"));
        getCommandRegistry().registerCommand(new SetupCommand("xqcore"));
        getCommandRegistry().registerCommand(new SetupCommand("hytables"));
        getCommandRegistry().registerCommand(new SetupCommand("hytableconfig"));
        getCommandRegistry().registerCommand(new SetupCommand("config"));
        getCommandRegistry().registerCommand(new HomeCommands.DelHomeCommand("delhome"));
        getCommandRegistry().registerCommand(new HomeCommands.DelHomeCommand("deletehome"));
        getCommandRegistry().registerCommand(new HomeCommands.HomesCommand());
        getCommandRegistry().registerCommand(new TpaCommands.TpaCommand());
        getCommandRegistry().registerCommand(new TpaCommands.TpaHereCommand());
        getCommandRegistry().registerCommand(new TpaCommands.TpAcceptCommand());
        getCommandRegistry().registerCommand(new TpaCommands.TpDenyCommand());
        getCommandRegistry().registerCommand(new KitCommands.KitCommand("kit"));
        getCommandRegistry().registerCommand(new KitCommands.KitCommand("kits"));
        getCommandRegistry().registerCommand(new RankCommands.RankCommand("perm"));
        getCommandRegistry().registerCommand(new RankCommands.RankCommand("perms"));
        getCommandRegistry().registerCommand(new RankCommands.RankCommand("ranks"));
        getCommandRegistry().registerCommand(new RankCommands.RankCommand("rank"));
        getCommandRegistry().registerCommand(new RankCommands.RankCommand("group"));
        getCommandRegistry().registerCommand(new RankCommands.RankCommand("groups"));
        getCommandRegistry().registerCommand(new MsgCommands.MsgCommand());
        getCommandRegistry().registerCommand(new MsgCommands.IgnoreCommand());
        getCommandRegistry().registerCommand(new MsgCommands.MsgToggleCommand());
        getCommandRegistry().registerCommand(new BackCommand());
        getCommandRegistry().registerCommand(new NPCCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.RtpCommand("rtp"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.RtpCommand("randomtp"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.RtpCommand("randomteleport"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.EconomyCommands.BalCommand("bal"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.EconomyCommands.BalCommand("balance"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.EconomyCommands.BalCommand("money"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.EconomyCommands.BalCommand("cash"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.EconomyCommands.EcoCommand("eco"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.EconomyCommands.EcoCommand("economy"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.EconomyCommands.PayCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.ShopCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.BlockParticleCommand("bp"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.BlockParticleCommand("blockparticle"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.BlockParticleCommand("blockparticles"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.GameruleCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.CrateCommands("crates"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.CrateCommands("crate"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.AdminCrateCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.AutoRtpCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.JobCommand("job"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.JobCommand("jobs"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.AuctionCommand("ah"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.AuctionCommand("auctions"));
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.AuctionCommand("auction"));

        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.InfoCommands.StoreCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.InfoCommands.KeysCommand());
        getCommandRegistry().registerCommand(new dev.hytable.hytables.commands.InfoCommands.DiscordCommand());

        HytaleServer.get().getEventBus().register(EventPriority.NORMAL, PlayerChatEvent.class, (String) null, new ChatListener());

        SpawnTeleportEvent spawnEvent = new SpawnTeleportEvent(DataManager.getInstance());

        if (DataManager.getInstance().isRanksEnabled()) {
            PermissionsModule.get().addProvider(new hytablePermissionProvider());
        } else {
            System.out.println("[hytables] Ranks system disabled in config!");
        }

        spawnEvent.registerEvents(this.getEventRegistry());
        spawnEvent.registerSystems((ComponentRegistryProxy<EntityStore>) this.getEntityStoreRegistry());

        this.getEventRegistry().registerGlobal(AddPlayerToWorldEvent.class, new JoinMessageListener());

        HytaleServer.get().getEventBus().register(ShutdownEvent.class, (ShutdownEvent event) -> {
            dev.hytable.hytables.holograms.HologramEntityUtil.despawnAll();
            System.out.println("Saving hytables data...");
            DataManager.getInstance().saveData();
        });

        new RegionProtectionSystem().register((ComponentRegistryProxy<EntityStore>) this.getEntityStoreRegistry());
        new CrateListeners().register((ComponentRegistryProxy<EntityStore>) this.getEntityStoreRegistry());
        new dev.hytable.hytables.events.JobSystems().register((ComponentRegistryProxy<EntityStore>) this.getEntityStoreRegistry());

        ((ComponentRegistryProxy<EntityStore>) this.getEntityStoreRegistry())
                .registerSystem((ISystem) new dev.hytable.hytables.events.DeathLocationSystem());

        new dev.hytable.hytables.utils.WorldBorderManager().start();
        new BlockParticleSystem().start();
        GameRuleManager.start();
        new AfkSystem().start();

        com.hypixel.hytale.server.core.universe.Universe universe = com.hypixel.hytale.server.core.universe.Universe.get();
        if (universe != null) {
            java.util.concurrent.CompletableFuture<Void> universeReady = universe.getUniverseReady();
            if (universeReady != null) {
                universeReady.thenRun(() -> {
                    try { Thread.sleep(2000L); } catch (InterruptedException e) {}
                    NPCManager.getInstance().spawnAll();
                });
            }
        }

        java.util.concurrent.Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            try {
                NPCManager.getInstance().maintainNPCs();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 1, 1, TimeUnit.SECONDS);
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            try {
                dev.hytable.hytables.utils.JobManager.getInstance().runExplorerTask();
            } catch (Exception e) { e.printStackTrace(); }
        }, 1, 1, java.util.concurrent.TimeUnit.SECONDS);
        System.out.println("[hytables] Events and commands registered.");
    }

    private void registerInteractions() {
        try {
            OpenCustomUIInteraction interaction = new OpenCustomUIInteraction();
            try {
                Field pageSupplierField = OpenCustomUIInteraction.class.getDeclaredField("customPageSupplier");
                pageSupplierField.setAccessible(true);
                pageSupplierField.set(interaction, new MyNPCInteractionSupplier());
            } catch (Exception e) {
            }

            try {
                Field idField = Interaction.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(interaction, "hytableNPC_Action");

                Field dataField = Interaction.class.getDeclaredField("data");
                dataField.setAccessible(true);
                dataField.set(interaction, new AssetExtraInfo.Data(Interaction.class, "hytableNPC_Action", null));
            } catch (Exception e) {
                System.err.println("Failed to set interaction ID via reflection");
                e.printStackTrace();
            }

            Interaction.getAssetStore().loadAssets("hytableNPC", Collections.singletonList(interaction));

            RootInteraction rootInteraction = new RootInteraction("hytableNPC", new String[]{"hytableNPC_Action"});
            rootInteraction.build();
            RootInteraction.getAssetStore().loadAssets("hytableNPC", Collections.singletonList(rootInteraction));

            System.out.println("[hytables] Registered NPC interactions.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void start() {
        System.out.println("[hytables] Server fully started!");
        DataManager.getInstance().loadData();
        new RegionVisualizer().start();
        new dev.hytable.hytables.utils.RegionMovementTask().start();
    }
}