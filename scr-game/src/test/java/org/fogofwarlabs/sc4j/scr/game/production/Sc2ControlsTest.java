package org.fogofwarlabs.sc4j.scr.game.production;

import org.fogofwarlabs.sc4j.scr.content.ScrOrderIds;
import org.fogofwarlabs.sc4j.scr.content.ScrTechIds;
import org.fogofwarlabs.sc4j.scr.content.ScrUnitIds;
import org.fogofwarlabs.sc4j.scr.core.test.ExternalInput;
import org.fogofwarlabs.sc4j.scr.core.test.RequiresInstallation;
import org.fogofwarlabs.sc4j.scr.core.test.TestWorkUtils;
import org.fogofwarlabs.sc4j.scr.data.format.replay.ReplayCommandIds;
import org.fogofwarlabs.sc4j.scr.data.format.replay.SelectionRequest;
import org.fogofwarlabs.sc4j.scr.game.frame.GameFrame;
import org.fogofwarlabs.sc4j.scr.game.frame.GameFrameScenario;
import org.fogofwarlabs.sc4j.scr.game.order.UnitSelection;
import org.fogofwarlabs.sc4j.scr.game.player.PlayerTable;
import org.fogofwarlabs.sc4j.scr.game.replay.NativeCommandScenario;
import org.fogofwarlabs.sc4j.scr.game.state.Game;
import org.fogofwarlabs.sc4j.scr.game.state.GameData;
import org.fogofwarlabs.sc4j.scr.game.test.PlayerProgressTestUtils;
import org.fogofwarlabs.sc4j.scr.game.unit.Unit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * Checks the rules the SC2 controls change: workers rally onto resources, buildings share a Train command, control groups take units from each
 * other and one caster casts a spell.
 */
@RequiresInstallation
final class Sc2ControlsTest {
    private static final int PLAYER = ProductionScenario.PLAYER;
    private static final int INSTRUCTION_LIMIT = 10000;
    private static final int FULL_ENERGY = 200 << 8;

    private static @Nullable GameData gameData;

    @BeforeAll
    static void loadGameData() throws IOException {
        gameData = GameData.loadFrom(ExternalInput.INSTALLATION.getPath(), TestWorkUtils.getCompute());
    }

    @AfterAll
    static void closeGameData() {
        if (gameData != null) {
            gameData.close();
        }
    }

    private static @NotNull Game createGame() throws IOException {
        Game game = ProductionScenario.createConstructionGame(gameData);

        Assertions.assertNotNull(gameData);

        GameFrame frame = GameFrameScenario.createFrame(game, gameData);

        frame.prepare(0, frame.getViewport(), INSTRUCTION_LIMIT);
        game.setFrame(frame);

        return game;
    }

    private static @NotNull Unit create(@NotNull Game game, int type, int x, int y) {
        return ProductionScenario.createCompletedUnit(game, type, x, y, PLAYER);
    }

    private static void select(@NotNull Game game, @NotNull Unit @NotNull ... units) {
        long[] handles = new long[units.length];

        for (int index = 0; index < units.length; index++) {
            handles[index] = Integer.toUnsignedLong(game.getUnitSystem().requireUnitPool().getHandle(units[index].getIndex()));
        }

        game.requireSelection().execute(game, new SelectionRequest(SelectionRequest.Operation.REPLACE, Integer.BYTES, handles), PLAYER);
    }

    private static int countQueue(@NotNull Unit building) {
        int count = 0;

        for (int slot = 0; slot < Unit.BUILD_QUEUE_SLOTS; slot++) {
            count += building.getBuildQueueUnitType(slot) == ScrUnitIds.TERRAN_MARINE ? 1 : 0;
        }

        return count;
    }

    private static boolean storm(@NotNull Game game, int x, int y) {
        return game.getUnitCommands().order(NativeCommandScenario.createRequest(game, PLAYER, ReplayCommandIds.TARGETED_ORDER_121),
                                            ScrOrderIds.CAST_PSIONIC_STORM, x, y, null, ScrUnitIds.NONE, false, INSTRUCTION_LIMIT);
    }

