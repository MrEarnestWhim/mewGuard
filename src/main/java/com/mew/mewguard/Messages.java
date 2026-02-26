package com.mew.mewguard;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.util.HashMap;
import java.util.Map;

public class Messages {
    private static final Map<String, String> EN = new HashMap<>();
    private static final Map<String, String> RU = new HashMap<>();

    static {
        // === ENGLISH ===
        EN.put("tool.select_info", "§6[MewGuard]§r This tool is used for territory protection. §eLMB§r - point 1, §eRMB§r - point 2");
        EN.put("tool.given", "§a§6[MewGuard]§a Golden hoe given! Use §eLMB§a/§eRMB§a to select region points.");
        EN.put("tool.pos1_set", "§aPoint 1 set: §e(%d, %d, %d)");
        EN.put("tool.pos2_set", "§aPoint 2 set: §e(%d, %d, %d)§a. Selection: §e%d blocks");
        EN.put("tool.stick_region", "§6[MewGuard]§r Region: §e%s§r (owner: §e%s§r, §e%d§r members)");
        EN.put("tool.stick_no_region", "§6[MewGuard]§7 This area is not protected.");
        EN.put("login.no_region", "§6[MewGuard]§r You don't have any territories! Create one using a §egolden hoe§r.");
        EN.put("region.created", "§aRegion '%s' created successfully! (%d blocks)");
        EN.put("region.deleted", "§aRegion '%s' deleted.");
        EN.put("region.overlap", "§cSelection overlaps with existing region '%s'!");
        EN.put("region.limit_reached", "§cYou've reached the maximum number of regions (%d).");
        EN.put("region.too_large", "§cSelection is too large! Maximum: %d blocks. Current: %d blocks.");
        EN.put("region.not_found", "§cRegion '%s' not found.");
        EN.put("region.not_owner", "§cYou are not the owner of region '%s'.");
        EN.put("region.no_selection", "§cNo selection! Use golden hoe to select two points.");
        EN.put("region.name_exists", "§cRegion with name '%s' already exists.");
        EN.put("member.added", "§aPlayer '%s' added to region '%s'.");
        EN.put("member.removed", "§aPlayer '%s' removed from region '%s'.");
        EN.put("member.already", "§cPlayer '%s' is already a member of region '%s'.");
        EN.put("member.not_found", "§cPlayer '%s' is not a member of region '%s'.");
        // member.player_not_found removed — Brigadier handles missing player errors
        EN.put("protection.denied", "§cThis territory is protected!");
        EN.put("selection.expanded_up", "§aSelection expanded up by %d. New Y range: §e%d§a to §e%d");
        EN.put("selection.expanded_down", "§aSelection expanded down by %d. New Y range: §e%d§a to §e%d");
        EN.put("selection.vert", "§aSelection expanded to full height: §e%d§a to §e%d");
        EN.put("selection.cleared", "§aSelection cleared.");
        EN.put("list.header", "§6=== Your Regions ===");
        EN.put("list.entry", "§7  - §e%s §7(%d blocks, %d members)");
        EN.put("list.empty", "§7You have no regions.");
        EN.put("listmember.header", "§6=== Regions You Are Member Of ===");
        EN.put("listmember.entry", "§7  - §e%s §7(owner: %s)");
        EN.put("listmember.empty", "§7You are not a member of any region.");
        EN.put("member.list_header", "§6=== Members of '%s' ===");
        EN.put("member.list_owner", "§7  Owner: §e%s");
        EN.put("member.list_entry", "§7  - §f%s");
        EN.put("help.header", "§6=== MewGuard Help ===");
        EN.put("help.line1", "§e/g help §7- Show this help");
        EN.put("help.line2", "§eGolden Hoe §7- LMB: point 1, RMB: point 2");
        EN.put("help.line3", "§e/g up <N> §7- Expand selection up by N blocks");
        EN.put("help.line4", "§e/g down <N> §7- Expand selection down by N blocks");
        EN.put("help.line5", "§e/g vert §7- Expand selection to full world height");
        EN.put("help.line6", "§e/g add <name> §7- Save selection as a region");
        EN.put("help.line7", "§e/g del <name> §7- Delete a region");
        EN.put("help.line8", "§e/g list §7- List your regions");
        EN.put("help.line9", "§e/g addmember <region> <player> §7- Add player to region");
        EN.put("help.line10", "§e/g delmember <region> <player> §7- Remove player from region");
        EN.put("help.line11", "§e/g listmember §7- List regions you are member of");
        EN.put("help.line12", "§e/g member <name> §7- Show members of a region");
        EN.put("help.line13", "§e/g exit §7- Clear current selection");
        EN.put("help.line14", "§eStick + RMB §7- Check if area belongs to a region");
        EN.put("admin.deleted", "§c[Admin] Region '%s' (owner: %s) deleted.");
        EN.put("admin.list_header", "§6=== All Server Regions ===");
        EN.put("admin.list_entry", "§7  - §e%s §7(owner: %s, %d blocks, %d members)");

        // === RUSSIAN ===
        RU.put("tool.select_info", "§6[MewGuard]§r Этот инструмент используется для привата территории. §eЛКМ§r - точка 1, §eПКМ§r - точка 2");
        RU.put("tool.given", "§a§6[MewGuard]§a Золотая мотыга выдана! Используйте §eЛКМ§a/§eПКМ§a для выделения точек региона.");
        RU.put("tool.pos1_set", "§aТочка 1 установлена: §e(%d, %d, %d)");
        RU.put("tool.pos2_set", "§aТочка 2 установлена: §e(%d, %d, %d)§a. Выделение: §e%d блоков");
        RU.put("tool.stick_region", "§6[MewGuard]§r Регион: §e%s§r (владелец: §e%s§r, §e%d§r участников)");
        RU.put("tool.stick_no_region", "§6[MewGuard]§7 Эта зона не защищена.");
        RU.put("login.no_region", "§6[MewGuard]§r У вас нет территорий! Создайте территорию с помощью §eзолотой мотыги§r.");
        RU.put("region.created", "§aРегион '%s' успешно создан! (%d блоков)");
        RU.put("region.deleted", "§aРегион '%s' удалён.");
        RU.put("region.overlap", "§cВыделение пересекается с существующим регионом '%s'!");
        RU.put("region.limit_reached", "§cВы достигли максимального количества регионов (%d).");
        RU.put("region.too_large", "§cВыделение слишком большое! Максимум: %d блоков. Текущий: %d блоков.");
        RU.put("region.not_found", "§cРегион '%s' не найден.");
        RU.put("region.not_owner", "§cВы не являетесь владельцем региона '%s'.");
        RU.put("region.no_selection", "§cНет выделения! Используйте золотую мотыгу для выделения двух точек.");
        RU.put("region.name_exists", "§cРегион с именем '%s' уже существует.");
        RU.put("member.added", "§aИгрок '%s' добавлен в регион '%s'.");
        RU.put("member.removed", "§aИгрок '%s' удалён из региона '%s'.");
        RU.put("member.already", "§cИгрок '%s' уже является участником региона '%s'.");
        RU.put("member.not_found", "§cИгрок '%s' не является участником региона '%s'.");
        // member.player_not_found removed — Brigadier handles missing player errors
        RU.put("protection.denied", "§cЭта территория защищена!");
        RU.put("selection.expanded_up", "§aВыделение расширено вверх на %d. Новый диапазон Y: §e%d§a до §e%d");
        RU.put("selection.expanded_down", "§aВыделение расширено вниз на %d. Новый диапазон Y: §e%d§a до §e%d");
        RU.put("selection.vert", "§aВыделение расширено на полную высоту: §e%d§a до §e%d");
        RU.put("selection.cleared", "§aВыделение очищено.");
        RU.put("list.header", "§6=== Ваши регионы ===");
        RU.put("list.entry", "§7  - §e%s §7(%d блоков, %d участников)");
        RU.put("list.empty", "§7У вас нет регионов.");
        RU.put("listmember.header", "§6=== Регионы, в которых вы участник ===");
        RU.put("listmember.entry", "§7  - §e%s §7(владелец: %s)");
        RU.put("listmember.empty", "§7Вы не являетесь участником ни одного региона.");
        RU.put("member.list_header", "§6=== Участники '%s' ===");
        RU.put("member.list_owner", "§7  Владелец: §e%s");
        RU.put("member.list_entry", "§7  - §f%s");
        RU.put("help.header", "§6=== MewGuard Справка ===");
        RU.put("help.line1", "§e/g help §7- Показать справку");
        RU.put("help.line2", "§eЗолотая мотыга §7- ЛКМ: точка 1, ПКМ: точка 2");
        RU.put("help.line3", "§e/g up <N> §7- Расширить выделение вверх на N блоков");
        RU.put("help.line4", "§e/g down <N> §7- Расширить выделение вниз на N блоков");
        RU.put("help.line5", "§e/g vert §7- Расширить выделение на всю высоту мира");
        RU.put("help.line6", "§e/g add <имя> §7- Сохранить выделение как регион");
        RU.put("help.line7", "§e/g del <имя> §7- Удалить регион");
        RU.put("help.line8", "§e/g list §7- Список ваших регионов");
        RU.put("help.line9", "§e/g addmember <регион> <игрок> §7- Добавить игрока в регион");
        RU.put("help.line10", "§e/g delmember <регион> <игрок> §7- Удалить игрока из региона");
        RU.put("help.line11", "§e/g listmember §7- Список регионов, в которых вы участник");
        RU.put("help.line12", "§e/g member <имя> §7- Показать участников региона");
        RU.put("help.line13", "§e/g exit §7- Очистить текущее выделение");
        RU.put("help.line14", "§eПалочка + ПКМ §7- Проверить, принадлежит ли зона региону");
        RU.put("admin.deleted", "§c[Админ] Регион '%s' (владелец: %s) удалён.");
        RU.put("admin.list_header", "§6=== Все регионы сервера ===");
        RU.put("admin.list_entry", "§7  - §e%s §7(владелец: %s, %d блоков, %d участников)");
    }

