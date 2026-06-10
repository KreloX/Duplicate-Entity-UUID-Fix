package cz.krelox.deuf;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * neoforge mod entry point.
 */
@Mod(DEUFNeoForge.MOD_ID)
public class DEUFNeoForge {

    /**
     * the mod id.
     */
    public static final String MOD_ID = "deuf";

    /**
     * the logger.
     */
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * default constructor.
     */
    public DEUFNeoForge() {
        LOGGER.info("Duplicate Entity UUID Fix (NeoForge) initialized!");
    }
}
