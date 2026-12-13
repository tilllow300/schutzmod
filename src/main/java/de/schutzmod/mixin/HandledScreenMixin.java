package de.schutzmod.mixin;

import de.schutzmod.LockOverlay;
import de.schutzmod.Protectable;
import de.schutzmod.SchutzConfig;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
	/** Klick auf das Schloss = Item ent-/sperren. */
	@Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
			at = @At("HEAD"), cancellable = true)
	private void schutz$lockClick(Slot slot, int slotId, int button, SlotActionType actionType, CallbackInfo ci) {
		if (slot == null || button != 0) return;
		Protectable p = SchutzConfig.lockIconFor(slot.getStack());
		if (p == null) return;
		HandledScreenAccessor acc = (HandledScreenAccessor) (Object) this;
		if (LockOverlay.hitIcon(acc, slot)) {
			SchutzConfig.toggleTempUnlock(p);
			ci.cancel();
		}
	}
}
