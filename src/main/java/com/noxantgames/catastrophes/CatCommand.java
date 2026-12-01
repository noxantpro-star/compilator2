package com.noxantgames.catastrophes;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class CatCommand {
    private interface Factory { Disaster make(Disaster.Ctx c); }

    private static final Map<String, Factory> TYPES = new LinkedHashMap<>();

    static {
        TYPES.put("meteorite", Meteorite::new);
        TYPES.put("tsunami", Tsunami::new);
        TYPES.put("ouragan", Hurricane::new);
        TYPES.put("bombe", NukeBomb::new);
        TYPES.put("seisme", Earthquake::new);
        TYPES.put("centrale", NuclearPlant::new);
    }

    private CatCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("catastrophe").requires(s -> s.hasPermission(2));
        root.executes(c -> {
            c.getSource().sendSuccess(() -> Component.literal(
                    "§e/catastrophe <meteorite|tsunami|ouragan|bombe|seisme|centrale> [niveau 1-5] [x y z]\n"
                  + "§7Sans coordonnées : le bloc que tu regardes. §e/catastrophe stop §7| §e/catastrophe destruction <true|false>"), false);
            return 1;
        });
        for (Map.Entry<String, Factory> e : TYPES.entrySet()) {
            Factory f = e.getValue();
            root.then(Commands.literal(e.getKey())
                .executes(c -> run(c, e.getKey(), f, 3, null))
                .then(Commands.argument("niveau", IntegerArgumentType.integer(1, 5))
                    .executes(c -> run(c, e.getKey(), f, IntegerArgumentType.getInteger(c, "niveau"), null))
                    .then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .executes(c -> run(c, e.getKey(), f, IntegerArgumentType.getInteger(c, "niveau"),
                                BlockPosArgument.getBlockPos(c, "pos"))))));
        }
        root.then(Commands.literal("stop").executes(c -> {
            int n = DisasterManager.stopAll();
            c.getSource().sendSuccess(() -> Component.literal("§a" + n + " catastrophe(s) arrêtée(s)."), true);
            return n;
        }));
        root.then(Commands.literal("destruction").then(Commands.argument("actif", BoolArgumentType.bool()).executes(c -> {
            DisasterManager.destruction = BoolArgumentType.getBool(c, "actif");
            c.getSource().sendSuccess(() -> Component.literal("§aDestruction des blocs : " + DisasterManager.destruction), true);
            return 1;
        })));
        root.then(Commands.literal("particules").then(Commands.argument("actif", BoolArgumentType.bool()).executes(c -> {
            Fx.vanilla = BoolArgumentType.getBool(c, "actif");
            c.getSource().sendSuccess(() -> Component.literal("§aParticules vanilla : " + Fx.vanilla), true);
            return 1;
        })));
        d.register(root);
    }

    private static int run(CommandContext<CommandSourceStack> c, String name, Factory f, int lvl, BlockPos pos) {
        CommandSourceStack s = c.getSource();
        ServerLevel level = s.getLevel();
        Vec3 dir = new Vec3(1, 0, 0);
        if (s.getEntity() instanceof ServerPlayer p) {
            Vec3 look = p.getLookAngle();
            dir = new Vec3(-look.x, 0, -look.z); // la vague va vers le joueur
            if (pos == null) {
                HitResult hit = p.pick(300.0, 1.0f, false);
                pos = hit.getType() == HitResult.Type.BLOCK ? ((BlockHitResult) hit).getBlockPos() : p.blockPosition();
            }
        } else if (pos == null) {
            pos = BlockPos.containing(s.getPosition());
        }
        DisasterManager.add(f.make(new Disaster.Ctx(level, pos, lvl, dir)));
        final BlockPos at = pos;
        s.sendSuccess(() -> Component.literal("§c" + name + " niveau " + lvl + " en " + at.toShortString()), true);
        return 1;
    }
}
