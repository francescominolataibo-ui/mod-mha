package com.mha.mod.client;

import com.mha.mod.MhaMod;
import com.mha.mod.Personaje;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

public class LibroScreen extends Screen {
    private static final int POR_PAGINA = 21;
    private final int actual;
    private int pagina;

    public LibroScreen(int actual) {
        super(Text.literal("Libro de Dones: elegí tu personaje"));
        this.actual = actual;
        this.pagina = actual / POR_PAGINA;
    }

    @Override
    protected void init() {
        int paginas = (Personaje.TODOS.size() + POR_PAGINA - 1) / POR_PAGINA;
        int inicio = pagina * POR_PAGINA;
        for (int i = inicio; i < Math.min(inicio + POR_PAGINA, Personaje.TODOS.size()); i++) {
            int indice = i, pos = i - inicio;
            String nombre = (i == actual ? "> " : "") + Personaje.TODOS.get(i).nombre();
            addDrawableChild(ButtonWidget.builder(Text.literal(nombre), x -> {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeInt(indice);
                ClientPlayNetworking.send(MhaMod.ELEGIR, buf);
                close();
            }).dimensions(width / 2 - 183 + (pos % 3) * 123, 28 + (pos / 3) * 22, 120, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Siguiente página (" + (pagina + 1) + "/" + paginas + ")"), x -> {
            pagina = (pagina + 1) % paginas;
            clearAndInit();
        }).dimensions(width / 2 - 90, 188, 180, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
