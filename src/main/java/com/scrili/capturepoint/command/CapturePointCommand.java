package com.scrili.capturepoint.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.scrili.capturepoint.point.CapturePoint;
import com.scrili.capturepoint.point.CapturePointManager;
import com.scrili.capturepoint.save.CapturePointSave;
import com.scrili.capturepoint.team.Team;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.Collection;

public class CapturePointCommand {

    /** Play a pleasant confirmation sound to the command executor */
    private static void ding(CommandSourceStack src) {
        try {
            ServerPlayer player = src.getPlayerOrException();
            player.playNotifySound(SoundEvents.NOTE_BLOCK_PLING.get(), SoundSource.MASTER, 1.0f, 2.0f);
        } catch (Exception ignored) {}
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cp")
            .requires(src -> src.hasPermission(2))

            .then(Commands.literal("point")
                .then(Commands.literal("create")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> createPoint(ctx.getSource(), StringArgumentType.getString(ctx, "id"), null, null))
                        .then(Commands.argument("team", StringArgumentType.word())
                            .executes(ctx -> createPoint(ctx.getSource(),
                                StringArgumentType.getString(ctx, "id"),
                                StringArgumentType.getString(ctx, "team"),
                                null))
                            .then(Commands.argument("name", StringArgumentType.greedyString())
                                .executes(ctx -> createPoint(ctx.getSource(),
                                    StringArgumentType.getString(ctx, "id"),
                                    StringArgumentType.getString(ctx, "team"),
                                    StringArgumentType.getString(ctx, "name")))
                            )
                        )
                    )
                )

