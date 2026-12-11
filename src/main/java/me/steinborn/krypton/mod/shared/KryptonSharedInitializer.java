package me.steinborn.krypton.mod.shared;

import com.velocitypowered.natives.util.Natives;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("krypton")
public class KryptonSharedInitializer {
    private static final Logger LOGGER = LogManager.getLogger(KryptonSharedInitializer.class);

    static {
        // By default, Netty allocates 16MiB arenas for the PooledByteBufAllocator. This is too much
        // memory for Minecraft, which imposes a maximum packet size of 2MiB! We'll use 4MiB as a more
        // sane default.
        //
        // Note: io.netty.allocator.pageSize << io.netty.allocator.maxOrder is the formula used to
        // compute the chunk size. We lower maxOrder from its default of 11 to 9. (We also use a null
        // check, so that the user is free to choose another setting if need be.)
        if (System.getProperty("io.netty.allocator.maxOrder") == null) {
            System.setProperty("io.netty.allocator.maxOrder", "9");
        }
    }

    public KryptonSharedInitializer(Dist dist) {
        LOGGER.info("Compression will use {}, encryption will use {}", Natives.compress.getLoadedVariant(), Natives.cipher.getLoadedVariant());
        if (dist == Dist.CLIENT) {
            LOGGER.info("Krypton is now accelerating your Minecraft client's networking stack \uD83D\uDE80");
            LOGGER.info("Note that Krypton is most effective on servers, not the client.");
        } else if (dist == Dist.DEDICATED_SERVER) {
            LOGGER.info("Krypton is now accelerating your Minecraft server's networking stack \uD83D\uDE80");
        }
    }
}