    @Test
    void a_worker_rallied_to_a_mineral_field_should_gather_there() throws IOException {
        Game game = createGame();
        Unit center = create(game, ScrUnitIds.TERRAN_COMMAND_CENTER, 300, 300);
        Unit field = ProductionScenario.createCompletedUnit(game, ScrUnitIds.RESOURCE_MINERAL_FIELD, 600, 300, PlayerTable.NEUTRAL_PLAYER_ID);
        Unit worker = create(game, ScrUnitIds.TERRAN_SCV, 420, 420);
        Unit marine = create(game, ScrUnitIds.TERRAN_MARINE, 460, 460);

        game.getUnitRally().setRallyTarget(center, field);
        game.getUnitRally().issueRallyOrder(center, worker, INSTRUCTION_LIMIT);
        game.getUnitRally().issueRallyOrder(center, marine, INSTRUCTION_LIMIT);

        Assertions.assertEquals(ScrOrderIds.MOVE_TO_MINERALS, worker.getPrimaryOrder());
        Assertions.assertSame(field, worker.getOrderTargetUnit());
        Assertions.assertNotEquals(ScrOrderIds.MOVE_TO_MINERALS, marine.getPrimaryOrder());
    }

    @Test
    void selected_barracks_should_share_trained_units() throws IOException {
        Game game = createGame();
        Unit first = create(game, ScrUnitIds.TERRAN_BARRACKS, 200, 200);
        Unit second = create(game, ScrUnitIds.TERRAN_BARRACKS, 500, 200);

        create(game, ScrUnitIds.TERRAN_COMMAND_CENTER, 300, 700);
        select(game, first, second);

        Assertions.assertSame(second, game.requireSelection().getSelectedUnit(PLAYER, 1));

        for (int press = 1; press <= 5; press++) {
            Assertions.assertTrue(game.getUnitProduction().train(NativeCommandScenario.createRequest(game, PLAYER, ReplayCommandIds.TRAIN),
                                                                 ScrUnitIds.TERRAN_MARINE));
            Assertions.assertEquals(press, countQueue(first) + countQueue(second));
            Assertions.assertEquals((press + 1) / 2, countQueue(first));
        }
    }

    @Test
    void a_steal_operation_should_take_the_units_out_of_the_other_groups() throws IOException {
        Game game = createGame();
        Unit first = create(game, ScrUnitIds.TERRAN_MARINE, 200, 200);
        Unit second = create(game, ScrUnitIds.TERRAN_MARINE, 300, 200);
        UnitSelection selection = game.requireSelection();

        select(game, first, second);
        Assertions.assertTrue(selection.executeControlGroup(game, PLAYER, 1, 0));
        select(game, second);
        Assertions.assertTrue(selection.executeControlGroup(game, PLAYER, 2, UnitSelection.HOTKEY_APPEND_STEAL));

        Assertions.assertTrue(selection.executeControlGroup(game, PLAYER, 1, 1));
        Assertions.assertSame(first, selection.getSelectedUnit(PLAYER, 0));
        Assertions.assertNull(selection.getSelectedUnit(PLAYER, 1));
        Assertions.assertTrue(selection.executeControlGroup(game, PLAYER, 2, 1));
        Assertions.assertSame(second, selection.getSelectedUnit(PLAYER, 0));
        Assertions.assertNull(selection.getSelectedUnit(PLAYER, 1));
    }

    @Test
    void one_templar_should_cast_each_storm() throws IOException {
        Game game = createGame();
        Unit far = create(game, ScrUnitIds.PROTOSS_HIGH_TEMPLAR, 200, 200);
        Unit near = create(game, ScrUnitIds.PROTOSS_HIGH_TEMPLAR, 400, 200);
        Unit empty = create(game, ScrUnitIds.PROTOSS_HIGH_TEMPLAR, 500, 200);

        game.getPlayerTable().setPlayerTechnology(PlayerProgressTestUtils.createPlayerTechnology(true));
        game.getPlayerTable().requirePlayerTechnology().setResearched(PLAYER, ScrTechIds.PSIONIC_STORM, true);
        far.setEnergy(FULL_ENERGY);
        near.setEnergy(FULL_ENERGY);
        empty.setEnergy(0);
        select(game, far, near, empty);

        Assertions.assertTrue(storm(game, 600, 200));
        Assertions.assertEquals(ScrOrderIds.CAST_PSIONIC_STORM, near.getPrimaryOrder());
        Assertions.assertNotEquals(ScrOrderIds.CAST_PSIONIC_STORM, far.getPrimaryOrder());
        Assertions.assertNotEquals(ScrOrderIds.CAST_PSIONIC_STORM, empty.getPrimaryOrder());

        Assertions.assertTrue(storm(game, 600, 300));
        Assertions.assertEquals(ScrOrderIds.CAST_PSIONIC_STORM, far.getPrimaryOrder());
        Assertions.assertNotEquals(ScrOrderIds.CAST_PSIONIC_STORM, empty.getPrimaryOrder());
    }
}
