package cool.furry.mc.neoforge.projectexpansion.mixin;

import cool.furry.mc.neoforge.projectexpansion.integrations.fasttrading.FastTradingCompat;
import cool.furry.mc.neoforge.projectexpansion.net.packets.to_server.PacketFillPaymentSlotsWithEmc;
import cool.furry.mc.neoforge.projectexpansion.util.MerchantEmcFiller;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenEmcFillMixin {
    @Shadow private int shopItem;

    // shopItem starts at 0 on open, so Fast Trading must not treat that as a picked trade.
    @Inject(method = "init", at = @At("HEAD"))
    private void projectexpansion$resetTradeSelection(CallbackInfo ci) {
        FastTradingCompat.resetTradeSelection();
    }

    @Inject(method = "postButtonClick", at = @At("TAIL"))
    private void projectexpansion$fillPaymentSlotsWithEmc(CallbackInfo ci) {
        FastTradingCompat.markTradeSelected();

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !(player.containerMenu instanceof MerchantMenu menu)) return;

        // Fast Trading never holds shift, and its result slot check would stay empty without the prediction.
        if (FastTradingCompat.loaded()) MerchantEmcFiller.predictFill(menu, player, this.shopItem);

        if (!minecraft.hasShiftDown()) return;
        ClientPlayNetworking.send(new PacketFillPaymentSlotsWithEmc(this.shopItem));
    }
}
