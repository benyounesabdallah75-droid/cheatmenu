package com.example.cheatmenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class CheatScreen extends Screen {
    public CheatScreen() {
        super(Component.translatable("screen.cheatmenu.title"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        int top = height / 2 - 99;
        for (Cheat cheat : Cheat.values()) {
            int i = cheat.ordinal();
            addRenderableWidget(Button.builder(Component.translatable(cheat.key()),
                            button -> PacketDistributor.sendToServer(new CheatPayload(i)))
                    .bounds(left + (i % 3) * 104, top + (i / 3) * 22, 100, 20)
                    .build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 113, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
