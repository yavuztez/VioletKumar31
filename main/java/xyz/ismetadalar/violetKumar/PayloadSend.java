package xyz.ismetadalar.violetKumar;

import io.netty.buffer.Unpooled;
import net.minecraft.server.v1_8_R3.PacketDataSerializer;
import net.minecraft.server.v1_8_R3.PacketPlayOutCustomPayload;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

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
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(stream);

        try {
            output.writeUTF(this.message);
        } catch (IOException ignored) {}

        PacketDataSerializer serializer = new PacketDataSerializer(Unpooled.wrappedBuffer(stream.toByteArray()));
        PacketPlayOutCustomPayload pay = new PacketPlayOutCustomPayload(this.channel, serializer);
        ((CraftPlayer) this.player).getHandle().playerConnection.sendPacket(pay);
    }
}