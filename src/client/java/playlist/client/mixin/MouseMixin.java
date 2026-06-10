package playlist.client.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import playlist.MusicHUD;

@Mixin(MouseHandler.class)
public class MouseMixin {

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void onMouseClick(long window, int button, int action, int mods, CallbackInfo ci) {
        // action == 1 означает нажатие (GLFW_PRESS)
        if (action != 1 || button != 0) return;

        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        // Кнопки HUD работают только когда нет открытых экранов
        if (mc.screen != null) return;

        double mouseX = mc.mouseHandler.xpos()
                * mc.getWindow().getGuiScaledWidth()  / mc.getWindow().getScreenWidth();
        double mouseY = mc.mouseHandler.ypos()
                * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();

        if (MusicHUD.handleClick(mouseX, mouseY)) {
            ci.cancel(); // поглощаем клик чтобы не передавался дальше
        }
    }
}