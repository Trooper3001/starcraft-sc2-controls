package org.fogofwarlabs.sc4j.scr.client.ui.input;

import org.fogofwarlabs.sc4j.engine.client.input.Key;
import org.fogofwarlabs.sc4j.engine.client.input.KeyModifier;
import org.fogofwarlabs.sc4j.scr.game.order.UnitSelection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Provides the control group, camera and selection keys of the SC2 controls: the layout of TheCore Lite, by the characters the keys type.
 */
public final class Sc2Keys {
    /**
     * What a key does.
     */
    public enum Kind {
        GROUP, VIEW_RECALL, VIEW_STORE, CENTER_ON_SELECTION, NEXT_BASE, NEXT_IDLE_WORKER, ALL_IDLE_WORKERS, ARMY, NEXT_SUBGROUP
    }

    /**
     * Represents the action of a key.
     *
     * @param kind      what the key does
     * @param slot      the control group or camera slot
     * @param operation the control group operation
     */
    public record Action(@NotNull Kind kind, int slot, int operation) {
    }

    private static final int SHIFT = KeyModifier.SHIFT.getMask();
    private static final int CONTROL = KeyModifier.CONTROL.getMask();
    private static final int ALT = KeyModifier.ALT.getMask();
    private static final int MODIFIERS = SHIFT | CONTROL | ALT;

    private static final int GROUP_SET = 0;
    private static final int GROUP_RECALL = 1;
    private static final int GROUP_APPEND = 2;

    /**
     * The keys of the control groups {@code 0..9}.
     */
    private static final Key @NotNull [] GROUP_KEYS = {
            Key.X, Key.DIGIT_1, Key.DIGIT_2, Key.DIGIT_3, Key.Q, Key.W, Key.CAPS_LOCK, Key.A, Key.S, Key.Y
    };
    /**
     * The keys of the camera locations.
     */
    private static final Key @NotNull [] VIEW_KEYS = {Key.W, Key.DIGIT_1, Key.DIGIT_2, Key.DIGIT_3, Key.A, Key.S, Key.Y, Key.X};

    /**
     * The names of {@link #GROUP_KEYS} in the control group bar, and the groups in the order of the bar.
     */
    private static final @NotNull String @NotNull [] GROUP_LABELS = {"X", "1", "2", "3", "Q", "W", "CL", "A", "S", "Y"};
    private static final int @NotNull [] GROUP_ORDER = {1, 2, 3, 4, 5, 7, 8, 9, 0, 6};

    private static final @NotNull Map<Integer, Action> ACTIONS = new HashMap<>();

    static {
        for (int group = 0; group < GROUP_KEYS.length; group++) {
            put(GROUP_KEYS[group], 0, Kind.GROUP, group, GROUP_RECALL);
            put(GROUP_KEYS[group], CONTROL, Kind.GROUP, group, UnitSelection.HOTKEY_APPEND_STEAL);
            put(GROUP_KEYS[group], CONTROL | SHIFT, Kind.GROUP, group, UnitSelection.HOTKEY_SET_STEAL);
            put(GROUP_KEYS[group], SHIFT | ALT, Kind.GROUP, group, GROUP_SET);
            put(GROUP_KEYS[group], CONTROL | ALT, Kind.GROUP, group, GROUP_APPEND);
        }

        put(Key.V, SHIFT, Kind.GROUP, 1, GROUP_RECALL);
        put(Key.D, ALT, Kind.GROUP, 5, UnitSelection.HOTKEY_APPEND_STEAL);
        put(Key.Q, ALT, Kind.GROUP, 5, UnitSelection.HOTKEY_APPEND_STEAL);

        for (int slot = 0; slot < VIEW_KEYS.length; slot++) {
            put(VIEW_KEYS[slot], SHIFT, Kind.VIEW_RECALL, slot, 0);
            put(VIEW_KEYS[slot], ALT, Kind.VIEW_STORE, slot, 0);
        }

        put(Key.C, CONTROL, Kind.VIEW_RECALL, 1, 0);
        put(Key.D, CONTROL, Kind.VIEW_RECALL, 2, 0);
        put(Key.E, CONTROL, Kind.VIEW_RECALL, 3, 0);
        put(Key.V, CONTROL, Kind.VIEW_STORE, 1, 0);
        put(Key.F, CONTROL, Kind.VIEW_STORE, 2, 0);
        put(Key.R, CONTROL, Kind.VIEW_STORE, 3, 0);

        put(Key.TAB, ALT, Kind.CENTER_ON_SELECTION, 0, 0);
        put(Key.CAPS_LOCK, ALT, Kind.CENTER_ON_SELECTION, 0, 0);
        put(Key.BACKSLASH, ALT, Kind.CENTER_ON_SELECTION, 0, 0);
        put(Key.B, 0, Kind.NEXT_BASE, 0, 0);
        put(Key.E, SHIFT | ALT, Kind.NEXT_BASE, 0, 0);
        put(Key.F1, 0, Kind.NEXT_IDLE_WORKER, 0, 0);
        put(Key.F1, CONTROL, Kind.ALL_IDLE_WORKERS, 0, 0);
        put(Key.TAB, CONTROL, Kind.ARMY, 0, 0);
        put(Key.TAB, 0, Kind.NEXT_SUBGROUP, 0, 0);
    }

    private static void put(@NotNull Key key, int modifiers, @NotNull Kind kind, int slot, int operation) {
        if (ACTIONS.put(key.ordinal() << Byte.SIZE | modifiers, new Action(kind, slot, operation)) != null) {
            throw new IllegalStateException("Two actions for " + key + " with modifiers " + modifiers);
        }
    }

    /**
     * @param group the control group
     * @return the name of its key
     */
    public static @NotNull String getGroupLabel(int group) {
        return GROUP_LABELS[group];
    }

    /**
     * @return the control groups in the order the bar shows them
     */
    public static int @NotNull [] getGroupOrder() {
        return GROUP_ORDER.clone();
    }

    /**
     * Finds the action of a key.
     *
     * @param key       the key by the character it types
     * @param modifiers the modifier mask
     * @return the action, or {@code null} for a key without one
     */
    public static @Nullable Action find(@NotNull Key key, int modifiers) {
        return ACTIONS.get(key.ordinal() << Byte.SIZE | modifiers & MODIFIERS);
    }

    /**
     * Turns a key by position into the letter key of the character it types, so that Y and Z are right on a German keyboard.
     *
     * @param key       the key by position
     * @param character the character the layout gives the key
     * @return the letter key of the character, or the key itself for another character
     */
    public static @NotNull Key translate(@NotNull Key key, int character) {
        int lowerCase = Character.toLowerCase(character);

        return lowerCase >= 'a' && lowerCase <= 'z' ? Key.ofLetter((char) lowerCase) : key;
    }

    /**
     * Returns the character of a key that may press a command button.
     *
     * @param key       the key
     * @param modifiers the modifier mask
     * @return the letter, the digit or the space, or {@code 0} for another key and with Control or Alt
     */
    public static char getCommandCharacter(@NotNull Key key, int modifiers) {
        if ((modifiers & (CONTROL | ALT)) != 0) {
            return 0;
        }

        if (key == Key.SPACE) {
            return ' ';
        }

        int digit = key.ordinal() - Key.DIGIT_0.ordinal();

        if (digit >= 0 && digit <= 9) {
            return (char) ('0' + digit);
        }

        int letter = key.ordinal() - Key.A.ordinal();

        return letter >= 0 && letter < 26 ? (char) ('a' + letter) : 0;
    }

    private Sc2Keys() {
    }
}
