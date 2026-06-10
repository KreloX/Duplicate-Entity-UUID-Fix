package cz.krelox.deuf;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

/**
 * fabric mod entry point.
 */
public class DEUFFabric implements ModInitializer {

    /**
     * default constructor.
     */
    public DEUFFabric() {
    }

    /**
     * the mod id.
     */
    public static final String MOD_ID = "deuf";
    
    /**
     * the logger.
     */
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("Duplicate Entity UUID Fix (Fabric) initialized!");
    }
}
