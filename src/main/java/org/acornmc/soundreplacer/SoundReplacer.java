package org.acornmc.soundreplacer;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bstats.bukkit.Metrics;
import org.bukkit.Sound;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class SoundReplacer extends JavaPlugin {
    private ProtocolManager protocolManager;

    @Override
    public void onEnable() {
        Config.reload(this);
        UpdateChecker.run(this, "soundreplacer");
        protocolManager = ProtocolLibrary.getProtocolManager();
        protocolManager.addPacketListener(new PacketAdapter(
                this,
                ListenerPriority.NORMAL,
                PacketType.Play.Server.NAMED_SOUND_EFFECT,
                PacketType.Play.Server.ENTITY_SOUND
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                PacketContainer packet = event.getPacket();
                List<Sound> soundEffects;
                try {
                    soundEffects = packet.getSoundEffects().getValues();
                } catch (IllegalStateException ex) {
                    return; // Custom (resource pack) sound with no Bukkit equivalent
                }
                for (int i = 0; i < soundEffects.size(); i++) {
                    Sound sound = soundEffects.get(i);
                    Sound replacement = Config.SOUNDS.get(sound);
                    if (replacement == null || replacement == sound) {
                        continue;
                    }
                    // The same packet object is sent to every nearby player, so change a copy
                    packet = packet.shallowClone();
                    packet.getSoundEffects().write(i, replacement);
                    event.setPacket(packet);
                }
            }
        });

        new Metrics(this, 36389);
    }
}
