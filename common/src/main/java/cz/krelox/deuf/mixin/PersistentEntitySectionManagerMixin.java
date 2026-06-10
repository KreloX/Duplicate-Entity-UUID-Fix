package cz.krelox.deuf.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * persistent entity section manager mixin.
 *
 * @param <T> the entity access type
 */
@Mixin(PersistentEntitySectionManager.class)
public class PersistentEntitySectionManagerMixin<T extends EntityAccess> {

    /**
     * default constructor.
     */
    public PersistentEntitySectionManagerMixin() {
    }

    @Unique
    private static java.lang.reflect.Field deuf$knownUuidsField;

    @Unique
    private net.minecraft.world.level.entity.EntityLookup deuf$getKnownUuids() {
        if (deuf$knownUuidsField == null) {
            for (java.lang.reflect.Field f : PersistentEntitySectionManager.class.getDeclaredFields()) {
                if (f.getType() == net.minecraft.world.level.entity.EntityLookup.class) {
                    f.setAccessible(true);
                    deuf$knownUuidsField = f;
                    break;
                }
            }
        }
        try {
            return deuf$knownUuidsField != null ? (net.minecraft.world.level.entity.EntityLookup) deuf$knownUuidsField.get(this) : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Unique
    private static final RandomSource deuf$RANDOM = RandomSource.create();

    @Inject(method = "addEntityUuid(Lnet/minecraft/world/level/entity/EntityAccess;)Z", at = @At("HEAD"), cancellable = true)
    private void deuf$onAddEntityUuid(T entityAccess, CallbackInfoReturnable<Boolean> cir) {
        if (!(entityAccess instanceof Entity entity)) {
            return;
        }
        if (entity instanceof Player) {
            return;
        }

        UUID uuid = entity.getUUID();
        net.minecraft.world.level.entity.EntityLookup knownUuids = deuf$getKnownUuids();
        if (knownUuids == null) {
            return;
        }

        EntityAccess existingEntity = (EntityAccess) knownUuids.getEntity(uuid);

        if (existingEntity != null) {
            if (existingEntity != entityAccess) {
                // different object but same uuid -> create new uuid
                UUID uuidNew = Mth.createInsecureUUID();
                while (knownUuids.getEntity(uuidNew) != null) {
                    uuidNew = Mth.createInsecureUUID(deuf$RANDOM);
                }

                entity.setUUID(uuidNew);

                LogUtils.getLogger().info("Changing UUID of entity {} that already existed from {} to {}",
                        BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()), uuid, uuidNew);
                // after changing the uuid, the original method will check again and see it is valid
            } else {
                // exact same object -> minecraft is calling add twice
                // return false silently to prevent the log spam
                cir.setReturnValue(false);
            }
        }
    }
}
