package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import java.util.List;

public final class RedlineMenuVisuals {
    private static final int BLUE = 0xFF39A9FF;
    private static final int BLUE_DARK = 0xFF15558A;
    private static final int WHITE = 0xFFF8F1F5;
    private RedlineMenuVisuals() {}

    public static void renderOverlay(DrawContext context, int width, int height) {
        var renderer = MinecraftClient.getInstance().textRenderer;
        int left = Math.max(12, width * 7 / 100);
        context.drawTextWithShadow(renderer, "ISRAEL CLIENT", left, Math.max(12, height * 7 / 100), BLUE);
        context.drawTextWithShadow(renderer, "FABRIC 1.21.11  /  ISRAEL EDITION", left, Math.max(25, height * 7 / 100 + 15), WHITE);
        String tagline = "Made in blue and white";
        int taglineWidth = renderer.getWidth(tagline);
        context.drawTextWithShadow(renderer, tagline, width - taglineWidth - 18, height - 24, BLUE);
        context.fill(width - taglineWidth - 20, height - 9, width - 18, height - 7, BLUE_DARK);
    }

    public static void renderModernButtons(DrawContext context, List<? extends ClickableWidget> buttons, int mouseX, int mouseY) {
        var renderer = MinecraftClient.getInstance().textRenderer;
        for (ClickableWidget button : buttons) {
            int x=button.getX(), y=button.getY(), w=button.getWidth(), h=button.getHeight();
            boolean hovered = mouseX >= x && mouseX < x+w && mouseY >= y && mouseY < y+h;
            int fill = hovered ? 0xD5081B2B : 0xC9081420;
            context.fill(x,y,x+w,y+h,fill); context.fill(x,y,x+w,y+2,hovered?0xFF9AD8FF:BLUE);
            context.fill(x,y+h-2,x+w,y+h,BLUE_DARK); context.fill(x,y,x+3,y+h,BLUE);
            context.fill(x+w-2,y,x+w,y+h,0xAA238DDA);
            String label=button.getMessage().getString();
            context.drawTextWithShadow(renderer,label,x+(w-renderer.getWidth(label))/2,y+(h-8)/2,button.active?WHITE:0xFF88818A);
        }
    }

    public static void positionButtons(List<? extends ClickableWidget> buttons, int width, int height) {
        if (buttons.isEmpty()) return;
        int left=Math.max(10,width*2/100);
        int buttonWidth=Math.max(96,Math.min(176,width*15/100));
        buttonWidth=Math.min(buttonWidth,Math.max(72,width-left*2));
        int buttonHeight=Math.max(22,Math.min(29,height/16)), gap=5;
        int rows=buttons.size()<=3?buttons.size():4;
        int totalHeight=rows*buttonHeight+(rows-1)*gap;
        int top=Math.max(8,height-totalHeight-Math.max(10,height*3/100));
        int halfWidth=Math.max(44,(buttonWidth-gap)/2);
        for(int i=0;i<buttons.size();i++){
            ClickableWidget button=buttons.get(i); button.setDimensions(buttonWidth,buttonHeight);
            if(i<3) button.setPosition(left,top+i*(buttonHeight+gap));
            else { int slot=i-3; button.setDimensions(halfWidth,buttonHeight); button.setPosition(left+slot*(halfWidth+gap),top+3*(buttonHeight+gap)); }
        }
    }
}
