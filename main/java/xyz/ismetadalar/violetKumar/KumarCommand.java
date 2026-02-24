package xyz.ismetadalar.violetKumar;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class KumarCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return false;
        Player player = (Player) sender;
        Main plugin = Main.getInstance();

        if (args.length > 0 && args[0].equalsIgnoreCase("kabul")) {
            if (!plugin.invites.containsKey(player.getUniqueId())) {
                player.sendMessage(plugin.getMsg("no-invite"));
                return true;
            }

            Player inviter = Bukkit.getPlayer(plugin.invites.get(player.getUniqueId()));

            if (inviter == null || !inviter.isOnline()) {
                player.sendMessage(plugin.getMsg("player-offline"));
                plugin.invites.remove(player.getUniqueId());
                return true;
            }

            plugin.invites.remove(player.getUniqueId());
            GameSession session = new GameSession(inviter, player);
            plugin.activeSessions.add(session);

            inviter.sendMessage(plugin.getMsg("invite-accepted-inviter").replace("%player%", player.getName()));
            player.sendMessage(plugin.getMsg("invite-accepted-target"));

            plugin.getKumarGUI().openSharedGUI(session);
            return true;
        }

        // --- TAM OLARAK SENİN İSTEDİĞİN GİBİ CRASH YAPTIRMAYAN KISIM ---
        String[] buttonIds = new String[]{"evet", "hayir"};
        String[] buttonTexts = new String[]{"Evet", "Hayır"};

        // Önemli nokta burası, new int[2] yapınca içleri 0 kalıyor. Client bunu istiyormuş.
        int[] buttonRows = new int[2];

        boolean[] blArray = new boolean[2];
        blArray[0] = true; // Sadece "evet" için yazı zorunluluğu
        boolean[] disableWhenTextFieldEmpty = blArray;

        String[] descriptionList = new String[]{
                "§7Davet etmek istediğiniz",
                "§7rakibinizin ismini girin."
        };

        String payload = BuildPayload.buildPayload(
                "kumar_davet",
                "§6Kumar Daveti",
                "§eOyuncu İsmi:",
                "",
                buttonIds,
                buttonTexts,
                buttonRows,
                disableWhenTextFieldEmpty,
                descriptionList
        );

        // Kendi PayloadSend sınıfınla gönderiyoruz
        new PayloadSend(player, "Teyyap", "opensotextgui###" + payload).send();

        return true;
    }
}