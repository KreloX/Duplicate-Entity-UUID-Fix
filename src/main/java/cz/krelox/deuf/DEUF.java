package cz.krelox.deuf;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.slf4j.Logger;

@Mod(DEUF.MOD_ID)
public class DEUF {
    public static final String MOD_ID = "deuf";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final RandomSource RANDOM = RandomSource.create();

    public DEUF() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void fixDuplicateEntityUUID(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var entity = event.getEntity();

            if (entity instanceof Player) {
                return;
            }

            var uuid = entity.getUUID();

            var existingEntity = level.getEntity(uuid);

            if (existingEntity != null && existingEntity != entity) {
                var uuidNew = Mth.createInsecureUUID(RANDOM);
                while (level.getEntity(uuidNew) != null) {
                    uuidNew = Mth.createInsecureUUID(RANDOM);
                }

                entity.setUUID(uuidNew);

                DEUF.LOGGER.info("Changing UUID of entity {} that already existed from {} to {}", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()), uuid, uuidNew);
            }
        }
    }
}
