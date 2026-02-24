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

    public double p1Bet = 0;
    public double p2Bet = 0;

    public boolean isStarting = false;
    public boolean bypassClose = false; // PIN GUI açılırken maçın iptal olmasını engeller

    public Inventory sharedInv;

    public GameSession(Player p1, Player p2) {
        this.p1 = p1;
        this.p2 = p2;
    }

    public boolean hasPlayer(Player player) {
        return p1.getUniqueId().equals(player.getUniqueId()) || p2.getUniqueId().equals(player.getUniqueId());
    }
}