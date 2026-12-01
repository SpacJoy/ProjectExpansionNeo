package cool.furry.mc.neoforge.projectexpansion.mixin;

import cool.furry.mc.neoforge.projectexpansion.config.Config;
import cool.furry.mc.neoforge.projectexpansion.integrations.fasttrading.FastTradingCompat;
import cool.furry.mc.neoforge.projectexpansion.util.MerchantEmcFiller;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fast Trading decides whether its auto trader may run by asking whether the real inventory can pay, so a player whose
 * payment items still live in EMC never gets the button enabled. Answer yes when EMC can cover the gap, which is what
 * makes the server side fill reachable at all. Targets the class by name because Fast Trading is not a compile
 * dependency.
 */
@Mixin(targets = "io.bendy1234.fasttrading.util.PlayerInventoryUtil", remap = false)
public abstract class FastTradingPaymentMixin {
    @Inject(
            method = "canMakeTrade(Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/trading/MerchantOffer;)Z",
            at = @At("RETURN"),
            cancellable = true)
    private static void projectexpansion$payWithEmc(Inventory inventory, ItemStack slot0, ItemStack slot1,
                                                    MerchantOffer offer, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) return;
        // Without a picked trade Fast Trading would act on offer 0, which the player never chose.
        if (!FastTradingCompat.hasSelectedTrade()) return;
        if (!Config.server.villagerTradeEmcFill.get() || !Config.server.villagerTradeEmcFillFastTrading.get()) return;
        // STRICT never selects a trade, so tryMoveItems and with it the EMC fill would never run.
        if (!FastTradingCompat.usesDefaultAutofill()) return;
        Player player = inventory.player;
        if (player == null) return;
        if (!MerchantEmcFiller.canPayWithEmc(player, slot0, slot1, offer.getItemCostA())) return;
        if (offer.getItemCostB().isPresent()
                && !MerchantEmcFiller.canPayWithEmc(player, slot0, slot1, offer.getItemCostB().get())) return;
        cir.setReturnValue(true);
    }
}
