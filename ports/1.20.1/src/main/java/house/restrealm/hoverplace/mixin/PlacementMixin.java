package house.restrealm.hoverplace.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import house.restrealm.hoverplace.HoverPlaceClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class PlacementMixin {
    // Wrap the vanilla interaction including its ordinary sequenced use-on-block packet.
    // Do not hold the sneak key or change the flight ability / movement vector.
    @WrapMethod(method = "interactBlock")
    private ActionResult hoverplace$place(ClientPlayerEntity player, Hand hand,
            BlockHitResult hit, Operation<ActionResult> original) {
        ItemStack stack = player.getStackInHand(hand);
        if (!HoverPlaceClient.isEnabled() || !player.getAbilities().creativeMode
                || !player.getAbilities().flying || stack.isEmpty()
                || !(stack.getItem() instanceof BlockItem)) {
            return original.call(player, hand, hit);
        }
        boolean before = player.input.sneaking;
        if (before) return original.call(player, hand, hit);
        player.input.sneaking = true;
        try {
            player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
            return original.call(player, hand, hit);
        } finally {
            player.input.sneaking = before;
            player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
        }
    }
}
