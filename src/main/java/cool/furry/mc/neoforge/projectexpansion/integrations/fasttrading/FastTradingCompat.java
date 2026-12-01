package cool.furry.mc.neoforge.projectexpansion.integrations.fasttrading;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Reads Fast Trading's autofill mode without a compile time dependency on it. Only {@code DEFAULT} is supported: the
 * {@code STRICT} mode refills the payment slots straight from the inventory and never selects a trade, so the EMC fill
 * never gets a chance to run and its auto trader would spin in place.
 */
public final class FastTradingCompat {
    public static final String MOD_ID = "fasttrading";
    private static final String CONFIG_CLASS = "io.bendy1234.fasttrading.config.ModConfig";

    // MerchantScreen.shopItem starts at 0 on open, so Fast Trading would otherwise act on offer 0 before the player
    // picked anything. Kept here because the menu screen is not reachable from a static mixin target.
    private static boolean tradeSelected;

    private FastTradingCompat() {
    }

    public static boolean loaded() {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    public static void markTradeSelected() {
        tradeSelected = true;
    }

    public static void resetTradeSelection() {
        tradeSelected = false;
    }

    public static boolean hasSelectedTrade() {
        return tradeSelected;
    }

    // Not cached: Fast Trading rebuilds its config on reload, so the static field changes under us.
    public static boolean usesDefaultAutofill() {
        try {
            Object value = Class.forName(CONFIG_CLASS).getField("autofillBehavior").get(null);
            return value != null && "DEFAULT".equals(value.toString());
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }
}
