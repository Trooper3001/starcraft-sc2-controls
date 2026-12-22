package org.fogofwarlabs.sc4j.scr.game.production;

import org.fogofwarlabs.sc4j.engine.spatial.SpatialIndex;
import org.fogofwarlabs.sc4j.scr.content.ScrOrderIds;
import org.fogofwarlabs.sc4j.scr.content.ScrUnitIds;
import org.fogofwarlabs.sc4j.scr.data.type.ScrUnitTypeView;
import org.fogofwarlabs.sc4j.scr.data.type.constant.UnitTypeFlags;
import org.fogofwarlabs.sc4j.scr.game.order.Sc2Controls;
import org.fogofwarlabs.sc4j.scr.game.sprite.Sprite;
import org.fogofwarlabs.sc4j.scr.game.state.Game;
import org.fogofwarlabs.sc4j.scr.game.unit.Unit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Reads and sets a factory's rally destination and applies it to a newly completed unit.
 */
public final class UnitRally {
    /**
     * The pixel distance from a rally position within which a worker looks for a mineral field.
     */
    private static final int MINERAL_SEARCH_RADIUS = 96;

    private final @NotNull Game game;

    /**
     * Creates a {@link UnitRally} instance for one game.
     *
     * @param game the game this system belongs to
     */
    public UnitRally(@NotNull Game game) {
        this.game = game;
    }

    /**
     * Checks whether a factory has a rally destination that a completed unit goes to: a type with the rally trait, no rally target unit or one
     * other than the factory itself, and a rally position X other than {@code 0}.
     *
     * @param producer the factory owning the rally fields
     * @return {@code true} if the factory has a rally destination, {@code false} otherwise
     * @throws NullPointerException if the world was built without game data
     */
    public boolean hasRallyPoint(@NotNull Unit producer) {
        return this.game.requireGameData().getUnitTypes().isRallyProducer(producer.getUnitId()) && producer.getRallyTargetUnit() != producer &&
               producer.getRallyPositionX() != 0;
    }

    /**
     * Sets a factory's rally destination to a unit, as the rally-to-unit order sets it: the unit becomes the rally target unit and the position of
     * its sprite the rally position.
     *
     * @param producer the factory owning the rally fields
     * @param target   the target unit
     * @throws IllegalStateException if the target unit has no sprite
     */
    public void setRallyTarget(@NotNull Unit producer, @NotNull Unit target) {
        Sprite sprite = target.requireSprite();

        producer.setRallyTargetUnit(target);
        producer.setRallyPositionX(sprite.getX());
        producer.setRallyPositionY(sprite.getY());
    }

    /**
     * Issues Follow for an owned target unit, or Move for a point or foreign target, if the factory has a rally destination
     * ({@link #hasRallyPoint}).
     *
     * @param producer         the factory owning the rally fields
     * @param unit             the completed unit
     * @param instructionLimit the order cleanup script budget
     */
    public void issueRallyOrder(@NotNull Unit producer, @NotNull Unit unit, int instructionLimit) {
        if (!this.hasRallyPoint(producer)) {
            return;
        }

        Unit target = producer.getRallyTargetUnit();

        if (Sc2Controls.ENABLED && this.issueGatherOrder(producer, unit, target, instructionLimit)) {
            return;
        }

        if (target != null && target.getOwnerIndex() == unit.getOwnerIndex()) {
            this.game.getOrders().issue(unit, ScrOrderIds.FOLLOW, target, 0, 0, ScrUnitIds.NONE, false, instructionLimit);
        } else {
            this.game.getOrders().issue(unit,
                                        ScrOrderIds.MOVE,
                                        null,
                                        producer.getRallyPositionX(), producer.getRallyPositionY(),
                                        ScrUnitIds.NONE,
                                        false,
                                        instructionLimit);
        }
    }

    private @Nullable Unit findMineralField(int positionX, int positionY) {
        ScrUnitTypeView units = this.game.requireGameData().getUnitTypes();
        org.fogofwarlabs.sc4j.engine.entity.Unit found = this.game.getEngineGame().getSystem(SpatialIndex.KEY).findNearest(
                positionX, positionY,
                MINERAL_SEARCH_RADIUS,
                candidate -> candidate instanceof Unit unit && units.isMineralField(unit.getUnitId()));

        return found != null ? Unit.of(found) : null;
    }

    /**
     * Sends a completed worker to gather at the resource its factory rallies to, or at a mineral field near the rally position once the rallied
     * field is gone.
     *
     * @param producer         the factory owning the rally fields
     * @param unit             the completed unit
     * @param target           the rally target unit, or {@code null}
     * @param instructionLimit the order cleanup script budget
     * @return {@code true} if the unit took a gather order, {@code false} otherwise
     */
    private boolean issueGatherOrder(@NotNull Unit producer, @NotNull Unit unit, @Nullable Unit target, int instructionLimit) {
        ScrUnitTypeView units = this.game.requireGameData().getUnitTypes();

        if ((units.getFlags(unit.getUnitId()) & UnitTypeFlags.WORKER) == 0) {
            return false;
        }

        Unit resource = target != null ? target : this.findMineralField(producer.getRallyPositionX(), producer.getRallyPositionY());

        if (resource == null || resource.isDestroyed() || resource.getSpriteOrNull() == null) {
            return false;
        }

        int orderId;

        if (units.isMineralField(resource.getUnitId())) {
            orderId = ScrOrderIds.MOVE_TO_MINERALS;
        } else if (this.game.getUnitHarvesting().canGatherGas(unit, resource)) {
            orderId = ScrOrderIds.MOVE_TO_GAS;
        } else {
            return false;
        }

        this.game.getOrders().issue(unit, orderId, resource, 0, 0, ScrUnitIds.NONE, false, instructionLimit);

        return true;
    }
}
