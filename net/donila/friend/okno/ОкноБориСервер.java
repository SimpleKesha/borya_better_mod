package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.task.Task;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Получил;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;

public final class ОкноБориСервер {
    static final int ЧАСТО = 10;
    static final int МИР = 5;

    private ОкноБориСервер() {
    }

    public static void register() {
        ОкноБори.ТИП.getClass();
        PayloadTypeRegistry.playC2S().register(ОкноБориОткрыть.TYPE, ОкноБориОткрыть.CODEC);
        PayloadTypeRegistry.playC2S().register(ОкноБориСменить.TYPE, ОкноБориСменить.CODEC);
        PayloadTypeRegistry.playC2S().register(ОкноБориМешок.TYPE, ОкноБориМешок.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориСостояние.TYPE, ОкноБориСостояние.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориФигура.TYPE, ОкноБориФигура.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориМир.TYPE, ОкноБориМир.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориСущества.TYPE, ОкноБориСущества.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ОкноБориОткрыть.TYPE, (просьба, context) -> context.server().execute(() -> открыть(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(
            ОкноБориСменить.TYPE, (просьба, context) -> context.server().execute(() -> сменить(context.player(), просьба.шаг()))
        );
        ServerPlayNetworking.registerGlobalReceiver(
            ОкноБориМешок.TYPE, (просьба, context) -> context.server().execute(() -> мешок(context.player()))
        );
        ServerTickEvents.END_SERVER_TICK.register(ОкноБориСервер::тик);
    }

    public static BoryaEntity чей(ServerPlayerEntity игрок) {
        BoryaEntity тут = игрок.getServerWorld()
            .getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && б.владение().можетУправлять(игрок))
            .stream()
            .min(Comparator.comparingDouble(игрок::squaredDistanceTo))
            .orElse(null);
        if (тут == null && !ДругойМир.верхний(игрок.getServerWorld())) {
            for (ServerWorld мир : игрок.server.getWorlds()) {
                if (тут == null && ДругойМир.верхний(мир)) {
                    тут = (BoryaEntity)мир.getEntitiesByType(
                            ModEntities.BORYA, б -> б.isAlive() && б.владение().можетУправлять(игрок)
                        )
                        .stream()
                        .findFirst()
                        .orElse(null);
                }
            }
        }

        return тут;
    }

    /** Все Бори, которыми игрок вправе командовать. */
    public static List<BoryaEntity> моиБори(ServerPlayerEntity игрок) {
        List<BoryaEntity> все = new ArrayList<>();

        for (ServerWorld мир : игрок.server.getWorlds()) {
            все.addAll(мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && б.владение().можетУправлять(игрок)));
        }

        все.sort(Comparator.comparingInt(BoryaEntity::getId));
        return все;
    }

    static void открыть(ServerPlayerEntity игрок) {
        BoryaEntity боря = чей(игрок);
        if (боря == null) {
            игрок.sendMessage(Text.literal("Бори в этом мире нет"), true);
        } else {
            if (боря.владение().безХозяина()) {
                боря.владение().назначить(игрок);
                боря.цветОшейника(net.donila.friend.owner.НастройкиХозяина.цвет(игрок.getUuid()));
            }

            открыть(игрок, боря);
        }
    }

    static void открыть(ServerPlayerEntity игрок, BoryaEntity боря) {
        игрок.closeHandledScreen();
        игрок.openHandledScreen(
            new SimpleNamedScreenHandlerFactory((id, твой, кто) -> new ОкноБори(id, твой, боря), Text.literal(боря.getName().getString()))
        );
        ServerPlayNetworking.send(игрок, ОкноБориСостояние.из(боря));
        ServerPlayNetworking.send(игрок, ОкноБориФигура.из(боря));
        ServerPlayNetworking.send(игрок, ОкноБориСущества.из(боря));
        if (игрок.currentScreenHandler instanceof ОкноБори окно) {
            послатьМир(игрок, окно);
        }
    }

    /** Все живые Бори на сервере, по порядку появления (id сущности). */
    public static List<BoryaEntity> всеБори(MinecraftServer сервер) {
        List<BoryaEntity> все = new ArrayList<>();

        for (ServerWorld мир : сервер.getWorlds()) {
            все.addAll(мир.getEntitiesByType(ModEntities.BORYA, BoryaEntity::isAlive));
        }

        все.sort(Comparator.comparingInt(BoryaEntity::getId));
        return все;
    }

    static void сменить(ServerPlayerEntity игрок, int шаг) {
        if (!(игрок.currentScreenHandler instanceof ОкноБори окно) || окно.чей() == null) {
            return;
        }

        List<BoryaEntity> все = моиБори(игрок);
        if (все.size() < 2) {
            return;
        }

        int сейчас = 0;

        for (int i = 0; i < все.size(); i++) {
            if (все.get(i) == окно.чей()) {
                сейчас = i;
                break;
            }
        }

        int след = Math.floorMod(сейчас + (шаг < 0 ? -1 : 1), все.size());
        открыть(игрок, все.get(след));
    }

    static void мешок(ServerPlayerEntity игрок) {
        if (игрок.currentScreenHandler instanceof ОкноБори окно && окно.чей() != null) {
            BoryaEntity боря = окно.чей();
            игрок.closeHandledScreen();
            BoryaBag.открыть(игрок, боря);
        }
    }

    static void послатьМир(ServerPlayerEntity игрок, ОкноБори окно) {
        ОкноБориМир мир = окно.чей() == null || !окно.чей().isAlive() ? null : МирВокругБори.что(окно.мир, окно.чей());
        if (мир != null) {
            ServerPlayNetworking.send(игрок, мир);
        }
    }

    static Set<Integer> вРуках(BoryaEntity боря) {
        Set<Integer> заняты = new HashSet<>();
        int правая = МешокБори.своя(боря.getMainHandStack());
        if (правая >= 0 && правая != 35) {
            заняты.add(правая);
        }

        Task дело = боря.tasks().current();
        if (боря.getOffHandStack().isOf(Items.field_8255) && !(дело instanceof Получил) && !(дело instanceof Вернуть)) {
            заняты.add(34);
        }

        return заняты;
    }

    static void тик(MinecraftServer сервер) {
        for (ServerPlayerEntity игрок : сервер.getPlayerManager().getPlayerList()) {
            if (игрок.currentScreenHandler instanceof ОкноБори окно && окно.чей() != null) {
                if (!окно.чей().isAlive() || окно.чей().isRemoved()) {
                    игрок.closeHandledScreen();
                } else {
                    ServerPlayNetworking.send(игрок, ОкноБориФигура.из(окно.чей()));
                    ServerPlayNetworking.send(игрок, ОкноБориСущества.из(окно.чей()));
                }
            }
        }

        if (сервер.getTicks() % 5 == 0) {
            for (ServerPlayerEntity игрокx : сервер.getPlayerManager().getPlayerList()) {
                if (игрокx.currentScreenHandler instanceof ОкноБори окно) {
                    послатьМир(игрокx, окно);
                }
            }
        }

        if (сервер.getTicks() % 10 == 0) {
            for (ServerWorld мир : сервер.getWorlds()) {
                for (BoryaEntity боря : мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive())) {
                    if (боря.bag() instanceof МешокБори мешок) {
                        мешок.прибрать(вРуках(боря));
                    }
                }
            }

            for (ServerPlayerEntity игрокxx : сервер.getPlayerManager().getPlayerList()) {
                if (игрокxx.currentScreenHandler instanceof ОкноБори окно && окно.чей() != null && окно.чей().isAlive()) {
                    ServerPlayNetworking.send(игрокxx, ОкноБориСостояние.из(окно.чей()));
                }
            }
        }
    }
}
