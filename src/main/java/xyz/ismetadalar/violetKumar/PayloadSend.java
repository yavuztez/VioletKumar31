package xyz.ismetadalar.violetKumar;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.bukkit.entity.Player;

import java.nio.charset.StandardCharsets;

public class PayloadSend {

    private final Player player;
    private final String channel;
    private final String message;

    public PayloadSend(Player player, String channel, String message) {
        this.player = player;
        this.channel = channel;
        this.message = message;
    }

    public void send() {
        byte[] stringBytes = message.getBytes(StandardCharsets.UTF_8);

        ByteBuf buf = Unpooled.buffer();
        buf.writeShort(stringBytes.length);
        buf.writeBytes(stringBytes);

        player.sendPluginMessage(Main.getInstance(), channel, buf.array());
    }
}