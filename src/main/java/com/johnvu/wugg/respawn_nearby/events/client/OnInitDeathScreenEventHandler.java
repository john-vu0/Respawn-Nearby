package com.johnvu.wugg.respawn_nearby.events.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import com.johnvu.wugg.respawn_nearby.RespawnNearby;
import com.johnvu.wugg.respawn_nearby.networking.RespawnNearbyPayload;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = RespawnNearby.MODID, value = Dist.CLIENT)
public class OnInitDeathScreenEventHandler {

    private static Button currentRespawnNearbyButton = null;
    private static int delayTicker = 0;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof DeathScreen))
            return;

        DeathScreen ds = (DeathScreen) event.getScreen();

        Component respawnNearbyButtonText = Component.translatable("com.johnvu.wugg.respawn_nearby.respawn_nearby_button_text");
        if (respawnNearbyButtonText != null) {
            delayTicker = 0;
            currentRespawnNearbyButton = Button.builder(
                    respawnNearbyButtonText,
                    (button) -> {
                        PacketDistributor.sendToServer(new RespawnNearbyPayload());

                        LocalPlayer player = ds.getMinecraft().player;
                        if (player != null) {
                            player.respawn();
                        }

                        button.active = false;
                    }).bounds(ds.width / 2 + 104, ds.height / 4 + 72, 100, 20).build();

            if (currentRespawnNearbyButton != null) {
                event.addListener(currentRespawnNearbyButton);
                currentRespawnNearbyButton.active = false;
            }
        }
    }

    /***
     * Basically copies the DeathScreen's button delay activation logic.
     */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (currentRespawnNearbyButton == null) {
            return;
        }
        if (++delayTicker == 20) {
            currentRespawnNearbyButton.active = true;
        }
    }
}