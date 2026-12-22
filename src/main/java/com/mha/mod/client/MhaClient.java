package com.mha.mod.client;

import com.mha.mod.MhaMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MhaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (int i = 0; i < MhaMod.VILLANOS.size(); i++) {
            Identifier textura = MhaMod.id("textures/entity/" + MhaMod.MALOS[i] + ".png");
            EntityRendererRegistry.register(MhaMod.VILLANOS.get(i), ctx -> new ZombieEntityRenderer(ctx) {
                @Override
                public Identifier getTexture(ZombieEntity e) { return textura; }
            });
        }
        ClientPlayNetworking.registerGlobalReceiver(MhaMod.RUEDA, (client, handler, buf, sender) -> {
            int pj = buf.readInt(), modo = buf.readInt(), don = buf.readInt(), bajas = buf.readInt();
            client.execute(() -> client.setScreen(new RuedaScreen(pj, modo, don, bajas)));
        });
        ClientPlayNetworking.registerGlobalReceiver(MhaMod.ABRIR, (client, handler, buf, sender) -> {
            int actual = buf.readInt();
            client.execute(() -> client.setScreen(new LibroScreen(actual)));
        });
        KeyBinding usar = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.mha.usar", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.mha"));
        KeyBinding rueda = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.mha.rueda", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, "category.mha"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (usar.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(MhaMod.USAR, PacketByteBufs.create());
            }
            while (rueda.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(MhaMod.PEDIR, PacketByteBufs.create());
            }
        });
    }
}
