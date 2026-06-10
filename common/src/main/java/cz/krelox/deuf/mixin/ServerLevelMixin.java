package cz.krelox.deuf.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * server level mixin.
 */
@Mixin(ServerLevel.class)
public class ServerLevelMixin {

    /**
     * default constructor.
     */
    public ServerLevelMixin() {
    }

    @Unique
    private static final RandomSource deuf$RANDOM = RandomSource.create();

    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void deuf$onAddFreshEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        deuf$fixDuplicateUUID(entity);
    }

    @Inject(method = "addWithUUID", at = @At("HEAD"))
    private void deuf$onAddWithUUID(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        deuf$fixDuplicateUUID(entity);
    }

    @Unique
    private void deuf$fixDuplicateUUID(Entity entity) {
        if (entity instanceof Player) {
            return;
        }

        ServerLevel level = (ServerLevel) (Object) this;
        var uuid = entity.getUUID();
        
        var existingEntity = level.getEntity(uuid);

        if (existingEntity != null && existingEntity != entity) {
            var uuidNew = Mth.createInsecureUUID();
            while (level.getEntity(uuidNew) != null) {
                uuidNew = Mth.createInsecureUUID(deuf$RANDOM);
            }

            entity.setUUID(uuidNew);

            LogUtils.getLogger().info("Changing UUID of entity {} that already existed from {} to {}", 
                    BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()), uuid, uuidNew);
        }
    }
}
