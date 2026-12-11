package me.steinborn.krypton.mixin.shared.network.pipeline.compression;

import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.util.Natives;
import io.netty.channel.Channel;
import io.netty.channel.ChannelPipeline;
import me.steinborn.krypton.mod.shared.misc.KryptonPipelineEvent;
import me.steinborn.krypton.mod.shared.network.compression.MinecraftCompressDecoder;
import me.steinborn.krypton.mod.shared.network.compression.MinecraftCompressEncoder;
import net.minecraft.network.CompressionDecoder;
import net.minecraft.network.CompressionEncoder;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class ConnectionMixin {
    @Shadow
    private Channel channel;

    @Inject(method = "setupCompression", at = @At("HEAD"), cancellable = true)
    private void useKryptonCompression(int threshold, boolean validate, CallbackInfo ci) {
        ChannelPipeline pipeline = this.channel.pipeline();
        var decompressor = pipeline.get("decompress");
        var compressor = pipeline.get("compress");

        if (threshold < 0) {
            if (decompressor instanceof MinecraftCompressDecoder || decompressor instanceof CompressionDecoder) {
                pipeline.remove("decompress");
            }
            if (compressor instanceof MinecraftCompressEncoder || compressor instanceof CompressionEncoder) {
                pipeline.remove("compress");
            }
            pipeline.fireUserEventTriggered(KryptonPipelineEvent.COMPRESSION_DISABLED);
        } else {
            if (decompressor instanceof MinecraftCompressDecoder decoder) {
                decoder.setThreshold(threshold, validate);
                pipeline.fireUserEventTriggered(KryptonPipelineEvent.COMPRESSION_THRESHOLD_UPDATED);
            } else {
                VelocityCompressor nativeDecoder = Natives.compress.get().create(4);
                MinecraftCompressDecoder decoder = new MinecraftCompressDecoder(threshold, validate, nativeDecoder);
                if (decompressor instanceof CompressionDecoder) {
                    pipeline.replace(decompressor, "decompress", decoder);
                } else {
                    pipeline.addAfter("splitter", "decompress", decoder);
                }
            }

            if (compressor instanceof MinecraftCompressEncoder encoder) {
                encoder.setThreshold(threshold);
                pipeline.fireUserEventTriggered(KryptonPipelineEvent.COMPRESSION_THRESHOLD_UPDATED);
            } else {
                VelocityCompressor nativeEncoder = Natives.compress.get().create(4);
                MinecraftCompressEncoder encoder = new MinecraftCompressEncoder(threshold, nativeEncoder);
                if (compressor instanceof CompressionEncoder) {
                    pipeline.replace(compressor, "compress", encoder);
                } else {
                    pipeline.addAfter("prepender", "compress", encoder);
                }
            }
        }
        ci.cancel();
    }
}
