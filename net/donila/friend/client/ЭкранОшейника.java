package net.donila.friend.client;

import net.donila.friend.owner.Ошейник;
import net.donila.friend.owner.Цвета;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Меню при входе в мир: «выберите цвет ошейника для Бори».
 * Понимает русские названия, английские, RGB и #RRGGBB.
 */
@Environment(EnvType.CLIENT)
public final class ЭкранОшейника extends Screen {
    private static final int ПОЛЕ_ШИРИНА = 220;
    private TextFieldWidget поле;
    private Text ошибка = Text.empty();

    public ЭкранОшейника() {
        super(Text.literal("выберите цвет ошейника для Бори"));
    }

    @Override
    protected void init() {
        int слева = (this.width - ПОЛЕ_ШИРИНА) / 2;
        int сверху = this.height / 2 - 10;
        this.поле = new TextFieldWidget(this.textRenderer, слева, сверху, ПОЛЕ_ШИРИНА, 20, Text.literal("цвет"));
        this.поле.setMaxLength(32);
        this.поле.setText("#C8641E");
        this.addDrawableChild(this.поле);
        this.setInitialFocus(this.поле);
        this.addDrawableChild(
            ButtonWidget.builder(Text.literal("Применить"), кнопка -> this.применить())
                .dimensions(this.width / 2 - 105, сверху + 28, 100, 20)
                .build()
        );
        this.addDrawableChild(
            ButtonWidget.builder(Text.literal("Пропустить"), кнопка -> this.close())
                .dimensions(this.width / 2 + 5, сверху + 28, 100, 20)
                .build()
        );
    }

    private void применить() {
        Integer цвет = Цвета.разобрать(this.поле.getText());
        if (цвет == null) {
            this.ошибка = Text.literal("Не понял цвет. Например: красный, green, 255,128,0, #FF8800.");
            return;
        }

        if (ClientPlayNetworking.canSend(Ошейник.TYPE)) {
            ClientPlayNetworking.send(new Ошейник(цвет));
        }

        this.close();
    }

    @Override
    public boolean keyPressed(int клавиша, int код, int моды) {
        if ((клавиша == 257 || клавиша == 335) && !Screen.hasShiftDown()) {
            this.применить();
            return true;
        }

        return super.keyPressed(клавиша, код, моды);
    }

    @Override
    public void render(DrawContext холст, int x, int y, float доля) {
        super.render(холст, x, y, доля);
        холст.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 58, 16777215);
        холст.drawCenteredTextWithShadow(
            this.textRenderer,
            Text.literal("Русский, English, RGB (255,128,0) или #FF8800"),
            this.width / 2,
            this.height / 2 - 44,
            12632256
        );
        if (!this.ошибка.getString().isEmpty()) {
            холст.drawCenteredTextWithShadow(this.textRenderer, this.ошибка, this.width / 2, this.height / 2 + 54, 0xFF5555);
        }

        Integer цвет = Цвета.разобрать(this.поле.getText());
        if (цвет != null) {
            int слева = this.поле.getX() + this.поле.getWidth() + 8;
            int сверху = this.поле.getY() + 3;
            холст.fill(слева, сверху, слева + 14, сверху + 14, 0xFF000000 | цвет);
        }
    }
}
