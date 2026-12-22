package com.mha.mod.client;

import com.mha.mod.Don;
import com.mha.mod.MhaMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

public class LibroScreen extends Screen {
    private final int bajas;

    public LibroScreen(int bajas) {
        super(Text.literal("Libro de Dones: Deku"));
        this.bajas = bajas;
    }

    @Override
    protected void init() {
        for (Don don : Don.values()) {
            boolean libre = bajas >= don.bajas;
            String texto = libre ? don.nombre : don.nombre + " - faltan " + (don.bajas - bajas);
            ButtonWidget b = ButtonWidget.builder(Text.literal(texto), x -> {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeInt(don.ordinal());
                ClientPlayNetworking.send(MhaMod.ELEGIR, buf);
                close();
            }).dimensions(width / 2 - 130, 35 + don.ordinal() * 22, 260, 20).build();
            b.active = libre;
            addDrawableChild(b);
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, "Villanos derrotados: " + bajas, width / 2, 22, 0x55FF55);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
