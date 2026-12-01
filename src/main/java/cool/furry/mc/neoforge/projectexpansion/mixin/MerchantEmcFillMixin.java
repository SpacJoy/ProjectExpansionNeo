package cool.furry.mc.neoforge.projectexpansion.mixin;

import cool.furry.mc.neoforge.projectexpansion.util.MerchantEmcFiller;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantMenu.class)
public abstract class MerchantEmcFillMixin {
    @Shadow @Final private Merchant trader;

    // RETURN, not TAIL: tryMoveItems bails out early when the inventory cannot take the previous payment back.
    @Inject(method = "tryMoveItems", at = @At("RETURN"))
    private void projectexpansion$fillPaymentSlotsWithEmc(int tradeIndex, CallbackInfo ci) {
        if (this.trader.getTradingPlayer() instanceof ServerPlayer player) {
            MerchantEmcFiller.fill((MerchantMenu) (Object) this, player, tradeIndex, false);
        }
    }
}
