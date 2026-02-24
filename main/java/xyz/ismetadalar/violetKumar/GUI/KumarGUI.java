package xyz.ismetadalar.violetKumar.GUI;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import xyz.ismetadalar.violetKumar.GameSession;
import xyz.ismetadalar.violetKumar.Main;
import xyz.ismetadalar.violetKumar.PayloadSend;

import java.lang.reflect.Field;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Arrays;
import java.util.UUID;

public class KumarGUI implements Listener {

    public void openSharedGUI(GameSession session) {
        if (session.sharedInv == null) {
            session.sharedInv = Bukkit.createSingleInventory((InventoryHolder) null, "§8Kumar - 1v1 Maç", 54);
        }
        updateGUIContent(session);
        session.p1.openInventory(session.sharedInv);
        session.p2.openInventory(session.sharedInv);
    }

    public void updateGUIContent(GameSession s) {
        Inventory inv = s.sharedInv;
        inv.clear();

        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", symbols);

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName("§e§lTOPLAM ORTADAKİ PARA: §6" + df.format(s.p1Bet + s.p2Bet) + " Kinas");
        im.setLore(Arrays.asList("§7İki oyuncu da seçimini yapıp", "§7Hazır butonuna basmalıdır."));
        info.setItemMeta(im);
        inv.setItem(5, info);

        inv.setItem(2, getHead(s.p1));
        inv.setItem(12, getChoiceBlock(Material.REDSTONE_BLOCK, "ALT", s.p1Tahmin));
        inv.setItem(13, getChoiceBlock(Material.EMERALD_BLOCK, "ÜST", s.p1Tahmin));
        inv.setItem(14, getReadyBlock(s.p1Hazir));
        inv.setItem(26, getNumberSetupBlock(s.p1Sayi));
        inv.setItem(37, getBetSetupBlock(s.p1Bet, df));

        inv.setItem(8, getHead(s.p2));
        inv.setItem(18, getChoiceBlock(Material.REDSTONE_BLOCK, "ALT", s.p2Tahmin));
        inv.setItem(19, getChoiceBlock(Material.EMERALD_BLOCK, "ÜST", s.p2Tahmin));
        inv.setItem(20, getReadyBlock(s.p2Hazir));
        inv.setItem(28, getNumberSetupBlock(s.p2Sayi));
        inv.setItem(39, getBetSetupBlock(s.p2Bet, df));
    }

