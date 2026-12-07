package house.restrealm.hoverplace.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import house.restrealm.hoverplace.HoverPlaceClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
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
        PlayerInput before = player.input.playerInput;
        if (before.sneak()) return original.call(player, hand, hit);
        PlayerInput placement = new PlayerInput(before.forward(), before.backward(),
            before.left(), before.right(), before.jump(), true, before.sprint());
        player.input.playerInput = placement;
        try {
            player.networkHandler.sendPacket(new PlayerInputC2SPacket(placement));
            return original.call(player, hand, hit);
        } finally {
            player.input.playerInput = before;
            player.networkHandler.sendPacket(new PlayerInputC2SPacket(before));
        }
    }
}
