package xyz.ismetadalar.violetKumar;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class KumarCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return false;
        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("§eKullanım: /kumar <oyuncu> §7veya §e/kumar kabul");
            return true;
        }

        if (args[0].equalsIgnoreCase("kabul")) {
            if (!Main.getInstance().invites.containsKey(player.getUniqueId())) {
                player.sendMessage("§cBekleyen bir kumar isteğin yok!");
                return true;
            }

            UUID inviterUUID = Main.getInstance().invites.get(player.getUniqueId());
            Player inviter = Bukkit.getPlayer(inviterUUID);

            if (inviter == null || !inviter.isOnline()) {
                player.sendMessage("§cİsteği atan oyuncu çevrimdışı!");
                Main.getInstance().invites.remove(player.getUniqueId());
                return true;
            }

            // İstek kabul edildi, maçı oluştur!
            Main.getInstance().invites.remove(player.getUniqueId());
            GameSession session = new GameSession(inviter, player);
            Main.getInstance().activeSessions.add(session);

            inviter.sendMessage("§a" + player.getName() + " kumar isteğini kabul etti! Ekrandan sayını gir.");
            player.sendMessage("§aİsteği kabul ettin! Ekrandan sayını gir.");

            // İkisine de PIN GUI'yi açıyoruz
            new PayloadSend(inviter, "Teyyap", "openenterpingui###Kumar Sayı Seçimi###100-250 arası sayı girin###3###true").send();
            new PayloadSend(player, "Teyyap", "openenterpingui###Kumar Sayı Seçimi###100-250 arası sayı girin###3###true").send();
            return true;
        }

        // İstek Atma Kısmı
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage("§cOyuncu bulunamadı!");
            return true;
        }

        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage("§cKendine istek atamazsın!");
            return true;
        }

        Main.getInstance().invites.put(target.getUniqueId(), player.getUniqueId());
        target.sendMessage("§e" + player.getName() + " §aseni 1v1 kumara davet etti! §e/kumar kabul §ayazarak katılabilirsin.");
        player.sendMessage("§aİstek başarıyla §e" + target.getName() + " §aadlı oyuncuya gönderildi.");

        return true;
    }
}