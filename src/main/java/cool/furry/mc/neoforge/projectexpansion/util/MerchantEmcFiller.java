package cool.furry.mc.neoforge.projectexpansion.util;

import cool.furry.mc.neoforge.projectexpansion.config.Config;
import cool.furry.mc.neoforge.projectexpansion.integrations.curios.CuriosIntegration;
import cool.furry.mc.neoforge.projectexpansion.item.ItemArcaneTransmutationTablet;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.item_handlers.IItemHandlerModifiable;
import moze_intel.projecte.api.proxy.IEMCProxy;
import moze_intel.projecte.gameObjs.items.TransmutationTablet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.math.BigInteger;
import java.util.Optional;

public final class MerchantEmcFiller {
    public static final int PAYMENT1_SLOT = 0;
    public static final int PAYMENT2_SLOT = 1;

    private MerchantEmcFiller() {
    }

    public static boolean hasTablet(Player player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (isTablet(inventory.getItem(i))) return true;
        }
        // The tablet slot is Trinkets storage, not part of the player inventory, so a worn tablet is invisible above.
        Optional<IItemHandlerModifiable> curios = CuriosIntegration.getCuriosInventory(player);
        if (curios.isPresent()) {
            IItemHandlerModifiable handler = curios.get();
            for (int i = 0; i < handler.getSlots(); i++) {
                if (isTablet(handler.getStackInSlot(i))) return true;
            }
        }
        return false;
    }

    private static boolean isTablet(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.getItem() instanceof TransmutationTablet || stack.getItem() instanceof ItemArcaneTransmutationTablet;
    }

    /**
     * Client side mirror of {@link #fill} for a single trade. The server owns the EMC balance, so this only makes the
     * local menu agree with what the server is about to do; without it the client would compute an empty result slot
     * and Fast Trading would never send the trade click.
     */
    public static void predictFill(MerchantMenu menu, Player player, int tradeIndex) {
        if (!Config.server.villagerTradeEmcFill.get()) return;
        MerchantOffers offers = menu.getOffers();
        if (tradeIndex < 0 || tradeIndex >= offers.size()) return;
        MerchantOffer offer = offers.get(tradeIndex);
        if (offer.isOutOfStock() || !hasTablet(player)) return;

        ItemStack costA = offer.getCostA();
        ItemStack costB = offer.getCostB();
        int missingA = missingCount(menu, PAYMENT1_SLOT, costA, costA.getCount());
        int missingB = missingCount(menu, PAYMENT2_SLOT, costB, costB.getCount());
        if (missingA < 0 || missingB < 0 || (missingA == 0 && missingB == 0)) return;
        if (!canAfford(player, costA, missingA, costB, missingB)) return;

        if (missingA > 0) menu.getSlot(PAYMENT1_SLOT).set(topUp(menu, PAYMENT1_SLOT, costA, missingA));
        if (missingB > 0) menu.getSlot(PAYMENT2_SLOT).set(topUp(menu, PAYMENT2_SLOT, costB, missingB));
    }

    /**
     * Client side counterpart of {@link #fill}: can a single trade be paid for with EMC once the inventory is counted?
     * Fast Trading asks this before letting its auto trader run, since it only looks at real items.
     */
    public static boolean canPayWithEmc(Player player, ItemStack slot0, ItemStack slot1, ItemCost cost) {
        if (!Config.server.villagerTradeEmcFill.get() || !hasTablet(player)) return false;
        int have = 0;
        if (!slot0.isEmpty() && cost.test(slot0)) have += slot0.getCount();
        if (!slot1.isEmpty() && cost.test(slot1)) have += slot1.getCount();
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (!stack.isEmpty() && cost.test(stack)) have += stack.getCount();
        }
        int missing = cost.count() - have;
        if (missing <= 0) return false;

        ItemStack wanted = cost.itemStack();
        long value = IEMCProxy.INSTANCE.getValue(wanted);
        if (value <= 0L) return false;
        IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
        if (provider == null) return false;
        if (Config.server.villagerTradeEmcFillRequiresKnowledge.get() && !canBuy(provider, wanted)) return false;
        return provider.getEmc().compareTo(BigInteger.valueOf(value).multiply(BigInteger.valueOf(missing))) >= 0;
    }

    /**
     * @param fillToMax true to stock the payment slots for every remaining use of the offer, capped by the stack size,
     *                  false to only cover a single trade.
     */
    public static void fill(MerchantMenu menu, ServerPlayer player, int tradeIndex, boolean fillToMax) {
        if (!Config.server.villagerTradeEmcFill.get()) return;
        MerchantOffers offers = menu.getOffers();
        if (tradeIndex < 0 || tradeIndex >= offers.size()) return;
        MerchantOffer offer = offers.get(tradeIndex);
        if (offer.isOutOfStock() || !hasTablet(player)) return;

        ItemStack costA = offer.getCostA();
        ItemStack costB = offer.getCostB();
        int missingA = missingCount(menu, PAYMENT1_SLOT, costA, targetCount(costA, offer, fillToMax));
        int missingB = missingCount(menu, PAYMENT2_SLOT, costB, targetCount(costB, offer, fillToMax));
        if (missingA < 0 || missingB < 0 || (missingA == 0 && missingB == 0)) return;

        long valueA = missingA > 0 ? IEMCProxy.INSTANCE.getValue(costA) : 0L;
        long valueB = missingB > 0 ? IEMCProxy.INSTANCE.getValue(costB) : 0L;
        if ((missingA > 0 && valueA <= 0L) || (missingB > 0 && valueB <= 0L)) return;

        IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
        if (provider == null) return;
        if (Config.server.villagerTradeEmcFillRequiresKnowledge.get()
                && (!canBuy(provider, costA) || !canBuy(provider, costB))) return;

        BigInteger price = BigInteger.valueOf(valueA).multiply(BigInteger.valueOf(missingA))
                .add(BigInteger.valueOf(valueB).multiply(BigInteger.valueOf(missingB)));
        BigInteger balance = provider.getEmc();
        if (balance.compareTo(price) < 0) return;

        provider.setEmc(balance.subtract(price));
        provider.syncEmc(player);
        if (missingA > 0) menu.getSlot(PAYMENT1_SLOT).set(topUp(menu, PAYMENT1_SLOT, costA, missingA));
        if (missingB > 0) menu.getSlot(PAYMENT2_SLOT).set(topUp(menu, PAYMENT2_SLOT, costB, missingB));
    }

    private static int targetCount(ItemStack cost, MerchantOffer offer, boolean fillToMax) {
        if (cost.isEmpty() || !fillToMax) return cost.getCount();
        long remainingUses = Math.max(1, offer.getMaxUses() - offer.getUses());
        return (int) Math.min(cost.getMaxStackSize(), (long) cost.getCount() * remainingUses);
    }

    private static int missingCount(MerchantMenu menu, int slot, ItemStack wanted, int target) {
        if (wanted.isEmpty()) return 0;
        ItemStack current = menu.getSlot(slot).getItem();
        if (current.isEmpty()) return target;
        // An unrelated stack in the slot means the vanilla fill left something behind we must not clobber.
        if (!ItemStack.isSameItemSameComponents(current, wanted)) return -1;
        return Math.max(0, target - current.getCount());
    }

    // Vanilla may already have moved a partial stack into the slot, so add to it instead of replacing it.
    private static ItemStack topUp(MerchantMenu menu, int slot, ItemStack wanted, int missing) {
        ItemStack current = menu.getSlot(slot).getItem();
        if (current.isEmpty()) return wanted.copyWithCount(missing);
        return current.copyWithCount(current.getCount() + missing);
    }

    private static boolean canBuy(IKnowledgeProvider provider, ItemStack stack) {
        return stack.isEmpty() || provider.hasKnowledge(ItemInfo.fromStack(Util.cleanStack(stack)));
    }

    private static boolean canAfford(Player player, ItemStack costA, int missingA, ItemStack costB, int missingB) {
        long valueA = missingA > 0 ? IEMCProxy.INSTANCE.getValue(costA) : 0L;
        long valueB = missingB > 0 ? IEMCProxy.INSTANCE.getValue(costB) : 0L;
        if ((missingA > 0 && valueA <= 0L) || (missingB > 0 && valueB <= 0L)) return false;
        IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
        if (provider == null) return false;
        if (Config.server.villagerTradeEmcFillRequiresKnowledge.get()
                && (!canBuy(provider, costA) || !canBuy(provider, costB))) return false;
        BigInteger price = BigInteger.valueOf(valueA).multiply(BigInteger.valueOf(missingA))
                .add(BigInteger.valueOf(valueB).multiply(BigInteger.valueOf(missingB)));
        return provider.getEmc().compareTo(price) >= 0;
    }
}
