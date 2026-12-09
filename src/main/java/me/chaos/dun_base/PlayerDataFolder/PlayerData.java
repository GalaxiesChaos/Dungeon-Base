package me.chaos.dun_base.PlayerDataFolder;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.chaos.dun_base.Main;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

public class PlayerData {
    PlayerDataHolder data;
   public PlayerData(){
       data = new PlayerDataHolder(0);
   }

    public PlayerData(int SkillPoints){
        data = new PlayerDataHolder(SkillPoints);
    }

    public int getSkillPoints(){
        return data.SkillPoints();
    }
    public void addSkillPoints(int value, Player player){
       int x = data.SkillPoints() + value;
       data = new PlayerDataHolder(x);
       player.setAttached(PLAYERDATA_Attachment,this);
    }

    private static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("Skillpoints").forGetter(PlayerData::getSkillPoints)
    ).apply(instance, PlayerData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PlayerData::getSkillPoints,
            PlayerData::new
    );

    public static final AttachmentType<PlayerData> PLAYERDATA_Attachment = AttachmentRegistry.create(
            Main.id("player_data_attachment"),
            builder -> builder
                    .initializer(PlayerData::new)
                    .persistent(CODEC)
                    .copyOnDeath()
                    .syncWith(
                           STREAM_CODEC,
                            AttachmentSyncPredicate.targetOnly()
                    ));


}