                .then(Commands.literal("remove")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "id");
                            if (CapturePointManager.remove(id)) {
                                ctx.getSource().sendSuccess(() -> Component.literal("Removed point '" + id + "'."), true);
                                ding(ctx.getSource());
                                return 1;
                            }
                            ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found."));
                            return 0;
                        })
                    )
                )

                .then(Commands.literal("reset")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "id");
                            CapturePoint cp = CapturePointManager.get(id);
                            if (cp == null) {
                                ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found."));
                                return 0;
                            }
                            cp.reset();
                            ctx.getSource().sendSuccess(() -> Component.literal("Point '" + id + "' reset to neutral."), true);
                            ding(ctx.getSource());
                            return 1;
                        })
                    )
                )

                .then(Commands.literal("require")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .then(Commands.argument("requiredId", StringArgumentType.word())
                            .executes(ctx -> {
                                String id = StringArgumentType.getString(ctx, "id");
                                String reqId = StringArgumentType.getString(ctx, "requiredId");
                                CapturePoint cp = CapturePointManager.get(id);
                                if (cp == null) {
                                    ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found."));
                                    return 0;
                                }
                                if (!CapturePointManager.exists(reqId)) {
                                    ctx.getSource().sendFailure(Component.literal("Point '" + reqId + "' not found."));
                                    return 0;
                                }
                                cp.setRequiredPointId(reqId);
                                ctx.getSource().sendSuccess(() -> Component.literal(
                                    "Point '" + id + "' now requires '" + reqId + "' to be captured first."), true);
                                ding(ctx.getSource());
                                return 1;
                            })
                        )
                    )
                )

                .then(Commands.literal("unrequire")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "id");
                            CapturePoint cp = CapturePointManager.get(id);
                            if (cp == null) {
                                ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found."));
                                return 0;
                            }
                            cp.setRequiredPointId(null);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                "Prerequisite removed from point '" + id + "'."), true);
                            ding(ctx.getSource());
                            return 1;
                        })
                    )
                )

                // /cp point rename <id> <name>
                .then(Commands.literal("rename")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .then(Commands.argument("name", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String id = StringArgumentType.getString(ctx, "id");
                                CapturePoint cp = CapturePointManager.get(id);
                                if (cp == null) { ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found.")); return 0; }
                                String name = StringArgumentType.getString(ctx, "name");
                                cp.setDisplayName(name);
                                ctx.getSource().sendSuccess(() -> Component.literal("Renamed '" + id + "' to '" + name + "'."), true);
                                ding(ctx.getSource());
                                return 1;
                            })
                        )
                    )
                )

                // /cp point setspeed <id> <multiplier>
                .then(Commands.literal("setspeed")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .then(Commands.argument("multiplier", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.1f, 10f))
                            .executes(ctx -> {
                                String id = StringArgumentType.getString(ctx, "id");
                                CapturePoint cp = CapturePointManager.get(id);
                                if (cp == null) { ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found.")); return 0; }
                                float mult = com.mojang.brigadier.arguments.FloatArgumentType.getFloat(ctx, "multiplier");
                                cp.setCaptureSpeedMultiplier(mult);
                                ctx.getSource().sendSuccess(() -> Component.literal("Speed of '" + id + "' set to x" + mult + "."), true);
                                ding(ctx.getSource());
                                return 1;
                            })
                        )
                    )
                )

                // /cp point capture <id> <red|blue>
                .then(Commands.literal("capture")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .then(Commands.argument("team", StringArgumentType.word())
                            .executes(ctx -> {
                                String id = StringArgumentType.getString(ctx, "id");
                                CapturePoint cp = CapturePointManager.get(id);
                                if (cp == null) { ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found.")); return 0; }
                                Team team = switch (StringArgumentType.getString(ctx, "team").toLowerCase()) {
                                    case "red" -> Team.RED;
                                    case "blue" -> Team.BLUE;
                                    default -> null;
                                };
                                if (team == null) { ctx.getSource().sendFailure(Component.literal("Unknown team.")); return 0; }
                                cp.forceCapture(team);
                                ctx.getSource().sendSuccess(() -> Component.literal("Point '" + id + "' force-captured by " + team.displayName + "."), true);
                                ding(ctx.getSource());
                                return 1;
                            })
                        )
                    )
                )

                // /cp point setradius <id> <radiusX> <radiusZ>
                .then(Commands.literal("setradius")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .then(Commands.argument("radiusX", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 64))
                            .then(Commands.argument("radiusZ", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 64))
                                .executes(ctx -> {
                                    String id = StringArgumentType.getString(ctx, "id");
                                    CapturePoint cp = CapturePointManager.get(id);
                                    if (cp == null) { ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found.")); return 0; }
                                    int rx = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radiusX");
                                    int rz = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radiusZ");
                                    cp.setRadius(rx, rz);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                        "Radius of '" + id + "' set to " + rx + "x" + rz + "."), true);
                                    ding(ctx.getSource());
                                    return 1;
                                })
                            )
                        )
                    )
                )

                // /cp point tp <id>
                .then(Commands.literal("tp")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "id");
                            CapturePoint cp = CapturePointManager.get(id);
                            if (cp == null) { ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found.")); return 0; }
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            var pos = cp.getCenter();
                            player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                            ctx.getSource().sendSuccess(() -> Component.literal("Teleported to '" + id + "'."), false);
                            ding(ctx.getSource());
                            return 1;
                        })
                    )
                )

                .then(Commands.literal("list")
                    .executes(ctx -> {
                        var all = CapturePointManager.getAll();
                        if (all.isEmpty()) {
                            ctx.getSource().sendSuccess(() -> Component.literal("No capture points defined."), false);
                            return 1;
                        }
                        StringBuilder sb = new StringBuilder("Capture points:\n");
                        for (CapturePoint cp : all) {
                            Team owner = cp.getOwner();
                            sb.append("  [").append(cp.getId()).append("] ")
                              .append(cp.getCenter().toShortString())
                              .append(" | owner: ").append(owner != null ? owner.displayName : "neutral")
                              .append(" | state: ").append(cp.getState())
                              .append(" | progress: ").append(String.format("%.0f%%", cp.getProgress() * 100))
                              .append("\n");
                        }
                        ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                        return 1;
                    })
                )

                .then(Commands.literal("info")
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "id");
                            CapturePoint cp = CapturePointManager.get(id);
                            if (cp == null) {
                                ctx.getSource().sendFailure(Component.literal("Point '" + id + "' not found."));
                                return 0;
                            }
                            Team owner = cp.getOwner();
                            Team capturer = cp.getCapturer();
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                "Point: " + cp.getId() + "\n" +
                                "  Center: " + cp.getCenter().toShortString() + "\n" +
                                "  State: " + cp.getState() + "\n" +
                                "  Owner: " + (owner != null ? owner.displayName : "neutral") + "\n" +
                                "  Capturer: " + (capturer != null ? capturer.displayName : "none") + "\n" +
                                "  Progress: " + String.format("%.1f%%", cp.getProgress() * 100) + "\n" +
                                "  Requires: " + (cp.getRequiredPointId() != null ? cp.getRequiredPointId() : "none")
                            ), false);
                            return 1;
                        })
                    )
                )
            )

            .then(Commands.literal("team")
                .then(Commands.literal("join")
                    .then(Commands.argument("team", StringArgumentType.word())
                        .executes(ctx -> {
                            CommandSourceStack src = ctx.getSource();
                            ServerPlayer player = src.getPlayerOrException();
                            String teamName = StringArgumentType.getString(ctx, "team").toLowerCase();
                            Team target = switch (teamName) {
                                case "red" -> Team.RED;
                                case "blue" -> Team.BLUE;
                                default -> null;
                            };
                            if (target == null) {
                                src.sendFailure(Component.literal("Unknown team. Use 'red' or 'blue'."));
                                return 0;
                            }
                            for (Team t : Team.values()) t.removeMember(player.getUUID());
                            target.addMember(player.getUUID());
                            src.sendSuccess(() -> Component.literal(target.color + "You joined team " + target.displayName + "!"), false);
                            ding(src);
                            return 1;
                        })
                    )
                )

                .then(Commands.literal("leave")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        for (Team t : Team.values()) t.removeMember(player.getUUID());
                        ctx.getSource().sendSuccess(() -> Component.literal("You left your team."), false);
                        ding(ctx.getSource());
                        return 1;
                    })
                )

                .then(Commands.literal("add")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("team", StringArgumentType.word())
                            .executes(ctx -> {
                                ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                String teamName = StringArgumentType.getString(ctx, "team").toLowerCase();
                                Team team = switch (teamName) {
                                    case "red" -> Team.RED;
                                    case "blue" -> Team.BLUE;
                                    default -> null;
                                };
                                if (team == null) {
                                    ctx.getSource().sendFailure(Component.literal("Unknown team."));
                                    return 0;
                                }
                                for (Team t : Team.values()) t.removeMember(target.getUUID());
                                team.addMember(target.getUUID());
                                ctx.getSource().sendSuccess(() -> Component.literal(
                                    "Added " + target.getName().getString() + " to team " + team.displayName), true);
                                ding(ctx.getSource());
                                return 1;
                            })
                        )
                    )
                )

                .then(Commands.literal("remove")
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                            for (Team t : Team.values()) t.removeMember(target.getUUID());
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                target.getName().getString() + " removed from all teams."), true);
                            ding(ctx.getSource());
                            return 1;
                        })
                    )
                )

                .then(Commands.literal("list")
                    .executes(ctx -> {
                        StringBuilder sb = new StringBuilder();
                        for (Team t : Team.values()) {
                            sb.append(t.color).append(t.displayName).append(": ")
                              .append(t.getMembers().size()).append(" players\n");
                        }
                        ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                        return 1;
                    })
                )

                // /cp team info <red|blue>
                .then(Commands.literal("info")
                    .then(Commands.argument("team", StringArgumentType.word())
                        .executes(ctx -> {
                            String teamName = StringArgumentType.getString(ctx, "team").toLowerCase();
                            Team team = switch (teamName) {
                                case "red" -> Team.RED;
                                case "blue" -> Team.BLUE;
                                default -> null;
                            };
                            if (team == null) {
                                ctx.getSource().sendFailure(Component.literal("Unknown team. Use 'red' or 'blue'."));
                                return 0;
                            }
                            var server = ctx.getSource().getServer();
                            StringBuilder sb = new StringBuilder();
                            sb.append(team.color).append("Team ").append(team.displayName)
                              .append(" (").append(team.getMembers().size()).append(" players):\n");
                            for (var uuid : team.getMembers()) {
                                var profile = server.getProfileCache() != null
                                    ? server.getProfileCache().get(uuid).map(p -> p.getName()).orElse(uuid.toString())
                                    : uuid.toString();
                                sb.append("  - ").append(profile).append("\n");
                            }
                            if (team.getMembers().isEmpty()) sb.append("  (empty)");
                            ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                            return 1;
                        })
                    )
                )

                .then(Commands.literal("clear")
                    .executes(ctx -> {
                        Team.clearAll();
                        ctx.getSource().sendSuccess(() -> Component.literal("All teams cleared."), true);
                        ding(ctx.getSource());
                        return 1;
                    })
                )
            )

            .then(Commands.literal("reset")
                .then(Commands.literal("all")
                    .executes(ctx -> {
                        CapturePointManager.getAll().forEach(CapturePoint::reset);
                        Team.clearAll();
                        ctx.getSource().sendSuccess(() -> Component.literal("All points reset and teams cleared."), true);
                        ding(ctx.getSource());
                        return 1;
                    })
                )
            )

            .then(Commands.literal("save")
                .executes(ctx -> {
                    CapturePointSave.save(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.literal("Capture points saved."), true);
                    ding(ctx.getSource());
                    return 1;
                })
            )

            .then(Commands.literal("load")
                .executes(ctx -> {
                    CapturePointSave.load(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.literal("Capture points loaded."), true);
                    ding(ctx.getSource());
                    return 1;
                })
            )
        );
    }

    private static int createPoint(CommandSourceStack src, String id, String teamName, String name) {
        if (CapturePointManager.exists(id)) {
            src.sendFailure(Component.literal("Point '" + id + "' already exists."));
            return 0;
        }
        var pos = src.getPosition();
        var blockPos = new net.minecraft.core.BlockPos((int) pos.x, (int) pos.y, (int) pos.z);
        CapturePoint cp = CapturePointManager.create(id, blockPos);
        if (name != null) cp.setDisplayName(name);

        String teamMsg = "";
        if (teamName != null) {
            Team team = switch (teamName.toLowerCase()) {
                case "red" -> Team.RED;
                case "blue" -> Team.BLUE;
                default -> null;
            };
            if (team == null) {
                src.sendFailure(Component.literal("Unknown team '" + teamName + "'. Use 'red' or 'blue'."));
                CapturePointManager.remove(id);
                return 0;
            }
            cp.setDefaultTeam(team);
            teamMsg = " (team: " + team.displayName + ")";
        }

        final String msg = "Created capture point '" + id + "' at " + blockPos.toShortString() + teamMsg;
        src.sendSuccess(() -> Component.literal(msg), true);
        ding(src);
        return 1;
    }
}
