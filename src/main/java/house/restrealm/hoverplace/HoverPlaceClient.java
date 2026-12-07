package house.restrealm.hoverplace;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class HoverPlaceClient implements ClientModInitializer {
    private static boolean enabled = false;
    private KeyBinding toggle;
    private boolean held;

    public static boolean isEnabled() { return enabled; }

    @Override public void onInitializeClient() {
        toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.hoverplace.toggle", 66,
            KeyBinding.Category.create(Identifier.of("hoverplace", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        boolean clicked = false;
        while (toggle.wasPressed()) clicked = true;
        if (client.player == null) { enabled = false; held = false; return; }
        boolean down = toggle.isPressed();
        if (client.currentScreen == null && clicked && !held) {
            enabled = !enabled;
            client.player.sendMessage(Text.translatable(enabled ? "hoverplace.mode.on" : "hoverplace.mode.off"), true);
        }
        held = down;
    }
}
