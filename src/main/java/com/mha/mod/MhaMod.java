package com.mha.mod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MhaMod implements ModInitializer {
    public static final Identifier ABRIR = id("abrir"), ELEGIR = id("elegir"), USAR = id("usar");
    public static EntityType<Villano> VILLANO;
    private static final Map<String, Long> RECARGAS = new HashMap<>();

    public static Identifier id(String n) { return new Identifier("mha", n); }

    @Override
    public void onInitialize() {
        VILLANO = Registry.register(Registries.ENTITY_TYPE, id("villano"),
                FabricEntityTypeBuilder.<Villano>create(SpawnGroup.MONSTER, Villano::new)
                        .dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
        FabricDefaultAttributeRegistry.register(VILLANO, ZombieEntity.createZombieAttributes());
        SpawnRestriction.register(VILLANO, SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, VILLANO, 60, 1, 3);

        Item libro = Registry.register(Registries.ITEM, id("libro_de_dones"), new LibroItem(new Item.Settings().maxCount(1)));
        Item huevo = Registry.register(Registries.ITEM, id("huevo_villano"),
                new SpawnEggItem(VILLANO, 0x3b0a45, 0xd01c1c, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(g -> { g.add(libro); g.add(huevo); });

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, asesino, muerto) -> {
            if (asesino instanceof ServerPlayerEntity p && muerto instanceof Villano) {
                Datos d = Datos.de(p.getServer());
                sumar(p, d.bajas(p.getUuid()) + 1);
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEGIR, (server, p, handler, buf, sender) -> {
            int i = buf.readInt();
            server.execute(() -> {
                Datos d = Datos.de(server);
                if (i >= 0 && i < Don.values().length && d.bajas(p.getUuid()) >= Don.values()[i].bajas) {
                    d.setDon(p.getUuid(), i);
                    p.sendMessage(Text.literal("Don elegido: " + Don.values()[i].nombre + " (tecla R)"), true);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(USAR, (server, p, handler, buf, sender) -> server.execute(() -> {
            Datos d = Datos.de(server);
            UUID u = p.getUuid();
            Don don = Don.values()[d.don(u)];
            if (p.isSpectator() || !p.isAlive()) return;
            if (d.bajas(u) < don.bajas) {
                p.sendMessage(Text.literal("Todavía no tenés ningún don. Derrotá villanos."), true);
                return;
            }
            long ahora = server.getOverworld().getTime();
            String clave = u + don.name();
            long listo = RECARGAS.getOrDefault(clave, 0L);
            // Si el reloj es de otro mundo, se ignora la recarga vieja.
            if (ahora < listo && listo - ahora <= don.recarga) {
                p.sendMessage(Text.literal("Recargando: " + ((listo - ahora) / 20 + 1) + " s"), true);
                return;
            }
            RECARGAS.put(clave, ahora + don.recarga);
            Poderes.usar(p, don);
        }));

        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
                CommandManager.literal("mha").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.literal("bajas")
                                .then(CommandManager.argument("cantidad", IntegerArgumentType.integer(0, 1000))
                                        .executes(c -> {
                                            sumar(c.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(c, "cantidad"));
                                            return 1;
                                        })))));
    }

    static void sumar(ServerPlayerEntity p, int total) {
        Datos d = Datos.de(p.getServer());
        int antes = d.bajas(p.getUuid());
        d.setBajas(p.getUuid(), total);
        p.sendMessage(Text.literal("Villanos derrotados: " + total), true);
        for (Don don : Don.values()) {
            if (antes < don.bajas && total >= don.bajas) p.sendMessage(Text.literal("§a¡Desbloqueaste " + don.nombre + "!"), false);
        }
    }

    public static void abrirLibro(ServerPlayerEntity p) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(Datos.de(p.getServer()).bajas(p.getUuid()));
        ServerPlayNetworking.send(p, ABRIR, buf);
    }
}
