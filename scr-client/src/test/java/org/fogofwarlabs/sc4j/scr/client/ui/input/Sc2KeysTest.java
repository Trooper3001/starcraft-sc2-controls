package org.fogofwarlabs.sc4j.scr.client.ui.input;

import org.fogofwarlabs.sc4j.engine.client.input.Key;
import org.fogofwarlabs.sc4j.engine.client.input.KeyModifier;
import org.fogofwarlabs.sc4j.scr.data.type.button.ButtonDefinition;
import org.fogofwarlabs.sc4j.scr.data.type.button.ButtonSetTable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Checks the keys of the SC2 controls against each other and against every command card.
 */
final class Sc2KeysTest {
    private static final int FIRST_BOUND_STRING = 324;

    /**
     * Two buttons in the same cell never show together, nor do the flight buttons of a lifted building beside its production.
     */
    private static boolean canShowTogether(ButtonDefinition first, ButtonDefinition second) {
        boolean flight = first.getEnabledString() == 664 || first.getEnabledString() == 665 ||
                         second.getEnabledString() == 664 || second.getEnabledString() == 665;

        return first.getPosition() != second.getPosition() && !flight;
    }

    @Test
    void every_command_card_should_have_one_button_a_key() {
        Map<Integer, Integer> keys = Sc2CommandKeys.getKeys();
        List<String> problems = new ArrayList<>();

        for (int set = 0; set < ButtonSetTable.SET_COUNT; set++) {
            ButtonDefinition[] buttons = ButtonSetTable.getButtons(set);

            for (int index = 0; index < buttons.length; index++) {
                int string = buttons[index].getEnabledString();
                Integer key = keys.get(string);

                if (key == null) {
                    // Cancel keeps Escape, and the replay buttons their own keys.
                    if (string >= FIRST_BOUND_STRING && (string < 687 || string > 700) && string < 1500) {
                        problems.add("set " + set + ": string " + string + " has no key");
                    }

                    continue;
                }

                if (Sc2Keys.find(CommandKey.of(key), 0) != null) {
                    problems.add("set " + set + ": string " + string + " has the group or camera key " + (char) (int) key);
                }

                for (int other = index + 1; other < buttons.length; other++) {
                    if (key.equals(keys.get(buttons[other].getEnabledString())) && canShowTogether(buttons[index], buttons[other])) {
                        problems.add("set " + set + ": strings " + string + " and " + buttons[other].getEnabledString() + " share " +
                                     (char) (int) key);
                    }
                }
            }
        }

        Assertions.assertEquals(List.of(), problems);
    }

    @Test
    void movement_keys_should_differ_on_unit_cards() {
        Map<Integer, Integer> keys = Sc2CommandKeys.getKeys();

        for (int set = 0; set < 106; set++) {
            Map<Integer, Integer> cells = new HashMap<>();

            for (ButtonDefinition button : ButtonSetTable.getButtons(set)) {
                Integer key = keys.get(button.getEnabledString());
                Integer cell = key == null ? null : cells.put(key, button.getPosition());

                Assertions.assertTrue(cell == null || cell == button.getPosition(), "set " + set + " string " + button.getEnabledString());
            }
        }
    }

    @Test
    void a_german_layout_should_swap_y_and_z() {
        Assertions.assertSame(Key.Y, Sc2Keys.translate(Key.Z, 'y'));
        Assertions.assertSame(Key.Z, Sc2Keys.translate(Key.Y, 'Z'));
        Assertions.assertSame(Key.F1, Sc2Keys.translate(Key.F1, 0));
        Assertions.assertSame(Key.SEMICOLON, Sc2Keys.translate(Key.SEMICOLON, 'ö'));
    }

    @Test
    void keys_should_find_their_actions() {
        int shift = KeyModifier.SHIFT.getMask();

        Assertions.assertEquals(new Sc2Keys.Action(Sc2Keys.Kind.GROUP, 9, 1), Sc2Keys.find(Key.Y, 0));
        Assertions.assertEquals(new Sc2Keys.Action(Sc2Keys.Kind.GROUP, 6, 1), Sc2Keys.find(Key.CAPS_LOCK, KeyModifier.CAPS_LOCK.getMask()));
        Assertions.assertEquals(new Sc2Keys.Action(Sc2Keys.Kind.VIEW_RECALL, 0, 0), Sc2Keys.find(Key.W, shift));
        Assertions.assertNull(Sc2Keys.find(Key.D, 0));
        Assertions.assertEquals('4', Sc2Keys.getCommandCharacter(Key.DIGIT_4, shift));
        Assertions.assertEquals(0, Sc2Keys.getCommandCharacter(Key.D, KeyModifier.CONTROL.getMask()));
    }

    /**
     * Finds the key that types a command character.
     */
    private static final class CommandKey {
        private static Key of(int character) {
            return character == ' ' ? Key.SPACE : character <= '9' ? Key.ofDigit(character - '0') : Key.ofLetter((char) character);
        }

        private CommandKey() {
        }
    }
}