    public static String get(String key, String lang) {
        Map<String, String> map = "ru".equalsIgnoreCase(lang) ? RU : EN;
        return map.getOrDefault(key, EN.getOrDefault(key, key));
    }

    public static String getLang() {
        try {
            return MewGuardConfig.DEFAULT_LANGUAGE.get();
        } catch (Exception e) {
            return "en";
        }
    }

    /**
     * Get language for a specific player.
     * Priority: player's Minecraft client locale → server config → "en"
     */
    public static String getLang(ServerPlayer player) {
        try {
            String clientLang = player.clientInformation().language();
            if (clientLang != null && clientLang.startsWith("ru")) {
                return "ru";
            }
            if (clientLang != null && clientLang.startsWith("en")) {
                return "en";
            }
        } catch (Exception ignored) {}
        return getLang();
    }

    public static Component text(String key, Object... args) {
        String template = get(key, getLang());
        if (args.length > 0) {
            return Component.literal(String.format(template, args));
        }
        return Component.literal(template);
    }

    public static void sendChat(ServerPlayer player, String key, Object... args) {
        String template = get(key, getLang(player));
        Component msg = args.length > 0 ? Component.literal(String.format(template, args)) : Component.literal(template);
        player.sendSystemMessage(msg);
    }

    public static void sendActionBar(ServerPlayer player, String key, Object... args) {
        String template = get(key, getLang(player));
        Component msg = args.length > 0 ? Component.literal(String.format(template, args)) : Component.literal(template);
        player.displayClientMessage(msg, true);
    }
}
