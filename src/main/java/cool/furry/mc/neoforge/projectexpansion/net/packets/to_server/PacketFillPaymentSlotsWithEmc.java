package cool.furry.mc.neoforge.projectexpansion.net.packets.to_server;

import cool.furry.mc.neoforge.projectexpansion.Main;
import cool.furry.mc.neoforge.projectexpansion.net.packets.IPacket;
import cool.furry.mc.neoforge.projectexpansion.util.MerchantEmcFiller;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import moze_intel.projecte.network.PEPacketContext;

public record PacketFillPaymentSlotsWithEmc(int tradeIndex) implements IPacket {
    public static final CustomPacketPayload.Type<PacketFillPaymentSlotsWithEmc> TYPE = new CustomPacketPayload.Type<>(Main.rl("fill_payment_slots_with_emc"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketFillPaymentSlotsWithEmc> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PacketFillPaymentSlotsWithEmc::tradeIndex,
            PacketFillPaymentSlotsWithEmc::new
    );

    @Override
    public void handle(PEPacketContext context) {
        Player player = context.player();
        if (player instanceof ServerPlayer serverPlayer && player.containerMenu instanceof MerchantMenu menu) {
            MerchantEmcFiller.fill(menu, serverPlayer, tradeIndex, true);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
