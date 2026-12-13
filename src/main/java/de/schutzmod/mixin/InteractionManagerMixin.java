package de.schutzmod.mixin;

import de.schutzmod.SchutzConfig;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class InteractionManagerMixin {
	/** Inventar: Q ueber einem Slot oder Item mit der Maus aus dem Fenster ziehen. */
	@Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
	private void schutz$noDrop(int syncId, int slotId, int button, SlotActionType actionType,
							   PlayerEntity player, CallbackInfo ci) {
		ScreenHandler h = player.currentScreenHandler;
		if (actionType == SlotActionType.THROW && slotId >= 0 && slotId < h.slots.size()
				&& SchutzConfig.isBlocked(h.slots.get(slotId).getStack())) {
			ci.cancel();
			return;
		}
		if (actionType == SlotActionType.PICKUP && slotId == -999
				&& SchutzConfig.isBlocked(h.getCursorStack())) {
			ci.cancel();
		}
	}
}
