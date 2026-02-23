package xyz.ismetadalar.violetKumar;

import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.EntityItemFrame;
import net.minecraft.server.v1_8_R3.EnumDirection;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class AnimationManager implements Listener {
    private final Main plugin;
    private final Set<UUID> protectedFrames = new HashSet<>();
    private final Random random = new Random();

    public AnimationManager(Main plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void startAnimation(GameSession session) {
        Location loc = new Location(session.p1.getWorld(), 42, 79, 85);
        removeOldFrames(loc);

        int sonucSayi = random.nextInt(251) + 50;
        List<ItemStack> sequence = new ArrayList<>();
        for (int i = 0; i < 45; i++) sequence.add(getPaper(random.nextInt(251) + 50));
        sequence.set(32, getPaper(sonucSayi));

        List<ItemFrame> frames = new ArrayList<>();
        for (int i = -2; i <= 2; i++) {
            ItemFrame f = spawnInvisibleFrame(loc.clone().add(0, 0, i), BlockFace.WEST);
            if (f != null) {
                protectedFrames.add(f.getUniqueId());
                frames.add(f);
            }
        }

        session.p1.sendMessage("§eOyun Başladı! İzle...");
        session.p2.sendMessage("§eOyun Başladı! İzle...");

        new BukkitRunnable() {
            int step = 0, counter = 0, delay = 1;

            @Override
            public void run() {
                if (step < 15) delay = 1;
                else if (step < 22) delay = 3;
                else if (step < 26) delay = 8;
                else delay = 18;

                if (step >= 30) {
                    finishAnimation(session, frames, sonucSayi);
                    cancel();
                    return;
                }

                if (counter++ >= delay) {
                    counter = 0; step++;
                    session.p1.playSound(loc, Sound.NOTE_STICKS, 0.5f, 1.5f);
                    session.p2.playSound(loc, Sound.NOTE_STICKS, 0.5f, 1.5f);

                    for (int i = 0; i < frames.size(); i++) {
                        int idx = step + i;
                        if (idx < sequence.size()) frames.get(i).setItem(sequence.get(idx));
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void finishAnimation(GameSession s, List<ItemFrame> frames, int sonuc) {
        s.p1.playSound(s.p1.getLocation(), Sound.LEVEL_UP, 1f, 1f);
        s.p2.playSound(s.p2.getLocation(), Sound.LEVEL_UP, 1f, 1f);

        // KAZANMA ŞARTLARI
        boolean p1KazandiSarti = (s.p1Tahmin.equals("ALT") && sonuc < s.p1Sayi) || (s.p1Tahmin.equals("ÜST") && sonuc > s.p1Sayi);
        boolean p2KazandiSarti = (s.p2Tahmin.equals("ALT") && sonuc < s.p2Sayi) || (s.p2Tahmin.equals("ÜST") && sonuc > s.p2Sayi);

        Player winner = null;

        // EĞER İKİSİ DE KAZANIRSA -> KİM DAHA YAKINSA O ALIR
        if (p1KazandiSarti && p2KazandiSarti) {
            int p1Fark = Math.abs(sonuc - s.p1Sayi);
            int p2Fark = Math.abs(sonuc - s.p2Sayi);

            if (p1Fark < p2Fark) winner = s.p1;
            else if (p2Fark < p1Fark) winner = s.p2;
            // Farklar eşitse winner null kalır (Beraberlik)
        }
        else if (p1KazandiSarti) winner = s.p1;
        else if (p2KazandiSarti) winner = s.p2;

        // SONUCU AÇIKLAMA
        String ortakMesaj = "§7Çıkan Sayı: §e" + sonuc;

        if (winner != null) {
            Player loser = (winner.equals(s.p1)) ? s.p2 : s.p1;
            winner.sendMessage("§aTebrikler, Kazandın! " + ortakMesaj);
            loser.sendMessage("§cMaalesef, " + winner.getName() + " Kazandı! " + ortakMesaj);
        } else {
            s.p1.sendMessage("§eBERABERE! Kimse kazanamadı. " + ortakMesaj);
            s.p2.sendMessage("§eBERABERE! Kimse kazanamadı. " + ortakMesaj);
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                frames.forEach(f -> {
                    protectedFrames.remove(f.getUniqueId());
                    f.remove();
                });
            }
        }.runTaskLater(plugin, 60L);
    }

    private ItemStack getPaper(int sayi) {
        ItemStack paper = new ItemStack(Material.PAPER);
        ItemMeta meta = paper.getItemMeta();
        meta.setDisplayName("§e§lSayı: §c§l" + sayi);
        paper.setItemMeta(meta);
        return paper;
    }

    private ItemFrame spawnInvisibleFrame(Location l, BlockFace f) {
        Block s = l.getBlock().getRelative(f.getOppositeFace());
        if (s.getType() == Material.AIR) s.setType(Material.BARRIER);
        try {
            WorldServer w = ((CraftWorld) l.getWorld()).getHandle();
            EntityItemFrame n = new EntityItemFrame(w, new BlockPosition(l.getX(), l.getY(), l.getZ()), EnumDirection.valueOf(f.name()));
            ItemFrame b = (ItemFrame) n.getBukkitEntity();
            b.setVisible(false);
            if (n.survives()) { w.addEntity(n); return b; }
        } catch (Exception ignored) {
        } finally { if (s.getType() == Material.BARRIER) s.setType(Material.AIR); }
        return null;
    }

    private void removeOldFrames(Location l) {
        l.getWorld().getNearbyEntities(l, 4, 4, 4).forEach(e -> {
            if (e instanceof ItemFrame && protectedFrames.contains(e.getUniqueId())) {
                protectedFrames.remove(e.getUniqueId());
                e.remove();
            }
        });
    }

    @EventHandler public void onDamage(EntityDamageByEntityEvent e) { if (protectedFrames.contains(e.getEntity().getUniqueId())) e.setCancelled(true); }
    @EventHandler public void onHangingBreak(HangingBreakEvent e) { if (protectedFrames.contains(e.getEntity().getUniqueId())) e.setCancelled(true); }
    @EventHandler public void onInteract(PlayerInteractEntityEvent e) { if (protectedFrames.contains(e.getRightClicked().getUniqueId())) e.setCancelled(true); }
}