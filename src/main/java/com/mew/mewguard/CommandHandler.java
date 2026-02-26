package com.mew.mewguard;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = MewGuard.MODID)
public class CommandHandler {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("g")
            .executes(CommandHandler::giveTool)
            .then(Commands.literal("help").executes(CommandHandler::help))
            .then(Commands.literal("up")
                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                    .executes(CommandHandler::expandUp)))
            .then(Commands.literal("down")
                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                    .executes(CommandHandler::expandDown)))
            .then(Commands.literal("vert").executes(CommandHandler::expandVert))
            .then(Commands.literal("exit").executes(CommandHandler::exitSelection))
            .then(Commands.literal("add")
                .then(Commands.argument("name", StringArgumentType.word())
                    .executes(CommandHandler::addRegion)))
            .then(Commands.literal("del")
                .then(Commands.argument("name", StringArgumentType.word())
                    .executes(CommandHandler::delRegion)))
            .then(Commands.literal("list").executes(CommandHandler::listRegions))
            .then(Commands.literal("addmember")
                .then(Commands.argument("name", StringArgumentType.word())
                    .then(Commands.argument("username", EntityArgument.player())
                        .executes(CommandHandler::addMember))))
            .then(Commands.literal("delmember")
                .then(Commands.argument("name", StringArgumentType.word())
                    .then(Commands.argument("username", EntityArgument.player())
                        .executes(CommandHandler::delMember))))
            .then(Commands.literal("listmember").executes(CommandHandler::listMemberOf))
            .then(Commands.literal("member")
                .then(Commands.argument("name", StringArgumentType.word())
                    .executes(CommandHandler::memberInfo)))
            .then(Commands.literal("admin")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("list").executes(CommandHandler::adminList))
                .then(Commands.literal("del")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .executes(CommandHandler::adminDel))))
        );
    }

    // 0. /g (no args) — give golden hoe
    private static int giveTool(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack hoe = new ItemStack(Items.GOLDEN_HOE);
        if (!player.getInventory().add(hoe)) {
            player.drop(hoe, false);
        }
        Messages.sendChat(player, "tool.given");
        return 1;
    }

    // /g exit — clear selection and stop particles
    private static int exitSelection(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        if (SelectionManager.hasCompleteSelection(player.getUUID()) || SelectionManager.getSelection(player.getUUID()) != null) {
            SelectionManager.clearSelection(player.getUUID());
            Messages.sendChat(player, "selection.cleared");
        } else {
            Messages.sendChat(player, "region.no_selection");
        }
        return 1;
    }

    // 1. /g help
    private static int help(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        Messages.sendChat(player, "help.header");
        for (int i = 1; i <= 14; i++) {
            Messages.sendChat(player, "help.line" + i);
        }
        return 1;
    }

    // 2. /g up <amount>
    private static int expandUp(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");

        if (!SelectionManager.hasCompleteSelection(player.getUUID())) {
            Messages.sendChat(player, "region.no_selection");
            return 0;
        }

        SelectionManager.expandUp(player.getUUID(), amount);

        // Clamp to world max height
        var sel = SelectionManager.getSelection(player.getUUID());
        ServerLevel level = player.serverLevel();
        int maxHeight = level.getMaxBuildHeight() - 1;
        if (sel.getPos2().getY() > maxHeight) {
            SelectionManager.expandVert(player.getUUID(), sel.getPos1().getY(), maxHeight);
            sel = SelectionManager.getSelection(player.getUUID());
        }

        Messages.sendChat(player, "selection.expanded_up", amount, sel.getPos1().getY(), sel.getPos2().getY());
        return 1;
    }

    // 3. /g down <amount>
    private static int expandDown(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");

        if (!SelectionManager.hasCompleteSelection(player.getUUID())) {
            Messages.sendChat(player, "region.no_selection");
            return 0;
        }

        SelectionManager.expandDown(player.getUUID(), amount);

        // Clamp to world min height
        var sel = SelectionManager.getSelection(player.getUUID());
        ServerLevel level = player.serverLevel();
        int minHeight = level.getMinBuildHeight();
        if (sel.getPos1().getY() < minHeight) {
            SelectionManager.expandVert(player.getUUID(), minHeight, sel.getPos2().getY());
            sel = SelectionManager.getSelection(player.getUUID());
        }

        Messages.sendChat(player, "selection.expanded_down", amount, sel.getPos1().getY(), sel.getPos2().getY());
        return 1;
    }

    // 4. /g vert
    private static int expandVert(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();

        if (!SelectionManager.hasCompleteSelection(player.getUUID())) {
            Messages.sendChat(player, "region.no_selection");
            return 0;
        }

        ServerLevel level = player.serverLevel();
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;

        SelectionManager.expandVert(player.getUUID(), minY, maxY);
        Messages.sendChat(player, "selection.vert", minY, maxY);
        return 1;
    }

    // 5. /g add <name>
    private static int addRegion(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "name");

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        if (!SelectionManager.hasCompleteSelection(player.getUUID())) {
            Messages.sendChat(player, "region.no_selection");
            return 0;
        }

        // Check if name already exists
        if (mgr.getRegion(name) != null) {
            Messages.sendChat(player, "region.name_exists", name);
            return 0;
        }

        // Check limits (skip for OPs)
        if (!player.hasPermissions(2)) {
            List<Region> owned = mgr.getRegionsByOwner(player.getUUID());
            int maxRegions = MewGuardConfig.MAX_REGIONS_PER_PLAYER.get();
            if (owned.size() >= maxRegions) {
                Messages.sendChat(player, "region.limit_reached", maxRegions);
                return 0;
            }

            long volume = SelectionManager.getVolume(player.getUUID());
            long maxVolume = MewGuardConfig.MAX_REGION_VOLUME.get();
            if (volume > maxVolume) {
                Messages.sendChat(player, "region.too_large", maxVolume, volume);
                return 0;
            }
        }

        var sel = SelectionManager.getSelection(player.getUUID());
        ResourceKey<Level> dim = sel.getDimension();

        Region region = new Region(
            name,
            player.getUUID(),
            player.getGameProfile().getName(),
            dim,
            sel.getPos1(),
            sel.getPos2()
        );

        // Check overlap
        String overlapping = mgr.checkOverlap(region);
        if (overlapping != null) {
            Messages.sendChat(player, "region.overlap", overlapping);
            return 0;
        }

        mgr.addRegion(region);
        SelectionManager.clearSelection(player.getUUID());
        Messages.sendChat(player, "region.created", name, region.getVolume());
        return 1;
    }

    // 6. /g del <name>
    private static int delRegion(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "name");

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        Region region = mgr.getRegion(name);
        if (region == null) {
            Messages.sendChat(player, "region.not_found", name);
            return 0;
        }

        if (!region.isOwner(player.getUUID()) && !player.hasPermissions(2)) {
            Messages.sendChat(player, "region.not_owner", name);
            return 0;
        }

        mgr.removeRegion(name);
        Messages.sendChat(player, "region.deleted", name);
        return 1;
    }

    // 7. /g list
    private static int listRegions(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        List<Region> regions = mgr.getRegionsByOwner(player.getUUID());
        if (regions.isEmpty()) {
            Messages.sendChat(player, "list.empty");
            return 1;
        }

        Messages.sendChat(player, "list.header");
        for (Region r : regions) {
            Messages.sendChat(player, "list.entry", r.getName(), r.getVolume(), r.getMemberCount());
        }
        return 1;
    }

    // 8. /g addmember <region> <player>
    private static int addMember(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String regionName = StringArgumentType.getString(ctx, "name");
        ServerPlayer target = EntityArgument.getPlayer(ctx, "username");

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        Region region = mgr.getRegion(regionName);
        if (region == null) {
            Messages.sendChat(player, "region.not_found", regionName);
            return 0;
        }

        if (!region.isOwner(player.getUUID()) && !player.hasPermissions(2)) {
            Messages.sendChat(player, "region.not_owner", regionName);
            return 0;
        }

        if (region.isMember(target.getUUID())) {
            Messages.sendChat(player, "member.already", target.getGameProfile().getName(), regionName);
            return 0;
        }

        region.addMember(target.getUUID(), target.getGameProfile().getName());
        mgr.setDirty();
        Messages.sendChat(player, "member.added", target.getGameProfile().getName(), regionName);
        return 1;
    }

    // 9. /g delmember <region> <player>
    private static int delMember(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String regionName = StringArgumentType.getString(ctx, "name");
        ServerPlayer target = EntityArgument.getPlayer(ctx, "username");

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        Region region = mgr.getRegion(regionName);
        if (region == null) {
            Messages.sendChat(player, "region.not_found", regionName);
            return 0;
        }

        if (!region.isOwner(player.getUUID()) && !player.hasPermissions(2)) {
            Messages.sendChat(player, "region.not_owner", regionName);
            return 0;
        }

        if (!region.getMembers().contains(target.getUUID())) {
            Messages.sendChat(player, "member.not_found", target.getGameProfile().getName(), regionName);
            return 0;
        }

        region.removeMember(target.getUUID());
        mgr.setDirty();
        Messages.sendChat(player, "member.removed", target.getGameProfile().getName(), regionName);
        return 1;
    }

    // 10. /g listmember — regions where player is a member (not owner)
    private static int listMemberOf(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        List<String> entries = new ArrayList<>();
        for (Region region : mgr.getAllRegions()) {
            if (region.getMembers().contains(player.getUUID())) {
                entries.add(region.getName() + "|" + region.getOwnerName());
            }
        }

        if (entries.isEmpty()) {
            Messages.sendChat(player, "listmember.empty");
        } else {
            Messages.sendChat(player, "listmember.header");
            for (String entry : entries) {
                String[] parts = entry.split("\\|");
                Messages.sendChat(player, "listmember.entry", parts[0], parts[1]);
            }
        }
        return 1;
    }

    // 11. /g member <name> — show members of a region
    private static int memberInfo(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String regionName = StringArgumentType.getString(ctx, "name");

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        Region region = mgr.getRegion(regionName);
        if (region == null) {
            Messages.sendChat(player, "region.not_found", regionName);
            return 0;
        }

        // Only owner or OP can see members
        if (!region.isOwner(player.getUUID()) && !player.hasPermissions(2)) {
            Messages.sendChat(player, "region.not_owner", regionName);
            return 0;
        }

        Messages.sendChat(player, "member.list_header", regionName);
        Messages.sendChat(player, "member.list_owner", region.getOwnerName());

        for (String memberName : region.getMemberNames().values()) {
            Messages.sendChat(player, "member.list_entry", memberName);
        }
        return 1;
    }

    // 12. /g admin list
    private static int adminList(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        var allRegions = mgr.getAllRegions();
        if (allRegions.isEmpty()) {
            Messages.sendChat(player, "list.empty");
            return 1;
        }

        Messages.sendChat(player, "admin.list_header");
        for (Region r : allRegions) {
            Messages.sendChat(player, "admin.list_entry", r.getName(), r.getOwnerName(), r.getVolume(), r.getMemberCount());
        }
        return 1;
    }

    // 13. /g admin del <name>
    private static int adminDel(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "name");

        RegionManager mgr = MewGuard.getRegionManager();
        if (mgr == null) return 0;

        Region region = mgr.getRegion(name);
        if (region == null) {
            Messages.sendChat(player, "region.not_found", name);
            return 0;
        }

        String ownerName = region.getOwnerName();
        mgr.removeRegion(name);
        Messages.sendChat(player, "admin.deleted", name, ownerName);
        MewGuard.LOGGER.info("Admin {} deleted region '{}' (owner: {})", player.getGameProfile().getName(), name, ownerName);
        return 1;
    }
}
