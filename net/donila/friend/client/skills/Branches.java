package net.donila.friend.client.skills;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
final class Branches {
    static final Set<String> ЗАБАГОВАНЫ = Set.of("шахта", "добыча");
    static final String ЗАБАГОВАНО = "Пока очень забаговано";
    static final int ЗАБАГОВАНО_ЦВЕТ = 16733525;
    private static final String[] МАТЕРИАЛ = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
    private static final String[] ЧЕМ = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
    private static final Item[][] ИНСТРУМЕНТЫ = new Item[][]{
        {Items.field_8406, Items.field_8876, Items.field_8167},
        {Items.field_8062, Items.field_8776, Items.field_8431},
        {Items.field_8475, Items.field_8699, Items.field_8609},
        {Items.field_8556, Items.field_8250, Items.field_8527},
        {Items.field_22025, Items.field_22023, Items.field_22026}
    };
    static final Branches.Ветка БОРЯ;

    private Branches() {
    }

    static {
        List<Branches.Узел> узлы = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Item[] и = ИНСТРУМЕНТЫ[i];
            узлы.add(
                new Branches.Узел(
                    "и" + (i + 1),
                    0,
                    i + 1,
                    Branches.Вид.МОЖНО,
                    new ItemStack(и[0]),
                    -1.0F,
                    -2.0F,
                    -11.0F,
                    13.0F,
                    List.of(new Branches.Веер(new ItemStack(и[1]), -38.0F), new Branches.Веер(new ItemStack(и[2]), 38.0F)),
                    true,
                    Branches.Знак.НИЧЕГО,
                    МАТЕРИАЛ[i] + " инструменты",
                    "Работает " + ЧЕМ[i] + " инструментами."
                )
            );
        }

        узлы.add(
            new Branches.Узел(
                "бой",
                1,
                1,
                Branches.Вид.МОЖНО,
                new ItemStack(Items.field_8371),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Знак.НИЧЕГО,
                "Бой",
                "Учится драться. Открывает ветку боя."
            )
        );
        узлы.add(
            new Branches.Узел(
                "шахта",
                1,
                2,
                Branches.Вид.МОЖНО,
                new ItemStack(Items.LANTERN),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Знак.НИЧЕГО,
                "Шахта",
                "Ходит с тобой в шахту."
            )
        );
        узлы.add(
            new Branches.Узел(
                "добыча",
                1,
                4,
                Branches.Вид.МОЖНО,
                new ItemStack(Items.CRAFTING_TABLE),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Знак.НИЧЕГО,
                "Добыча",
                "Сам делает себе вещи."
            )
        );
        int[][] пустые = new int[][]{{1, 5}, {2, 1}, {2, 3}, {2, 5}, {3, 2}, {3, 3}, {3, 5}};

        for (int[] п : пустые) {
            узлы.add(
                new Branches.Узел(
                    "?" + п[0] + п[1],
                    п[0],
                    п[1],
                    Branches.Вид.ПУСТО,
                    ItemStack.EMPTY,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    List.of(),
                    true,
                    Branches.Знак.НИЧЕГО,
                    "",
                    ""
                )
            );
        }

        БОРЯ = new Branches.Ветка(
            "borya",
            "Боря",
            McFriend.id("textures/gui/skills/branch_borya.png"),
            List.copyOf(узлы),
            List.of("Инструменты", "Ловкость", "Выносливость", "Мешок"),
            Set.of()
        );
    }

    @Environment(EnvType.CLIENT)
    record Веер(ItemStack что, float угол) {
    }

    @Environment(EnvType.CLIENT)
    record Ветка(String id, String название, Identifier окно, List<Branches.Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
    }

    @Environment(EnvType.CLIENT)
    static enum Вид {
        ЕСТЬ,
        МОЖНО,
        ПУСТО;

        private Вид() {
        }
    }

    @Environment(EnvType.CLIENT)
    static enum Знак {
        НИЧЕГО,
        КРИТ,
        ВЗМАХ;

        private Знак() {
        }
    }

    @Environment(EnvType.CLIENT)
    record Узел(
        String id,
        int ряд,
        int ст,
        Branches.Вид вид,
        ItemStack значок,
        float sx,
        float sy,
        float рукX,
        float рукY,
        List<Branches.Веер> веер,
        boolean место,
        Branches.Знак знак,
        String имя,
        String что
    ) {
    }
}
