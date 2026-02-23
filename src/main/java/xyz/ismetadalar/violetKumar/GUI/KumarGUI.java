package xyz.ismetadalar.violetKumar.GUI;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import xyz.ismetadalar.violetKumar.GameSession;
import xyz.ismetadalar.violetKumar.Main;

import java.util.Arrays;

public class KumarGUI implements Listener {

    public void openSharedGUI(GameSession session) {
        if (session.sharedInv == null) {
            session.sharedInv = Bukkit.createInventory(null, 45, "§8Kumar - 1v1 Maç");
        }
        updateGUIContent(session);
        session.p1.openInventory(session.sharedInv);
        session.p2.openInventory(session.sharedInv);
    }

    // Menüyü güncelleyen ve eşyaları dizen metot
    private void updateGUIContent(GameSession s) {
        Inventory inv = s.sharedInv;
        inv.clear();

        // Çerçeve (Siyah Cam)
        ItemStack cam = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 15);
        ItemMeta cm = cam.getItemMeta(); cm.setDisplayName(" "); cam.setItemMeta(cm);
        for (int i = 0; i < 9; i++) inv.setItem(i, cam);
        for (int i = 36; i < 45; i++) inv.setItem(i, cam);

        // --- SOL TARAF (OYUNCU 1) ---
        inv.setItem(11, getHead(s.p1, s.p1Sayi));
        inv.setItem(19, getChoiceBlock(Material.REDSTONE_BLOCK, "ALT", s.p1Tahmin));
        inv.setItem(20, getChoiceBlock(Material.EMERALD_BLOCK, "ÜST", s.p1Tahmin));
        inv.setItem(28, getReadyBlock(s.p1Hazir));

        // --- SAĞ TARAF (OYUNCU 2) ---
        inv.setItem(15, getHead(s.p2, s.p2Sayi));
        inv.setItem(24, getChoiceBlock(Material.REDSTONE_BLOCK, "ALT", s.p2Tahmin));
        inv.setItem(25, getChoiceBlock(Material.EMERALD_BLOCK, "ÜST", s.p2Tahmin));
        inv.setItem(34, getReadyBlock(s.p2Hazir));

        // --- ORTA BİLGİ ---
        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName("§e§lDURUM");
        im.setLore(Arrays.asList("§7İki oyuncu da seçimini yapıp", "§7Hazır butonuna basmalıdır."));
        info.setItemMeta(im);
        inv.setItem(22, info);
    }

    private ItemStack getHead(Player p, int sayi) {
        ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwner(p.getName());
        meta.setDisplayName("§a§l" + p.getName());
        meta.setLore(Arrays.asList("§7Seçtiği Sayı: §e" + sayi));
        head.setItemMeta(meta);
        return head;
    }

    private ItemStack getChoiceBlock(Material mat, String ad, String mevcutSecim) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ad.equals("ALT") ? "§c§l" + ad : "§a§l" + ad);
        if (mevcutSecim.equals(ad)) {
            meta.setLore(Arrays.asList("§eSeçili!"));
            meta.addEnchant(Enchantment.DURABILITY, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getReadyBlock(boolean isReady) {
        ItemStack item = new ItemStack(Material.WOOL, 1, isReady ? (short) 5 : (short) 14);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(isReady ? "§a§lHAZIR" : "§c§lHAZIR DEĞİL (Tıkla)");
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!e.getView().getTitle().equals("§8Kumar - 1v1 Maç")) return;
        e.setCancelled(true);
        if (e.getCurrentItem() == null) return;

        Player player = (Player) e.getWhoClicked();
        GameSession session = Main.getInstance().getSession(player);
        if (session == null) return;

        int slot = e.getSlot();
        boolean isP1 = session.p1.getUniqueId().equals(player.getUniqueId());

        // Oyuncu 1 sadece sol tarafı (19, 20, 28) tıklayabilir
        if (isP1) {
            if (slot == 19) session.p1Tahmin = "ALT";
            else if (slot == 20) session.p1Tahmin = "ÜST";
            else if (slot == 28 && !session.p1Tahmin.equals("Seçilmedi")) session.p1Hazir = !session.p1Hazir;
        }
        // Oyuncu 2 sadece sağ tarafı (24, 25, 34) tıklayabilir
        else {
            if (slot == 24) session.p2Tahmin = "ALT";
            else if (slot == 25) session.p2Tahmin = "ÜST";
            else if (slot == 34 && !session.p2Tahmin.equals("Seçilmedi")) session.p2Hazir = !session.p2Hazir;
        }

        // Tıklamadan sonra arayüzü herkes için yeniliyoruz
        updateGUIContent(session);
        player.playSound(player.getLocation(), org.bukkit.Sound.CLICK, 1.0F, 1.0F);

        // İkisi de hazırsa oyunu başlat!
        if (session.p1Hazir && session.p2Hazir) {
            session.p1.closeInventory();
            session.p2.closeInventory();
            Main.getInstance().activeSessions.remove(session); // Hafızadan sil
            Main.getInstance().getAnimationManager().startAnimation(session);
        }
    }
}