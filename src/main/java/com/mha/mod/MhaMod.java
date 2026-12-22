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
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.ServerCommandSource;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MhaMod implements ModInitializer {
    public static final Identifier ABRIR = id("abrir"), ELEGIR = id("elegir"), USAR = id("usar"),
            PEDIR = id("pedir"), RUEDA = id("rueda"), MODO = id("modo"), DON = id("don");
    public static final String[] MALOS = {"villano", "nomu", "shigaraki", "dabi", "toga", "twice", "stain",
            "overhaul", "muscular", "moonfish", "compress", "spinner", "all_for_one"};
    public static final List<EntityType<Villano>> VILLANOS = new ArrayList<>();
    private static final Map<String, Long> RECARGAS = new HashMap<>();

    public static Identifier id(String n) { return new Identifier("mha", n); }

    @Override
    public void onInitialize() {
        Item libro = Registry.register(Registries.ITEM, id("libro_de_dones"), new LibroItem(new Item.Settings().maxCount(1)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(g -> { g.add(libro); });
        for (String n : MALOS) registrarMalo(n);

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, asesino, muerto) -> {
            if (asesino instanceof ServerPlayerEntity p && muerto instanceof Villano) {
                Datos d = Datos.de(p.getServer());
                sumar(p, d.bajas(p.getUuid()) + 1);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            Datos d = Datos.de(server);
            if (!d.tieneLibro(handler.player.getUuid())) {
                handler.player.getInventory().offerOrDrop(new ItemStack(libro));
                d.marcarLibro(handler.player.getUuid());
            }
        }));

        ServerPlayNetworking.registerGlobalReceiver(ELEGIR, (server, p, handler, buf, sender) -> {
            int i = buf.readInt();
            server.execute(() -> {
                if (i < 0 || i >= Personaje.TODOS.size()) return;
                Datos d = Datos.de(server);
                d.setPersonaje(p.getUuid(), i);
                d.setModo(p.getUuid(), 0);
                Personaje pj = Personaje.TODOS.get(i);
                p.sendMessage(Text.literal("§6Ahora sos " + pj.nombre() + ". X: rueda, R: usar."), false);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(PEDIR, (server, p, handler, buf, sender) -> server.execute(() -> {
            Datos d = Datos.de(server);
            UUID u = p.getUuid();
            PacketByteBuf out = PacketByteBufs.create();
            out.writeInt(d.personaje(u));
            out.writeInt(d.modo(u));
            out.writeInt(d.don(u));
            out.writeInt(d.bajas(u));
            ServerPlayNetworking.send(p, RUEDA, out);
        }));

        ServerPlayNetworking.registerGlobalReceiver(MODO, (server, p, handler, buf, sender) -> {
            int i = buf.readInt();
            server.execute(() -> {
                Datos d = Datos.de(server);
                Personaje pj = Personaje.TODOS.get(d.personaje(p.getUuid()));
                if (i < 0 || i >= pj.modos().size()) return;
                if (pj.modo(i).nombre().equals("Últimos arcos") && d.bajas(p.getUuid()) < 50) return;
                d.setModo(p.getUuid(), i);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(DON, (server, p, handler, buf, sender) -> {
            int i = buf.readInt();
            server.execute(() -> {
                Datos d = Datos.de(server);
                List<Don> dones = Personaje.TODOS.get(d.personaje(p.getUuid())).modo(d.modo(p.getUuid())).dones();
                if (i < 0 || i >= dones.size()) return;
                d.setDon(p.getUuid(), i);
                p.sendMessage(Text.literal("Elegido: " + dones.get(i).nombre() + " (R)"), true);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(USAR, (server, p, handler, buf, sender) -> {
            server.execute(() -> {
                Datos d = Datos.de(server);
                UUID u = p.getUuid();
                int pj = d.personaje(u);
                Personaje.Modo modo = Personaje.TODOS.get(pj).modo(d.modo(u));
                int k = d.don(u);
                if (p.isSpectator() || !p.isAlive() || k < 0 || k >= modo.dones().size()) return;
                Don don = modo.dones().get(k);
                if (d.bajas(u) < don.bajas()) {
                    p.sendMessage(Text.literal(don.nombre() + ": necesitás " + don.bajas() + " villanos derrotados."), true);
                    return;
                }
                long ahora = server.getOverworld().getTime();
                String clave = u + ":" + pj + ":" + don.nombre();
                long listo = RECARGAS.getOrDefault(clave, 0L);
                if (ahora < listo && listo - ahora <= don.segundos() * 20L) {
                    p.sendMessage(Text.literal("Recargando: " + ((listo - ahora) / 20 + 1) + " s"), true);
                    return;
                }
                RECARGAS.put(clave, ahora + don.segundos() * 20L);
                Poderes.fuerza = modo.nombre().equals("Últimos arcos") ? 1.5f : 1f;
                Poderes.usar(p, don);
            });
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
                CommandManager.literal("mha").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.literal("bajas")
                                .then(CommandManager.argument("cantidad", IntegerArgumentType.integer(0, 1000))
                                        .executes(c -> {
                                            sumar(c.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(c, "cantidad"));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("construir")
                                .then(lugar("ua")).then(lugar("ciudad")).then(lugar("guarida")).then(lugar("usj")))));
    }

    private static void registrarMalo(String n) {
        EntityType<Villano> tipo = Registry.register(Registries.ENTITY_TYPE, id(n),
                FabricEntityTypeBuilder.<Villano>create(SpawnGroup.MONSTER, Villano::new)
                        .dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
        FabricDefaultAttributeRegistry.register(tipo, ZombieEntity.createZombieAttributes());
        SpawnRestriction.register(tipo, SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, tipo, 8, 1, 2);
        Item huevo = Registry.register(Registries.ITEM, id("huevo_" + n),
                new SpawnEggItem(tipo, 0x3b0a45, 0xd01c1c, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(g -> g.add(huevo));
        VILLANOS.add(tipo);
    }

    static void sumar(ServerPlayerEntity p, int total) {
        Datos d = Datos.de(p.getServer());
        int antes = d.bajas(p.getUuid());
        d.setBajas(p.getUuid(), total);
        p.sendMessage(Text.literal("Villanos derrotados: " + total), true);
        Personaje pj = Personaje.TODOS.get(d.personaje(p.getUuid()));
        for (Don don : pj.modo(d.modo(p.getUuid())).dones()) {
            if (antes < don.bajas() && total >= don.bajas()) p.sendMessage(Text.literal("§a¡Desbloqueaste " + don.nombre() + "!"), false);
        }
    }

    private static LiteralArgumentBuilder<ServerCommandSource> lugar(String nombre) {
        return CommandManager.literal(nombre).executes(c -> {
            ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
            Estructuras.construir(p.getServerWorld(), p.getBlockPos().add(6, 0, 0), nombre);
            return 1;
        });
    }

    public static void abrirLibro(ServerPlayerEntity p) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(Datos.de(p.getServer()).personaje(p.getUuid()));
        ServerPlayNetworking.send(p, ABRIR, buf);
    }
}
