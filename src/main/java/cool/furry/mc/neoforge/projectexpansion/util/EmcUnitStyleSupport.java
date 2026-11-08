package cool.furry.mc.neoforge.projectexpansion.util;

import cool.furry.mc.neoforge.projectexpansion.Main;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.annotation.Nullable;

/**
 * Bridges ProjectEF's "EMC unit style" setting into the names this mod prints after a number.
 *
 * <p>ProjectEF 1.4 added a client setting that forces EMC magnitudes to be read either in Chinese
 * (兆, 京, 垓, …) or in English (Trillion, Quadrillion, …) no matter which language is loaded. Its own
 * screens honour it, but the names printed here came from this mod's lang file, so switching the
 * setting left the top left HUD, the arcane transmutation tablet and every tooltip in the old
 * language — the number moved to the other notation, the word after it did not.
 *
 * <p>The style class and its two name tables do not exist in the 1.3.x releases this mod compiles
 * against, so they are looked up reflectively. On an older ProjectEF the lookup fails once, the
 * bridge reports {@link Style#AUTO} forever and the names keep coming from this mod's lang file —
 * exactly the behaviour before this class existed.
 */
public final class EmcUnitStyleSupport {

    /** Mirrors {@code moze_intel.projecte.utils.EmcUnitStyle}. */
    public enum Style {
        AUTO,
        CHINESE,
        ENGLISH
    }

    private static boolean probed;
    private static Method currentStyle;
    private static String[] englishNames;
    private static String[] chineseNames;

    private EmcUnitStyleSupport() {
    }

    /**
     * Resolves the long name a {@code NumberName} ordinal should be printed with.
     *
     * @param ordinal  the {@code NumberName} ordinal, where 0 means 10^6
     * @return the name, or {@code null} when the loaded language should decide instead (no
     *         ProjectEF unit style present, the style is {@link Style#AUTO}, or the ordinal is
     *         outside the tables ProjectEF ships)
     */
    public static @Nullable String longName(int ordinal) {
        Style style = current();
        if (style == Style.AUTO) {
            return null;
        }
        String[] names = style == Style.CHINESE ? chineseNames : englishNames;
        if (names == null || ordinal < 0 || ordinal >= names.length) {
            return null;
        }
        return names[ordinal];
    }

    /** @return the style ProjectEF is currently set to, or {@link Style#AUTO} when it has none. */
    public static Style current() {
        probe();
        if (currentStyle == null) {
            return Style.AUTO;
        }
        try {
            if (currentStyle.invoke(null) instanceof Enum<?> style) {
                return switch (style.name()) {
                    case "CHINESE" -> Style.CHINESE;
                    case "ENGLISH" -> Style.ENGLISH;
                    default -> Style.AUTO;
                };
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            //A config that is not loaded yet, or a newer ProjectEF that renamed the entry point.
            //Falling back for the frame is better than dropping the readout entirely.
            return Style.AUTO;
        }
        return Style.AUTO;
    }

    private static void probe() {
        if (probed) {
            return;
        }
        probed = true;
        try {
            Method current = Class.forName("moze_intel.projecte.utils.EmcUnitStyle").getMethod("current");
            Class<?> units = Class.forName("moze_intel.projecte.utils.EmcUnits");
            Field english = units.getField("ENGLISH");
            Field chinese = units.getField("CHINESE");
            englishNames = arrange((String[]) english.get(null), "Million", "Billion");
            chineseNames = arrange((String[]) chinese.get(null), "\u767e\u4e07", "\u5341\u4ebf");
            currentStyle = current;
        } catch (ReflectiveOperationException | RuntimeException e) {
            //ProjectEF 1.3.x has neither class: the setting does not exist there, keep following the language
            Main.Logger.debug("ProjectEF exposes no EMC unit style, following the loaded language instead", e);
        }
    }

    /**
     * Re-indexes one of ProjectEF's tables, which start at 10^12, onto the ordinals used here, which
     * start at 10^6. ProjectEF has no name for those first two magnitudes, so they are supplied.
     */
    private static String[] arrange(String[] fromTrillion, String million, String billion) {
        String[] names = new String[fromTrillion.length + 2];
        names[0] = million;
        names[1] = billion;
        System.arraycopy(fromTrillion, 0, names, 2, fromTrillion.length);
        return names;
    }
}
