package net.donila.friend.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Имена;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Появление;
import net.donila.friend.okno.ОкноБориСервер;
import net.donila.friend.owner.Владение;
import net.donila.friend.owner.НастройкиХозяина;
import net.donila.friend.owner.ОшейникСервер;
import net.donila.friend.owner.Цвета;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Spots;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.command.suggestion.SuggestionProviders;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.server.command.SummonCommand;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.command.argument.RegistryEntryReferenceArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.registry.entry.RegistryEntry.Reference;

public final class BoryaCommand {
    private static final int ДАЛЬ_НЕ_БОЛЬШЕ = 64;
    private static final int ПО_ВЫСОТЕ = 12;
    private static final float РАЗБРОС_ГРАДУСОВ = 30.0F;
    private static final int РАЗБРОС_БЛОКОВ = 3;
    private static final int ЖРЕБИЕВ = 24;
    private static final double НЕ_ВПЛОТНУЮ = 1.5;
    private static final boolean ДЛЯ_РЕБЯТ = BoryaCommand.class.getClassLoader().getResource("mcfriend-dlya-rebyat.txt") != null;

    private BoryaCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT
            .register(
                (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)CommandManager.literal("боря")
                                .requires(кто -> true))
                            .then(CommandManager.literal("очнись").requires(кто -> кто.hasPermissionLevel(2)).executes(c -> очнись((ServerCommandSource)c.getSource()))))
                        .then(
                            ((LiteralArgumentBuilder)CommandManager.literal("новый").executes(c -> новый((ServerCommandSource)c.getSource(), 1)))
                                .then(
                                    CommandManager.argument("сколько", IntegerArgumentType.integer(1, 64))
                                        .executes(c -> новый((ServerCommandSource)c.getSource(), IntegerArgumentType.getInteger(c, "сколько")))
                                )
                        )
                        .then(
                            ((LiteralArgumentBuilder)CommandManager.literal("удалить").executes(c -> удалитьБлижнюю((ServerCommandSource)c.getSource())))
                                .then(CommandManager.literal("всех").executes(c -> удалитьВсе((ServerCommandSource)c.getSource())))
                                .then(
                                    CommandManager.literal("имя")
                                        .then(
                                            CommandManager.argument("имя", StringArgumentType.greedyString())
                                                .executes(
                                                    c -> удалитьИмя(
                                                        (ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "имя")
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(CommandManager.literal("список").executes(c -> список((ServerCommandSource)c.getSource())))
                        .then(
                            CommandManager.literal("цвет")
                                .executes(c -> открытьЦвет((ServerCommandSource)c.getSource()))
                                .then(
                                    CommandManager.argument("цвет", StringArgumentType.greedyString())
                                        .executes(c -> цвет((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цвет")))
                                )
                        )
                        .then(
                            CommandManager.literal("чат")
                                .then(CommandManager.literal("хозяин").executes(c -> чат((ServerCommandSource)c.getSource(), Владение.Чат.ХОЗЯИН)))
                                .then(CommandManager.literal("избранные").executes(c -> чат((ServerCommandSource)c.getSource(), Владение.Чат.ИЗБРАННЫЕ)))
                                .then(CommandManager.literal("все").executes(c -> чат((ServerCommandSource)c.getSource(), Владение.Чат.ВСЕ)))
                        )
                        .then(
                            CommandManager.literal("имя")
                                .then(CommandManager.literal("хозяин").executes(c -> имя((ServerCommandSource)c.getSource(), Владение.Имена.ХОЗЯИН)))
                                .then(CommandManager.literal("друзья").executes(c -> имя((ServerCommandSource)c.getSource(), Владение.Имена.ДРУЗЬЯ)))
                                .then(CommandManager.literal("все").executes(c -> имя((ServerCommandSource)c.getSource(), Владение.Имена.ВСЕ)))
                        )
                        .then(
                            CommandManager.literal("слышит")
                                .then(CommandManager.argument("ник", StringArgumentType.word()).executes(c -> слышит((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "ник"))))
                        )
                        .then(
                            CommandManager.literal("друг")
                                .then(CommandManager.argument("ник", StringArgumentType.word()).executes(c -> друг((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "ник"))))
                        )
                        .then(
                            CommandManager.literal("враг")
                                .then(CommandManager.argument("ник", StringArgumentType.word()).executes(c -> враг((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "ник"))))
                                .then(CommandManager.literal("нет").then(CommandManager.argument("ник", StringArgumentType.word()).executes(c -> неВраг((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "ник")))))
                                .then(CommandManager.literal("список").executes(c -> враги((ServerCommandSource)c.getSource())))
                        )
                        .then(CommandManager.literal("кто").executes(c -> кто((ServerCommandSource)c.getSource())))
                        .then(
                            CommandManager.literal("атакуй")
                                .then(CommandManager.literal("всех").executes(c -> атака((ServerCommandSource)c.getSource(), Владение.Атака.ВСЕХ)))
                                .then(CommandManager.literal("опасность").executes(c -> атака((ServerCommandSource)c.getSource(), Владение.Атака.ОПАСНОСТЬ)))
                        )
                        .then(CommandManager.literal("админ").requires(кто -> кто.hasPermissionLevel(2))
                            .then(
                                ((LiteralArgumentBuilder)CommandManager.literal("новый")
                                    .then(
                                        CommandManager.argument("цель", StringArgumentType.string())
                                            .executes(c -> админНовый((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"), 1))
                                            .then(
                                                CommandManager.argument("сколько", IntegerArgumentType.integer(1, 64))
                                                    .executes(c -> админНовый((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"), IntegerArgumentType.getInteger(c, "сколько")))
                                            )
                                    ))
                            )
                            .then(
                                CommandManager.literal("удалить")
                                    .then(CommandManager.argument("цель", StringArgumentType.string()).executes(c -> админУдалить((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"))))
                            )
                            .then(
                                ((LiteralArgumentBuilder)CommandManager.literal("очки")
                                    .then(
                                        CommandManager.literal("очистить")
                                            .then(CommandManager.argument("цель", StringArgumentType.string()).executes(c -> админОчиститьОчки((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"))))
                                    ))
                                    .then(
                                        CommandManager.argument("цель", StringArgumentType.string())
                                            .then(очкиВетки("borya", "borya"))
                                            .then(очкиВетки("fight", "fight"))
                                            .then(очкиВетки("mine", "mine"))
                                    )
                            )
                            .then(
                                ((LiteralArgumentBuilder)CommandManager.literal("навыки")
                                    .then(
                                        CommandManager.argument("цель", StringArgumentType.string())
                                            .then(CommandManager.literal("очистить").executes(c -> админОчиститьНавыки((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"), "")))
                                            .then(CommandManager.literal("очистить_borya").executes(c -> админОчиститьНавыки((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"), "borya")))
                                            .then(CommandManager.literal("очистить_fight").executes(c -> админОчиститьНавыки((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"), "fight")))
                                            .then(CommandManager.literal("очистить_mine").executes(c -> админОчиститьНавыки((ServerCommandSource)c.getSource(), StringArgumentType.getString(c, "цель"), "mine")))
                                            .then(узел("выдать"))
                                            .then(узел("забрать"))
                                    ))
                            )
                        )
                        .then(
                            ((LiteralArgumentBuilder)CommandManager.literal("моб").requires(кто -> кто.hasPermissionLevel(2)))
                                .then(
                                    ((RequiredArgumentBuilder)((RequiredArgumentBuilder)места(
                                                CommandManager.argument("кто", RegistryEntryReferenceArgumentType.registryEntry(registry, RegistryKeys.field_41266))
                                                    .suggests(SuggestionProviders.SUMMONABLE_ENTITIES),
                                                false
                                            ))
                                            .then(слово("дома", false, BoryaCommand.Где.ДОМА)))
                                        .then(места(CommandManager.argument("блоков", IntegerArgumentType.integer(1, 64)), true))
                                )
                        )
                )
            );
    }

    private static <T extends ArgumentBuilder<ServerCommandSource, T>> T места(T узел, boolean сЧислом) {
        return (T)узел.executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, false))
            .then(CommandManager.literal("шлем").executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, true)))
            .then(слово("сзади", сЧислом, BoryaCommand.Где.СЗАДИ))
            .then(CommandManager.literal("от").then(слово("тебя", сЧислом, BoryaCommand.Где.ОТ_ТЕБЯ)))
            .then(CommandManager.literal("за").then(слово("тобой", сЧислом, BoryaCommand.Где.ЗА_ТОБОЙ)))
            .then(CommandManager.literal("у").then(слово("тебя", сЧислом, BoryaCommand.Где.У_ТЕБЯ)));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> слово(String слово, boolean сЧислом, BoryaCommand.Где где) {
        return (LiteralArgumentBuilder<ServerCommandSource>)((LiteralArgumentBuilder)CommandManager.literal(слово).executes(c -> моб(c, сЧислом, где, false)))
            .then(CommandManager.literal("шлем").executes(c -> моб(c, сЧислом, где, true)));
    }

    private static int новый(ServerCommandSource откуда, int сколько) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Борю можно позвать только от лица игрока"));
            return 0;
        }

        for (BoryaEntity старый : ОкноБориСервер.всеБори(игрок.server)) {
            Имена.обеспечить(старый);
        }

        List<String> новые = new ArrayList<>();

        for (int раз = 0; раз < сколько; раз++) {
            BoryaEntity боря = Появление.появиться(игрок);
            if (боря == null) {
                break;
            }

            Имена.обеспечить(боря);
            новые.add(боря.getName().getString());
        }

        int всего = новые.size();
        String кого = String.join(", ", новые);
        откуда.sendFeedback(
            () -> Text.literal(всего == 0 ? "Не вышло позвать Борю" : ("Позвал: " + кого)),
            false
        );
        return всего;
    }

    private static int удалитьБлижнюю(ServerCommandSource откуда) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Борю можно удалить только от лица игрока"));
            return 0;
        }

        BoryaEntity боря = ОкноБориСервер.чей(игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Бори рядом нет"));
            return 0;
        }

        String имя = боря.getName().getString();
        боря.discard();
        откуда.sendFeedback(() -> Text.literal("Удалил Борю: " + имя), false);
        return 1;
    }

    private static int удалитьВсе(ServerCommandSource откуда) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Борь можно удалить только от лица игрока"));
            return 0;
        }

        int сколько = 0;

        for (ServerWorld мир : откуда.getServer().getWorlds()) {
            for (BoryaEntity боря : new ArrayList<>(мир.getEntitiesByType(ModEntities.BORYA, BoryaEntity::isAlive))) {
                if (боря.владение().можетУправлять(игрок)) {
                    боря.discard();
                    сколько++;
                }
            }
        }

        int всего = сколько;
        откуда.sendFeedback(() -> Text.literal("Удалил Борь: " + всего), false);
        return всего;
    }

    private static int удалитьИмя(ServerCommandSource откуда, String имя) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Борю можно удалить только от лица игрока"));
            return 0;
        }

        String искомое = имя.trim();
        int сколько = 0;

        for (ServerWorld мир : откуда.getServer().getWorlds()) {
            for (BoryaEntity боря : new ArrayList<>(мир.getEntitiesByType(ModEntities.BORYA, BoryaEntity::isAlive))) {
                if (боря.владение().можетУправлять(игрок) && боря.getName().getString().equalsIgnoreCase(искомое)) {
                    боря.discard();
                    сколько++;
                }
            }
        }

        int всего = сколько;
        откуда.sendFeedback(
            () -> Text.literal(всего == 0 ? "Бори с именем «" + искомое + "» нет" : ("Удалил Борь: " + всего)), false
        );
        return всего;
    }

    private static int список(ServerCommandSource откуда) {
        List<BoryaEntity> все = ОкноБориСервер.всеБори(откуда.getServer());
        if (все.isEmpty()) {
            откуда.sendFeedback(() -> Text.literal("Борь нет"), false);
            return 0;
        }

        откуда.sendFeedback(() -> Text.literal("Наши Бори (" + все.size() + "):"), false);

        for (BoryaEntity боря : все) {
            String имя = боря.getName().getString();
            String где = боря.getWorld().getRegistryKey().getValue().getPath();
            BlockPos п = боря.getBlockPos();
            откуда.sendFeedback(() -> Text.literal("• " + имя + " — " + п.toShortString() + " [" + где + "]"), false);
        }

        return все.size();
    }

    private static int очнись(ServerCommandSource откуда) {
        int сколько = 0;

        for (ServerWorld мир : откуда.getServer().getWorlds()) {
            for (BoryaEntity боря : мир.getEntitiesByType(ModEntities.BORYA, BoryaEntity::погиб)) {
                боря.очнуться();
                сколько++;
            }
        }

        int всего = сколько;
        откуда.sendFeedback(() -> Text.literal(всего == 0 ? "Боря и так в сознании" : "Боря очнулся"), false);
        return всего;
    }

    private static int открытьЦвет(ServerCommandSource откуда) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Цвет ошейника выбирает только игрок"));
            return 0;
        }

        ОшейникСервер.показатьМеню(игрок, true);
        откуда.sendFeedback(() -> Text.literal("Открыл выбор цвета ошейника"), false);
        return 1;
    }

    private static int цвет(ServerCommandSource откуда, String сырое) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Цвет ошейника выбирает только игрок"));
            return 0;
        }

        Integer цвет = Цвета.разобрать(сырое);
        if (цвет == null) {
            откуда.sendError(Text.literal("Не понял цвет «" + сырое + "». Можно: красный, зелёный, #RRGGBB, 255,128,0."));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        НастройкиХозяина.задатьЦвет(игрок.getUuid(), цвет);
        боря.цветОшейника(цвет);
        откуда.sendFeedback(() -> Text.literal("Ошейник Бори: " + Цвета.вКод(цвет)), false);
        return 1;
    }

    private static int чат(ServerCommandSource откуда, Владение.Чат кому) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это настраивает только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        боря.владение().чат(кому);
        String словами = switch (кому) {
            case ХОЗЯИН -> "только хозяину";
            case ИЗБРАННЫЕ -> "хозяину и избранным";
            case ВСЕ -> "всем в чат";
        };
        откуда.sendFeedback(() -> Text.literal(боря.getName().getString() + " говорит " + словами), false);
        return 1;
    }

    private static int имя(ServerCommandSource откуда, Владение.Имена кому) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это настраивает только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        боря.владение().именаКому(кому);
        боря.обновитьВладение();
        String словами = switch (кому) {
            case ХОЗЯИН -> "только ты";
            case ДРУЗЬЯ -> "ты и друзья";
            case ВСЕ -> "все";
        };
        откуда.sendFeedback(() -> Text.literal("Имя Бори видят: " + словами), false);
        return 1;
    }

    private static int атака(ServerCommandSource откуда, Владение.Атака какая) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это настраивает только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        боря.владение().атака(какая);
        боря.обновитьВладение();
        String словами = switch (какая) {
            case ВСЕХ -> "всех враждебных";
            case ОПАСНОСТЬ -> "тех, кто опасен для тебя";
            case УДАРИЛ_ИГРОКА -> "кого ударил ты";
            case УДАРИЛ_ИГРОКА_ОТВЕТ -> "кто ударил тебя";
            case АГРИТСЯ_НА_ИГРОКА -> "кто нацелился на тебя";
        };
        откуда.sendFeedback(() -> Text.literal("Боря атакует: " + словами), false);
        return 1;
    }

    private static int слышит(ServerCommandSource откуда, String ник) {        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это настраивает только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        ServerPlayerEntity кого = игрок.server.getPlayerManager().getPlayer(ник);
        if (кого == null) {
            откуда.sendError(Text.literal("Игрока «" + ник + "» нет на сервере"));
            return 0;
        }

        boolean теперь = боря.владение().убратьСлушателя(кого) ? false : боря.владение().добавитьСлушателя(кого);
        откуда.sendFeedback(
            () -> Text.literal(теперь ? ("Теперь " + ник + " слышит Борю") : (ник + " больше не слышит Борю")), false
        );
        return 1;
    }

    private static int друг(ServerCommandSource откуда, String ник) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это настраивает только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        ServerPlayerEntity кого = игрок.server.getPlayerManager().getPlayer(ник);
        if (кого == null) {
            откуда.sendError(Text.literal("Игрока «" + ник + "» нет на сервере"));
            return 0;
        }

        if (кого == игрок) {
            откуда.sendError(Text.literal("Ты и так хозяин"));
            return 0;
        }

        boolean теперь = боря.владение().запретить(кого) ? false : боря.владение().разрешить(кого);
        откуда.sendFeedback(
            () -> Text.literal(теперь ? (ник + " теперь может командовать Борей") : (ник + " больше не может командовать Борей")), false
        );
        return 1;
    }

    private static int враг(ServerCommandSource откуда, String ник) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это настраивает только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        ServerPlayerEntity кого = игрок.server.getPlayerManager().getPlayer(ник);
        if (кого == null) {
            откуда.sendError(Text.literal("Игрока «" + ник + "» нет на сервере"));
            return 0;
        }

        if (!боря.владение().отметитьВрагом(кого)) {
            откуда.sendError(Text.literal("Нельзя: " + ник + " — хозяин или друг Бори"));
            return 0;
        }

        откуда.sendFeedback(() -> Text.literal(боря.getName().getString() + " теперь враг " + ник), false);
        return 1;
    }

    private static int неВраг(ServerCommandSource откуда, String ник) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это настраивает только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        ServerPlayerEntity кого = игрок.server.getPlayerManager().getPlayer(ник);
        if (кого == null || !боря.владение().простить(кого)) {
            откуда.sendError(Text.literal(ник + " и так не враг"));
            return 0;
        }

        откуда.sendFeedback(() -> Text.literal(боря.getName().getString() + " больше не злится на " + ник), false);
        return 1;
    }

    private static int враги(ServerCommandSource откуда) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это смотрит только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        List<String> кто = new ArrayList<>();
        for (java.util.UUID один : боря.владение().враги()) {
            ServerPlayerEntity игрок2 = игрок.server.getPlayerManager().getPlayer(один);
            кто.add(игрок2 == null ? один.toString().substring(0, 8) : игрок2.getGameProfile().getName());
        }

        откуда.sendFeedback(
            () -> Text.literal(кто.isEmpty() ? "У Бори нет врагов" : ("Враги Бори: " + String.join(", ", кто))), false
        );
        return кто.size();
    }

    private static int кто(ServerCommandSource откуда) {
        if (!(откуда.getEntity() instanceof ServerPlayerEntity игрок)) {
            откуда.sendError(Text.literal("Это смотрит только игрок"));
            return 0;
        }

        BoryaEntity боря = свой(откуда, игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Твоей Бори рядом нет"));
            return 0;
        }

        String хозяин = боря.владение().имяХозяина();
        String чат = switch (боря.владение().чат()) {
            case ХОЗЯИН -> "только хозяину";
            case ИЗБРАННЫЕ -> "хозяину и избранным";
            case ВСЕ -> "всем";
        };
        String цвет = Цвета.вКод(боря.цветОшейника());
        откуда.sendFeedback(
            () -> Text.literal(
                боря.getName().getString()
                    + ": хозяин " + (хозяин == null || хозяин.isEmpty() ? "—" : хозяин)
                    + ", друзей " + боря.владение().управляющие().size()
                    + ", врагов " + боря.владение().враги().size()
                    + ", говорит " + чат
                    + ", ошейник " + цвет
            ),
            false
        );
        return 1;
    }

    private static LiteralArgumentBuilder<ServerCommandSource> очкиВетки(String имя, String код) {
        return (LiteralArgumentBuilder<ServerCommandSource>)CommandManager.literal(имя)
            .then(
                CommandManager.argument("сколько", IntegerArgumentType.integer(-100000, 100000))
                    .executes(
                        c -> админОчки(
                            (ServerCommandSource)c.getSource(),
                            StringArgumentType.getString(c, "цель"),
                            код,
                            IntegerArgumentType.getInteger(c, "сколько")
                        )
                    )
            );
    }

    private static LiteralArgumentBuilder<ServerCommandSource> узел(String действие) {
        return (LiteralArgumentBuilder<ServerCommandSource>)CommandManager.literal(действие)
            .then(
                CommandManager.argument("ветка", StringArgumentType.word())
                    .then(
                        CommandManager.argument("id", StringArgumentType.word())
                            .executes(
                                c -> админНавык(
                                    (ServerCommandSource)c.getSource(),
                                    StringArgumentType.getString(c, "цель"),
                                    StringArgumentType.getString(c, "ветка"),
                                    StringArgumentType.getString(c, "id"),
                                    "выдать".equals(действие)
                                )
                            )
                    )
            );
    }

    private static List<ServerPlayerEntity> админЦели(ServerCommandSource откуда, String цель) {
        List<ServerPlayerEntity> все = new ArrayList<>();
        if (цель == null) {
            return все;
        }

        if ("@a".equalsIgnoreCase(цель)) {
            все.addAll(откуда.getServer().getPlayerManager().getPlayerList());
            return все;
        }

        if ("@s".equalsIgnoreCase(цель)) {
            if (откуда.getEntity() instanceof ServerPlayerEntity игрок) {
                все.add(игрок);
            }

            return все;
        }

        if ("@p".equalsIgnoreCase(цель)) {
            Vec3d тут = откуда.getPosition();
            ServerPlayerEntity ближе = null;
            double даль = Double.MAX_VALUE;

            for (ServerPlayerEntity игрок : откуда.getServer().getPlayerManager().getPlayerList()) {
                double д = игрок.squaredDistanceTo(тут);
                if (д < даль) {
                    даль = д;
                    ближе = игрок;
                }
            }

            if (ближе != null) {
                все.add(ближе);
            }

            return все;
        }

        ServerPlayerEntity один = откуда.getServer().getPlayerManager().getPlayer(цель);
        if (один != null) {
            все.add(один);
        }

        return все;
    }

    private static int админНовый(ServerCommandSource откуда, String цель, int сколько) {
        int сделано = 0;

        for (ServerPlayerEntity игрок : админЦели(откуда, цель)) {
            for (int i = 0; i < сколько; i++) {
                BoryaEntity боря = Появление.появиться(игрок);
                if (боря == null) {
                    break;
                }

                Имена.обеспечить(боря);
                сделано++;
            }
        }

        int всего = сделано;
        откуда.sendFeedback(() -> Text.literal(всего == 0 ? "Не вышло создать Борю" : ("Создал Борь: " + всего)), false);
        return всего;
    }

    private static int админУдалить(ServerCommandSource откуда, String цель) {
        List<ServerPlayerEntity> цели = админЦели(откуда, цель);
        int удалено = 0;

        for (ServerWorld мир : откуда.getServer().getWorlds()) {
            for (BoryaEntity боря : new ArrayList<>(мир.getEntitiesByType(ModEntities.BORYA, BoryaEntity::isAlive))) {
                for (ServerPlayerEntity игрок : цели) {
                    if (боря.владение().хозяин(игрок)) {
                        боря.discard();
                        удалено++;
                        break;
                    }
                }
            }
        }

        int всего = удалено;
        откуда.sendFeedback(() -> Text.literal("Удалил Борь: " + всего), false);
        return всего;
    }

    private static int админОчки(ServerCommandSource откуда, String цель, String ветка, int сколько) {
        int изменено = 0;

        for (ServerPlayerEntity игрок : админЦели(откуда, цель)) {
            WorldSkills.админОчки(игрок.getUuid(), ветка, сколько);
            изменено++;
        }

        int всего = изменено;
        откуда.sendFeedback(() -> Text.literal("Очки изменены у игроков: " + всего), false);
        return всего;
    }

    private static int админОчиститьОчки(ServerCommandSource откуда, String цель) {
        int изменено = 0;

        for (ServerPlayerEntity игрок : админЦели(откуда, цель)) {
            WorldSkills.админОчиститьОчки(игрок.getUuid(), "");
            изменено++;
        }

        int всего = изменено;
        откуда.sendFeedback(() -> Text.literal("Доступные очки очищены у игроков: " + всего), false);
        return всего;
    }

    private static int админОчиститьНавыки(ServerCommandSource откуда, String цель, String ветка) {
        int изменено = 0;

        for (ServerPlayerEntity игрок : админЦели(откуда, цель)) {
            WorldSkills.админОчиститьНавыки(игрок.getUuid(), ветка);
            изменено++;
        }

        int всего = изменено;
        откуда.sendFeedback(() -> Text.literal("Навыки очищены у игроков: " + всего), false);
        return всего;
    }

    private static int админНавык(ServerCommandSource откуда, String цель, String ветка, String узел, boolean открыть) {
        int изменено = 0;

        for (ServerPlayerEntity игрок : админЦели(откуда, цель)) {
            WorldSkills.админНавык(игрок.getUuid(), ветка, узел, открыть);
            изменено++;
        }

        int всего = изменено;
        откуда.sendFeedback(
            () -> Text.literal((открыть ? "Выдал навык " : "Забрал навык ") + узел + " у игроков: " + всего), false
        );
        return всего;
    }

    private static BoryaEntity свой(ServerCommandSource откуда, ServerPlayerEntity игрок) {        BoryaEntity боря = ОкноБориСервер.чей(игрок);
        if (боря != null && боря.владение().безХозяина()) {
            боря.владение().назначить(игрок);
            боря.цветОшейника(НастройкиХозяина.цвет(игрок.getUuid()));
        }

        return боря;
    }

    private static int моб(CommandContext<ServerCommandSource> c, boolean сЧислом, BoryaCommand.Где где, boolean шлем) throws CommandSyntaxException {
        ServerCommandSource откуда = (ServerCommandSource)c.getSource();
        Reference<EntityType<?>> кто = RegistryEntryReferenceArgumentType.getSummonableEntityType(c, "кто");
        int блоков = сЧислом ? IntegerArgumentType.getInteger(c, "блоков") : где.даль;
        ServerWorld мир = откуда.getWorld();
        Vec3d я = откуда.getPosition();
        BoryaEntity боря = null;

        for (BoryaEntity любой : мир.getEntitiesByType(ModEntities.BORYA, всякий -> true)) {
            if (боря == null || любой.squaredDistanceTo(я) < боря.squaredDistanceTo(я)) {
                боря = любой;
            }
        }

        if (боря == null) {
            откуда.sendError(Text.literal("Бори в этом мире нет"));
            return 0;
        } else if (где == BoryaCommand.Где.ДОМА && боря.дом().дом() == null) {
            откуда.sendError(Text.literal("У Бори нет дома"));
            return 0;
        } else {
            double рост = ((EntityType)кто.comp_349()).getDimensions().comp_2186();
            Random жребий = мир.getRandom();
            BlockPos ноги = где == BoryaCommand.Где.ДОМА ? вДоме(мир, боря, рост, жребий) : снаружи(откуда, боря, где, блоков, рост, жребий);
            if (ноги == null) {
                откуда.sendError(
                    Text.literal(где == BoryaCommand.Где.ДОМА ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе")
                );
                return 0;
            } else {
                Entity моб = SummonCommand.summon(откуда, кто, Vec3d.ofBottomCenter(ноги), new NbtCompound(), true);
                boolean вШлеме = шлем && моб instanceof MobEntity;
                if (вШлеме) {
                    ItemStack каска = new ItemStack(Items.field_8267);
                    каска.set(DataComponentTypes.field_49630, new UnbreakableComponent(false));
                    ((MobEntity)моб).equipStack(EquipmentSlot.field_6169, каска);
                    ((MobEntity)моб).setEquipmentDropChance(EquipmentSlot.field_6169, 0.0F);
                }

                Vec3d от = где.отТебя() ? я : боря.getPos();
                long вышло = Math.round(Math.hypot(моб.getX() - от.x, моб.getZ() - от.z));
                String сказать = (где == BoryaCommand.Где.ДОМА ? ", " : ", " + вышло + " бл. ") + где.словами + (вШлеме ? ", в шлеме" : "");
                откуда.sendFeedback(() -> Text.literal("Поставил: ").append(моб.getDisplayName()).append(сказать), false);
                return 1;
            }
        }
    }

    private static BlockPos снаружи(ServerCommandSource откуда, BoryaEntity боря, BoryaCommand.Где где, int блоков, double рост, Random жребий) {
        ServerWorld мир = откуда.getWorld();
        Vec3d я = откуда.getPosition();
        Vec3d середина = где.отТебя() ? я : боря.getPos();

        float курс = switch (где) {
            case СЗАДИ -> боря.bodyYaw + 180.0F;
            case ОТ_ТЕБЯ -> Math.hypot(боря.getX() - я.x, боря.getZ() - я.z) < 0.5
                ? боря.bodyYaw
                : (float)Math.toDegrees(Math.atan2(-(боря.getX() - я.x), боря.getZ() - я.z));
            case ЗА_ТОБОЙ -> откуда.getRotation().y + 180.0F;
            case У_ТЕБЯ -> жребий.nextFloat() * 360.0F;
            default -> боря.bodyYaw;
        };
        int разброс = Math.min(3, блоков / 3);

        for (int раз = 0; раз < 24; раз++) {
            float угол = где == BoryaCommand.Где.У_ТЕБЯ ? жребий.nextFloat() * 360.0F : курс + (жребий.nextFloat() * 2.0F - 1.0F) * 30.0F;
            int даль = Math.max(1, блоков + жребий.nextInt(2 * разброс + 1) - разброс);
            BlockPos ноги = встать(мир, середина, угол, даль, рост);
            if (ноги != null && неВплотную(ноги, боря, я)) {
                return ноги;
            }
        }

        for (int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); даль--) {
            BlockPos ноги = встать(мир, середина, курс, даль, рост);
            if (ноги != null && неВплотную(ноги, боря, я)) {
                return ноги;
            }
        }

        return null;
    }

    private static BlockPos встать(ServerWorld мир, Vec3d середина, float курс, int даль, double рост) {
        float угол = курс * (float) (Math.PI / 180.0);
        return Spots.ground(
            мир,
            MathHelper.floor(середина.x - MathHelper.sin(угол) * даль),
            MathHelper.floor(середина.z + MathHelper.cos(угол) * даль),
            MathHelper.floor(середина.y),
            12,
            12,
            рост
        );
    }

    private static boolean неВплотную(BlockPos ноги, BoryaEntity боря, Vec3d я) {
        Vec3d тут = Vec3d.ofBottomCenter(ноги);
        return Math.hypot(тут.x - боря.getX(), тут.z - боря.getZ()) >= 1.5
            && Math.hypot(тут.x - я.x, тут.z - я.z) >= 1.5;
    }

    private static BlockPos вДоме(ServerWorld мир, BoryaEntity боря, double рост, Random жребий) {
        List<BlockPos> места = new ArrayList<>(Burrow.местаДома(боря, мир, Double.MAX_VALUE));
        места.removeIf(
            p -> Math.hypot(p.getX() + 0.5 - боря.getX(), p.getZ() + 0.5 - боря.getZ()) < 1.5
                || Spots.ground(мир, p.getX(), p.getZ(), p.getY(), 0, 0, рост) == null
        );
        return места.isEmpty() ? null : места.get(жребий.nextInt(места.size()));
    }

    private static enum Где {
        ПЕРЕД("перед Борей", 20),
        СЗАДИ("за спиной у Бори", 20),
        ОТ_ТЕБЯ("за Борей, с дальней от тебя стороны", 10),
        ЗА_ТОБОЙ("у тебя за спиной", 10),
        У_ТЕБЯ("рядом с тобой", 3),
        ДОМА("в доме Бори", 0);

        final String словами;
        final int даль;

        private Где(String словами, int даль) {
            this.словами = словами;
            this.даль = даль;
        }

        boolean отТебя() {
            return this == ЗА_ТОБОЙ || this == У_ТЕБЯ;
        }
    }
}
