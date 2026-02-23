package xyz.ismetadalar.violetKumar;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class GameSession {
    public Player p1;
    public Player p2;

    public int p1Sayi = 0;
    public int p2Sayi = 0;

    public String p1Tahmin = "Seçilmedi";
    public String p2Tahmin = "Seçilmedi";

    public boolean p1Hazir = false;
    public boolean p2Hazir = false;

    public Inventory sharedInv; // İkisinin aynı anda bakacağı menü

    public GameSession(Player p1, Player p2) {
        this.p1 = p1;
        this.p2 = p2;
    }

    // Oyunculardan biri mi diye kontrol eder
    public boolean hasPlayer(Player player) {
        return p1.getUniqueId().equals(player.getUniqueId()) || p2.getUniqueId().equals(player.getUniqueId());
    }
}