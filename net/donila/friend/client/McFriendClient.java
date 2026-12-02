package net.donila.friend.client;

import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.client.wheel.WheelScreen;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Peepers;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.owner.ОшейникМеню;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelShow;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;

@Environment(EnvType.CLIENT)
public class McFriendClient implements ClientModInitializer {
    private static KeyBinding toggleEyes;
    private static KeyBinding togglePaths;
    private static KeyBinding toggleRoute;
    private static KeyBinding togglePlaced;
    private static KeyBinding openSkills;
    private static KeyBinding openWheel;
    private static KeyBinding openMark;

    public McFriendClient() {
    }

    public void onInitializeClient() {
        WorldSkills.клиентКто(() -> {
            MinecraftClient игра = MinecraftClient.getInstance();
            return игра.player == null ? null : игра.player.getUuid();
        });
        EntityRendererRegistry.register(ModEntities.FRIEND, FriendRenderer::new);
        EntityRendererRegistry.register(ModEntities.WALKER, WalkerRenderer::new);
        EntityRendererRegistry.register(ModEntities.BORYA, BoryaRenderer::new);
        HandledScreens.register(BoryaBag.ТИП, BoryaBagScreen::new);
        EntityRendererRegistry.register(Peepers.PEEPER, PeeperRenderer::new);
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            toggleEyes = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mcfriend.toggle_eyes", net.minecraft.client.util.InputUtil.Type.field_1668, 295, "category.mcfriend"));
            togglePaths = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mcfriend.toggle_paths", net.minecraft.client.util.InputUtil.Type.field_1668, 296, "category.mcfriend"));
            toggleRoute = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mcfriend.toggle_route", net.minecraft.client.util.InputUtil.Type.field_1668, 297, "category.mcfriend"));
            togglePlaced = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mcfriend.toggle_placed", net.minecraft.client.util.InputUtil.Type.field_1668, 298, "category.mcfriend"));
        }

