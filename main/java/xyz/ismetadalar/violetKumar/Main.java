package xyz.ismetadalar.violetKumar;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.ismetadalar.violetKumar.GUI.KumarGUI;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class Main extends JavaPlugin implements Listener {

    private static Main instance;
    private KumarGUI kumarGUI;
    private AnimationManager animationManager;
    private Economy econ = null;

    public final HashMap<UUID, UUID> invites = new HashMap<>();
    public final List<GameSession> activeSessions = new ArrayList<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!setupEconomy()) {
            getLogger().severe("Vault bulunamadi! Plugin devre disi.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        animationManager = new AnimationManager(this);
        kumarGUI = new KumarGUI();
        Bukkit.getPluginManager().registerEvents(kumarGUI, this);
        Bukkit.getPluginManager().registerEvents(this, this);
        getCommand("kumar").setExecutor(new KumarCommand());

        getServer().getMessenger().registerOutgoingPluginChannel(this, "Teyyap");
        getServer().getMessenger().registerOutgoingPluginChannel(this, "Teyyapgui");
        getServer().getMessenger().registerOutgoingPluginChannel(this, "TeyyappinGui");
        getServer().getMessenger().registerOutgoingPluginChannel(this, "sotextgui");

        // Pusula ile AYNI pattern - her kanal ayri lambda
        getServer().getMessenger().registerIncomingPluginChannel(this, "Teyyapgui", (channel, player, bytes) -> {
            try {
                ByteBuf buf = Unpooled.wrappedBuffer(bytes);
                short len = buf.readShort();
                byte[] data = new byte[len];
                buf.readBytes(data);
                String gelenVeri = new String(data);
                getLogger().info("[KumarDebug] Kanal=Teyyapgui | Data=" + gelenVeri);
                handleMessage(player, gelenVeri);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        getServer().getMessenger().registerIncomingPluginChannel(this, "Teyyap", (channel, player, bytes) -> {
            try {
                ByteBuf buf = Unpooled.wrappedBuffer(bytes);
                short len = buf.readShort();
                byte[] data = new byte[len];
                buf.readBytes(data);
                String gelenVeri = new String(data);
                getLogger().info("[KumarDebug] Kanal=Teyyap | Data=" + gelenVeri);
                handleMessage(player, gelenVeri);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        getServer().getMessenger().registerIncomingPluginChannel(this, "TeyyappinGui", (channel, player, bytes) -> {
            try {
                ByteBuf buf = Unpooled.wrappedBuffer(bytes);
                short len = buf.readShort();
                byte[] data = new byte[len];
                buf.readBytes(data);
                String gelenVeri = new String(data);
                getLogger().info("[KumarDebug] Kanal=TeyyappinGui | Data=" + gelenVeri);
                handleMessage(player, gelenVeri);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        getServer().getMessenger().registerIncomingPluginChannel(this, "sotextgui", (channel, player, bytes) -> {
            try {
                ByteBuf buf = Unpooled.wrappedBuffer(bytes);
                short len = buf.readShort();
                byte[] data = new byte[len];
                buf.readBytes(data);
                String gelenVeri = new String(data);
                getLogger().info("[KumarDebug] Kanal=sotextgui | Data=" + gelenVeri);
                handleMessage(player, gelenVeri);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        getLogger().info("VioletKumar aktif edildi!");
    }

    private void handleMessage(Player player, String gelenVeri) {
        String[] bol = gelenVeri.split("###");
        if (bol.length < 2) return;

        if (bol[0].equals("kumar_davet")) {
            if (bol[1].equals("evet") && bol.length >= 3) {
                handleDavet(player, bol[2].trim());
            } else if (bol[1].equals("hayir")) {
                player.sendMessage(getMsg("match-cancelled-abandon").replace("%player%", player.getName()));
            }
        } else if (bol[0].equals("submit") && bol.length >= 2) {
            handleSayi(player, bol[1].trim());
        }
    }

    public static Main getInstance() { return instance; }
    public AnimationManager getAnimationManager() { return animationManager; }
    public KumarGUI getKumarGUI() { return kumarGUI; }
    public Economy getEconomy() { return econ; }

    public String getMsg(String path) {
        String prefix = getConfig().getString("messages.prefix", "&6Violet&fNetwork &7&l> ");
        String msg = getConfig().getString("messages." + path, "&cMesaj bulunamadı: " + path);
        return ChatColor.translateAlternateColorCodes('&', prefix + msg);
    }

    public String getRawMsg(String path) {
        String msg = getConfig().getString("messages." + path, "&cMesaj bulunamadı: " + path);
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }

    public void cancelSession(GameSession session, String reason) {
        session.isStarting = true;
        if (session.p1.isOnline()) { session.p1.closeInventory(); session.p1.sendMessage(reason); }
        if (session.p2.isOnline()) { session.p2.closeInventory(); session.p2.sendMessage(reason); }
        activeSessions.remove(session);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        GameSession session = getSession(e.getPlayer());
        if (session != null)
            cancelSession(session, getMsg("match-cancelled-quit").replace("%player%", e.getPlayer().getName()));
    }

    public GameSession getSession(Player player) {
        for (GameSession session : activeSessions) {
            if (session.hasPlayer(player)) return session;
        }
        return null;
    }

    private void handleDavet(Player player, String targetName) {
        if (targetName == null || targetName.isEmpty()) {
            player.sendMessage(getMsg("player-not-found"));
            return;
        }

        Player target = Bukkit.getPlayerExact(targetName);

        if (target == null || !target.isOnline()) {
            player.sendMessage(getMsg("player-not-found"));
            return;
        }
        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(getMsg("cannot-invite-self"));
            return;
        }

        invites.put(target.getUniqueId(), player.getUniqueId());
        target.sendMessage(getRawMsg("invite-sent-target-1").replace("%player%", player.getName()));
        target.sendMessage(getRawMsg("invite-sent-target-2"));
        player.sendMessage(getMsg("invite-sent-sender").replace("%player%", target.getName()));
    }

    private void handleSayi(Player player, String sayiStr) {
        GameSession session = getSession(player);
        if (session == null) return;
        try {
            int sayi = Integer.parseInt(sayiStr);
            if (sayi < 100 || sayi > 250) {
                player.sendMessage(getMsg("number-out-of-bounds"));
            } else {
                if (session.p1.getUniqueId().equals(player.getUniqueId())) session.p1Sayi = sayi;
                else session.p2Sayi = sayi;
                player.sendMessage(getMsg("number-saved"));
            }
        } catch (Exception ignored) {}

        kumarGUI.updateGUIContent(session);
        Bukkit.getScheduler().runTask(this, () -> player.openInventory(session.sharedInv));
    }
}