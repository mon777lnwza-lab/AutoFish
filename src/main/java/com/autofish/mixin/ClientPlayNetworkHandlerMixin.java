package com.autofish.mixin;

import com.autofish.AutoFishMod;
import com.autofish.handler.GameDetector;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ClearTitleS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Shadow private MinecraftClient client;

    @Inject(method = "onTitle", at = @At("HEAD"))
    private void af_onTitle(TitleS2CPacket pkt, CallbackInfo ci) {
        if (AutoFishMod.enabled && client != null)
            GameDetector.onTitle(client, pkt.title());
    }

    @Inject(method = "onSubtitle", at = @At("HEAD"))
    private void af_onSubtitle(SubtitleS2CPacket pkt, CallbackInfo ci) {
        if (AutoFishMod.enabled && client != null)
            GameDetector.onSubtitle(client, pkt.subtitle());
    }

    @Inject(method = "onOverlayMessage", at = @At("HEAD"))
    private void af_onActionBar(OverlayMessageS2CPacket pkt, CallbackInfo ci) {
        if (AutoFishMod.enabled && client != null)
            GameDetector.onActionBar(client, pkt.message());
    }

    @Inject(method = "onClearTitle", at = @At("HEAD"))
    private void af_onClearTitle(ClearTitleS2CPacket pkt, CallbackInfo ci) {
        GameDetector.onTitleClear();
    }
}