        openSkills = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mcfriend.skills", net.minecraft.client.util.InputUtil.Type.field_1668, 75, "category.mcfriend"));
        SkillsScreen.клавиша = openSkills;
        openWheel = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mcfriend.wheel", net.minecraft.client.util.InputUtil.Type.field_1668, 82, "category.mcfriend"));
        WheelScreen.клавиша = openWheel;
        ПроверкаКлиент.register();
        openMark = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mcfriend.mark", net.minecraft.client.util.InputUtil.Type.field_1668, 66, "category.mcfriend"));
        ОкноБориКлиент.register();
        ClientPlayNetworking.registerGlobalReceiver(ОкноШахты.TYPE, (payload, context) -> context.client().execute(() -> SkillsScreen.шахтуСразу = true));
        ClientPlayNetworking.registerGlobalReceiver(ОшейникМеню.TYPE, (payload, context) -> context.client().execute(() -> {
            if (payload.нужно() && context.client().currentScreen == null) {
                context.client().setScreen(new ЭкранОшейника());
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(WheelShow.TYPE, (payload, context) -> context.client().execute(() -> {
            if (context.client().currentScreen == null || context.client().currentScreen instanceof WheelScreen) {
                context.client().setScreen(new WheelScreen(payload));
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(PathReport.TYPE, (payload, context) -> PathDebugRenderer.accept(payload));
        ClientPlayNetworking.registerGlobalReceiver(RouteReport.TYPE, (payload, context) -> RouteDebugRenderer.accept(payload));
        ClientPlayNetworking.registerGlobalReceiver(ChiselMode.TYPE, (payload, context) -> context.client().execute(() -> ChiselRenderer.showing(payload.on())));
        ClientPlayNetworking.registerGlobalReceiver(
            TraceMode.TYPE, (payload, context) -> context.client().execute(() -> Tracer.set(context.client(), payload.on()))
        );
        ClientPlayNetworking.registerGlobalReceiver(BoxReport.TYPE, (payload, context) -> context.client().execute(() -> BoxRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(PlacedMarks.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(BoryaBeds.TYPE, (payload, context) -> context.client().execute(() -> BedPawRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(
            ВерстакПоказ.TYPE, (payload, context) -> context.client().execute(() -> ВерстакПризрак.показ(payload.on(), payload.печка()))
        );
        ClientPlayNetworking.registerGlobalReceiver(HomeZones.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(HoldKeys.TYPE, (payload, context) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.options.forwardKey.setPressed(payload.forward());
            client.options.sprintKey.setPressed(payload.sprint());
            client.options.jumpKey.setPressed(payload.jump());
            if (client.player != null) {
                client.player.setSprinting(payload.sprint());
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> {
            PathDebugRenderer.forget();
            RouteDebugRenderer.forget();
            BoxRenderer.forget();
            PlacedRenderer.forget();
            BedPawRenderer.forget();
            ВерстакПризрак.forget();
            client.options.forwardKey.setPressed(false);
            client.options.sprintKey.setPressed(false);
            client.options.jumpKey.setPressed(false);
        });
        ClientTickEvents.END_CLIENT_TICK.register(Bubbles::слушать);
        ClientTickEvents.END_CLIENT_TICK.register(МирЗагруженКлиент::тик);
        КамераПовтора.init();
        ClientTickEvents.END_CLIENT_TICK
            .register(
                (EndTick)client -> {
                    WalkerWatch.tick(client);
                    PatPatМост.тик(client);
                    Tracer.tick(client);
                    boolean можно = SkillsScreen.можноОткрыть(client);

                    while (openSkills.wasPressed()) {
                        if (можно && client.currentScreen == null) {
                            client.setScreen(new SkillsScreen());
                        }
                    }

                    if (client.currentScreen == null && client.player != null) {
                        MineProgress.вИгре();
                    }

                    if (SkillsScreen.шахтуСразу && client.player != null) {
                        if (client.currentScreen == null) {
                            client.setScreen(new SkillsScreen());
                        } else if (client.currentScreen instanceof SkillsScreen главный) {
                            главный.шахтуЕслиМожно();
                        }
                    }

                    while (openMark.wasPressed()) {
                        if (client.currentScreen == null && client.player != null) {
                            MarkScreen.открыть(client);
                        }
                    }

                    boolean колесоМожно = WheelScreen.можноОткрыть(client);

                    while (openWheel.wasPressed()) {
                        if (колесоМожно && client.currentScreen == null && client.player != null) {
                            long смотрю = client.crosshairTarget instanceof BlockHitResult блок && блок.getType() == Type.field_1332
                                ? блок.getBlockPos().asLong()
                                : Long.MIN_VALUE;
                            int цель = client.crosshairTarget instanceof EntityHitResult сущность
                                ? сущность.getEntity().getId()
                                : 0;
                            ClientPlayNetworking.send(new WheelAsk(смотрю, цель));
                        }
                    }

                    while (togglePlaced != null && togglePlaced.wasPressed()) {
                        int режим = PlacedRenderer.toggle();
                        if (client.player != null) {
                            client.player.sendMessage(Text.literal(switch (режим) {
                                case 1 -> "[дом] поставленное игроком";
                                case 2 -> "[дом] примерная зона";
                                default -> "[дом] скрыто";
                            }), true);
                        }
                    }

                    PlacedRenderer.tick(client);

                    while (toggleRoute != null && toggleRoute.wasPressed()) {
                        int mode = RouteDebugRenderer.cycle();
                        FaceLayer.lasers(mode != 0);
                        if (client.player != null) {
                            client.player.sendMessage(Text.literal(switch (mode) {
                                case 1 -> "[маршрут] плитки";
                                case 2 -> "[маршрут] плитки с номерами";
                                default -> "[маршрут] выключено";
                            }), true);
                        }
                    }

                    while (togglePaths != null && togglePaths.wasPressed()) {
                        PathDebugRenderer.toggle();
                        if (client.player != null) {
                            client.player
                                .sendMessage(
                                    Text.literal(PathDebugRenderer.isEnabled() ? "[маршруты] показ включён" : "[маршруты] показ выключен"), true
                                );
                        }
                    }

                    while (toggleEyes != null && toggleEyes.wasPressed()) {
                        EyesDebugRenderer.toggle();
                        if (client.player != null) {
                            client.player
                                .sendMessage(
                                    Text.literal(
                                        EyesDebugRenderer.isEnabled() ? "[глаза] показ фильтров включён" : "[глаза] показ фильтров выключен"
                                    ),
                                    true
                                );
                        }
                    }
                }
            );
        WorldRenderEvents.AFTER_ENTITIES.register(FrameMeter::frame);
        WorldRenderEvents.AFTER_ENTITIES.register(ChiselRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(EyesDebugRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(PathDebugRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(BoxRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(RouteDebugRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(PlacedRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(BedPawRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(ВерстакПризрак::render);
    }
}