    private ItemStack getHead(Player p) {
        ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwner(p.getName());
        meta.setDisplayName("§a§l" + p.getName());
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

    private ItemStack getNumberSetupBlock(int sayi) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§e§lSAYI BELİRLE (Tıkla)");
        meta.setLore(Arrays.asList("§7Mevcut Sayı: §b" + (sayi == 0 ? "Belirlenmedi" : sayi)));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getBetSetupBlock(double bet, DecimalFormat df) {
        String base64Texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjdmOGQ4YzM5Zjk5MjFhNjRkN2I3NTVkZTMyMmU0NDFmZGVkNGI3NzVhNzY1N2UwYjMxOTZiNmZkYTg2MzY0NiJ9fX0=";
        ItemStack item = getCustomHead(base64Texture);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§6§lBAHİS BELİRLE");
        meta.setLore(Arrays.asList(
                "§7Mevcut Bahis: §e" + df.format(bet) + " Kinas",
                "",
                "§aSol Tık: §7+5.000.000",
                "§cSağ Tık: §7-5.000.000",
                "§aShift+Sol Tık: §7+15.000.000",
                "§cShift+Sağ Tık: §7-15.000.000",
                "§bOrta Tık: §7+100.000.000"
        ));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack getCustomHead(String base64Value) {
        ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        GameProfile profile = new GameProfile(UUID.randomUUID(), null);
        profile.getProperties().put("textures", new Property("textures", base64Value));
        try {
            Field profileField = meta.getClass().getDeclaredField("profile");
            profileField.setAccessible(true);
            profileField.set(meta, profile);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        head.setItemMeta(meta);
        return head;
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent e) {
        if (e.getView().getTitle().equals("§8Kumar - 1v1 Maç")) e.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        if (e.getView().getTitle().equals("§8Kumar - 1v1 Maç")) {
            Player player = (Player) e.getPlayer();
            GameSession session = Main.getInstance().getSession(player);

            if (session != null && !session.isStarting) {
                if (session.bypassClose) {
                    session.bypassClose = false;
                    return;
                }
                Main.getInstance().cancelSession(session, Main.getInstance().getMsg("match-cancelled-menu").replace("%player%", player.getName()));
            }
        }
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
        ClickType click = e.getClick();
        boolean isP1 = session.p1.getUniqueId().equals(player.getUniqueId());
        Main plugin = Main.getInstance();

        if (isP1) {
            if (slot == 12) session.p1Tahmin = "ALT";
            else if (slot == 13) session.p1Tahmin = "ÜST";
            else if (slot == 14 && session.p1Sayi >= 100 && !session.p1Tahmin.equals("Seçilmedi")) session.p1Hazir = !session.p1Hazir;
            else if (slot == 26) {
                session.bypassClose = true;
                player.closeInventory();
                new PayloadSend(player, "Teyyap", "openenterpingui###Kumar Sayı Seçimi###100-250 arası sayı girin###3###true").send();
                return;
            }
            else if (slot == 37) session.p1Bet = calculateNewBet(session.p1Bet, click);
        } else {
            if (slot == 18) session.p2Tahmin = "ALT";
            else if (slot == 19) session.p2Tahmin = "ÜST";
            else if (slot == 20 && session.p2Sayi >= 100 && !session.p2Tahmin.equals("Seçilmedi")) session.p2Hazir = !session.p2Hazir;
            else if (slot == 28) {
                session.bypassClose = true;
                player.closeInventory();
                new PayloadSend(player, "Teyyap", "openenterpingui###Kumar Sayı Seçimi###100-250 arası sayı girin###3###true").send();
                return;
            }
            else if (slot == 39) session.p2Bet = calculateNewBet(session.p2Bet, click);
        }

        updateGUIContent(session);
        player.playSound(player.getLocation(), org.bukkit.Sound.CLICK, 1.0F, 1.0F);

        if (session.p1Hazir && session.p2Hazir) {
            if (plugin.getAnimationManager().isBlocked()) {
                session.p1Hazir = false; session.p2Hazir = false;
                updateGUIContent(session);
                player.sendMessage(plugin.getMsg("animation-active"));
                return;
            }

            if (!plugin.getEconomy().has(session.p1, session.p1Bet)) {
                plugin.cancelSession(session, plugin.getMsg("match-cancelled-no-money").replace("%player%", session.p1.getName()));
                return;
            }
            if (!plugin.getEconomy().has(session.p2, session.p2Bet)) {
                plugin.cancelSession(session, plugin.getMsg("match-cancelled-no-money").replace("%player%", session.p2.getName()));
                return;
            }

            plugin.getEconomy().withdrawPlayer(session.p1, session.p1Bet);
            plugin.getEconomy().withdrawPlayer(session.p2, session.p2Bet);

            session.isStarting = true;
            session.p1.closeInventory();
            session.p2.closeInventory();
            plugin.activeSessions.remove(session);
            plugin.getAnimationManager().startAnimation(session);
        }
    }

    private double calculateNewBet(double currentBet, ClickType click) {
        if (click == ClickType.LEFT) currentBet += 5000000;
        else if (click == ClickType.RIGHT) currentBet -= 5000000;
        else if (click == ClickType.SHIFT_LEFT) currentBet += 15000000;
        else if (click == ClickType.SHIFT_RIGHT) currentBet -= 15000000;
        else if (click == ClickType.MIDDLE) currentBet += 100000000;

        if (currentBet < 0) currentBet = 0;
        return currentBet;
    }
}