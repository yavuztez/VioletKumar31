package xyz.ismetadalar.violetKumar;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import xyz.ismetadalar.violetKumar.GUI.KumarGUI;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class Main extends JavaPlugin implements PluginMessageListener {

    private static Main instance;
    private KumarGUI kumarGUI;
    private AnimationManager animationManager;

    // İstekler (Kime istek atıldı -> Kim attı)
    public final HashMap<UUID, UUID> invites = new HashMap<>();
    // Aktif devam eden 1v1 maçlar
    public final List<GameSession> activeSessions = new ArrayList<>();

    @Override
    public void onEnable() {
        instance = this;
        animationManager = new AnimationManager(this);
        kumarGUI = new KumarGUI();
        Bukkit.getPluginManager().registerEvents(kumarGUI, this);
        getCommand("kumar").setExecutor(new KumarCommand());

        Bukkit.getMessenger().registerIncomingPluginChannel(this, "TeyyappinGui", this);
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, "Teyyap");

        getLogger().info("VioletKumar 1v1 aktif edildi!");
    }

    public static Main getInstance() { return instance; }
    public AnimationManager getAnimationManager() { return animationManager; }
    public KumarGUI getKumarGUI() { return kumarGUI; }

    public GameSession getSession(Player player) {
        for (GameSession session : activeSessions) {
            if (session.hasPlayer(player)) return session;
        }
        return null;
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] bytes) {
        if (channel.equals("TeyyappinGui")) {
            ByteBuf buf = Unpooled.wrappedBuffer(bytes);
            if (buf.readableBytes() < 2) return;
            short len = buf.readShort();
            if (buf.readableBytes() < len) return;
            byte[] st = new byte[len];
            buf.readBytes(st);
            String receivedData = new String(st, StandardCharsets.UTF_8);

            if (receivedData.contains("Kumar Sayı Seçimi")) {
                if (receivedData.contains("submit###")) {
                    String[] parts = receivedData.split("submit###");
                    if (parts.length > 1) {
                        try {
                            int sayi = Integer.parseInt(parts[1]);
                            if (sayi < 100 || sayi > 250) {
                                player.sendMessage("§6Violet§fNetwork §7§l> §cLütfen 100 ile 250 arasında bir sayı girin!");
                                return;
                            }

                            // Oyuncunun bulunduğu maçı buluyoruz
                            GameSession session = getSession(player);
                            if (session != null) {
                                if (session.p1.getUniqueId().equals(player.getUniqueId())) session.p1Sayi = sayi;
                                else session.p2Sayi = sayi;

                                player.sendMessage("§aSayın kaydedildi. Rakibin bekleniyor...");

                                // Eğer ikisi de sayısını girdiyse ortak menüyü aç!
                                if (session.p1Sayi != 0 && session.p2Sayi != 0) {
                                    Bukkit.getScheduler().runTask(this, () -> kumarGUI.openSharedGUI(session));
                                }
                            }
                        } catch (NumberFormatException e) {
                            player.sendMessage("§6Violet§fNetwork §7§l> §cGeçersiz bir sayı girdin!");
                        }
                    }
                } else if (receivedData.contains("cancel")) {
                    GameSession session = getSession(player);
                    if (session != null) {
                        session.p1.sendMessage("§c" + player.getName() + " kumar oynamaktan vazgeçti. Maç iptal edildi.");
                        session.p2.sendMessage("§c" + player.getName() + " kumar oynamaktan vazgeçti. Maç iptal edildi.");
                        activeSessions.remove(session);
                    }
                }
            }
        }
    }
}