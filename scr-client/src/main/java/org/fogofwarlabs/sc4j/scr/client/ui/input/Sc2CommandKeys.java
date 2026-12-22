package org.fogofwarlabs.sc4j.scr.client.ui.input;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Provides the command-card keys of the SC2 controls: the TheCore Lite keys of the units, buildings and abilities both games have, and free keys of
 * the same hand position for the others.
 */
public final class Sc2CommandKeys {
    /**
     * The keys that select the larvae of the selected Hatcheries besides the space, unless a button of the card has them.
     */
    public static final @NotNull String LARVA_KEYS = "drtgc";

    /**
     * Pairs of a {@code stat_txt} id of a button and its key.
     */
    private static final int @NotNull [] TABLE = {
            324, ' ', 325, 'e', 326, 'e', 327, 'e', 328, ' ', 330, 'd', 331, 'e', 332, ' ', 333, ' ', 334, ' ',
            335, 'e', 336, 'e', 337, 'c', 338, ' ', 339, 'r', 340, 'f', 341, 'e', 342, 'c', 343, 'e', 344, ' ',
            345, 'f', 364, '4', 366, 'f', 369, 'f', 370, 'e', 371, ' ', 372, 'r', 373, '4', 374, 'r', 375, 'f',
            376, 'f', 377, ' ', 378, 'e', 379, ' ', 380, 'z', 381, 'c', 395, 'e', 396, 'c', 397, 'r', 398, 'e',
            400, 'e', 401, 'c', 402, 'r', 403, 'e', 404, 'f', 456, ' ', 457, ' ', 458, 'r', 459, ' ', 460, ' ',
            461, ' ', 462, ' ', 463, 'd', 464, 'e', 465, 'd', 466, 'd', 467, 'e', 468, 'd', 469, 'd', 470, 'd',
            471, 'e', 472, 'd', 473, 'd', 475, 'r', 476, 'd', 477, 'r', 478, 'e', 479, 'd', 480, 'z', 481, 'v',
            482, '5', 483, 'd', 484, 'e', 485, 'd', 486, 'e', 487, 'd', 488, 'e', 489, 'e', 490, 'd', 491, 'd',
            492, ' ', 493, 'f', 494, ' ', 495, 'd', 496, 'd', 497, 'd', 498, ' ', 499, 'g', 500, 'd', 575, 'd',
            576, 'c', 577, 'g', 578, ' ', 579, 'e', 580, 'v', 581, 'c', 582, 't', 583, 'f', 584, '6', 585, ' ',
            586, 'd', 587, ' ', 588, 'v', 589, 'd', 590, 't', 591, ' ', 592, ' ', 593, 't', 594, ' ', 595, 'f',
            596, 'g', 597, ' ', 598, ' ', 599, ' ', 600, 'd', 601, 'r', 602, ' ', 603, 'f', 604, 't', 605, 'e',
            606, 'g', 607, ' ', 608, 'c', 609, ' ', 613, 'e', 614, ' ', 615, 'f', 616, 'd', 617, '4', 618, 'c',
            619, 'd', 620, 'r', 621, 'e', 622, 'g', 623, 'f', 624, 'f', 625, 'f', 626, 'f', 627, ' ', 628, 'c',
            629, ' ', 630, 'e', 631, 'd', 632, 'f', 633, 'c', 634, '4', 635, ' ', 636, 'r', 637, 't', 638, 'd',
            639, 't', 640, 'f', 641, ' ', 642, 'r', 643, 'g', 644, 'e', 645, 'c', 646, 'e', 647, 'd', 648, 'f',
            649, 'c', 650, '4', 651, ' ', 652, 't', 653, 'r', 654, 'd', 655, 'r', 656, 'g', 657, 'f', 658, 'c',
            659, 'f', 660, 'c', 661, 'c', 662, 'f', 663, 'c', 664, 'h', 665, 'v', 666, 'd', 667, 't', 668, 'g',
            670, '4', 671, '5', 672, '0', 673, ' ', 674, ' ', 675, 'z', 676, 'f', 677, 'r', 678, ' ', 679, 'e',
            680, ' ', 681, 'e', 683, 'c', 684, 'e', 685, 'r', 686, ' ', 1245, 'e', 1246, 'c', 1247, 'f', 1248, 'e',
            1249, 'c', 1253, 'f', 1260, 'e', 1261, 'r', 1263, 'f', 1264, 'f', 1265, 'e', 1266, 'e', 1267, 'f', 1268, 'c',
            1281, 't', 1282, 'r', 1283, 'd', 1284, ' ', 1285, 'r', 1286, 't', 1288, 'f', 1289, 'f', 1290, 't', 1291, 'd',
            1292, 'd', 1293, 't'
    };

    private static final @NotNull Map<Integer, Integer> KEYS;

    static {
        Map<Integer, Integer> keys = new HashMap<>();

        for (int index = 0; index < TABLE.length; index += 2) {
            keys.put(TABLE[index], TABLE[index + 1]);
        }

        KEYS = Map.copyOf(keys);
    }

    /**
     * @return the key character by the {@code stat_txt} id of the button
     */
    public static @NotNull Map<Integer, Integer> getKeys() {
        return KEYS;
    }

    private Sc2CommandKeys() {
    }
}
