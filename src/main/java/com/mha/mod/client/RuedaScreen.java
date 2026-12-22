package com.mha.mod.client;

import com.mha.mod.Don;
import com.mha.mod.MhaMod;
import com.mha.mod.Personaje;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class RuedaScreen extends Screen {
    private final Personaje pj;
    private final int bajas;
    private int modo, don;

    public RuedaScreen(int pj, int modo, int don, int bajas) {
        super(Text.literal("Rueda de habilidades"));
        this.pj = Personaje.TODOS.get(pj);
        this.modo = modo;
        this.don = don;
        this.bajas = bajas;
    }

    @Override
    protected void init() {
        int n = pj.modo(modo).dones().size();
        for (int i = 0; i < n; i++) {
            Don d = pj.modo(modo).dones().get(i);
            int indice = i;
            double angulo = Math.PI * 2 * i / n - Math.PI / 2;
            int x = width / 2 + (int) (Math.cos(angulo) * 170) - 48;
            int y = height / 2 - 12 + (int) (Math.sin(angulo) * 78) - 10;
            String texto = (i == don ? "> " : "") + (bajas >= d.bajas() ? d.nombre() : "Bloqueado " + d.bajas());
            ButtonWidget b = ButtonWidget.builder(Text.literal(texto), x2 -> {
                mandar(MhaMod.DON, indice);
                close();
            }).dimensions(x, y, 96, 20).build();
            b.active = bajas >= d.bajas();
            addDrawableChild(b);
        }
        int total = pj.modos().size();
        for (int i = 0; i < total; i++) {
            int indice = i;
            boolean libre = !pj.modo(i).nombre().equals("Últimos arcos") || bajas >= 50;
            String texto = (i == modo ? "> " : "") + pj.modo(i).nombre() + (libre ? "" : " (50)");
            ButtonWidget b = ButtonWidget.builder(Text.literal(texto), x -> {
                mandar(MhaMod.MODO, indice);
                modo = indice;
                don = 0;
                clearAndInit();
            }).dimensions(width / 2 - total * 52 + i * 104, height - 30, 100, 20).build();
            b.active = libre;
            addDrawableChild(b);
        }
    }

    private void mandar(Identifier canal, int valor) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(valor);
        ClientPlayNetworking.send(canal, buf);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c);
        c.drawCenteredTextWithShadow(textRenderer, pj.nombre(), width / 2, height / 2 - 16, 0x55FF55);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
