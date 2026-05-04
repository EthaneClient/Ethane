package dev.dv4dclient.client.module.impl.movement.noSlowdown.impl;

import dev.dv4dclient.client.module.impl.movement.noSlowdown.NoSlowdownModule;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;
import dev.dv4dclient.event.impl.game.*;
import dev.dv4dclient.event.impl.packet.ReceivePacketEvent;
import dev.dv4dclient.event.subscriber.Subscribe;
import dev.dv4dclient.utility.helper.defined.MouseButton;
import dev.dv4dclient.utility.helper.defined.MouseHelper;
import dev.dv4dclient.utility.packet.blocked.impl.OutboundNetworkBlockage;
import dev.dv4dclient.utility.packet.holder.NetworkHolder;
import dev.dv4dclient.utility.player.PlayerUtil;
import net.minecraft.block.Block;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

public final class FakeNoSlowdown extends ModuleMode<NoSlowdownModule> {
    public FakeNoSlowdown(final NoSlowdownModule module) {
        super(module);
    }

    private final NetworkHolder outboundNetworkHolder = new NetworkHolder(OutboundNetworkBlockage.get());

    private int nextCycleTick = -1, slotChangeTick;
    private boolean runThisTick, stopUse;

    @Subscribe
    public void onSlowdown(final SlowdownEvent event) {
        if (module.getAction() != NoSlowdownModule.Action.BOW && (module.getAction() != NoSlowdownModule.Action.USEABLE || this.outboundNetworkHolder.isBlocking()) && mc.player.age - slotChangeTick != 1) {
            event.cancel();
        }
    }

    @Subscribe
    public void onSlotChange(final SlotChangeEvent event) {
        release();
        resetCycle();

        assert mc.player != null;
        slotChangeTick = mc.player.age;
    }

    @Subscribe
    public void onReceivePacket(final ReceivePacketEvent event) {
        if (event.getPacket() instanceof EntityStatusS2CPacket statusS2CPacket) {
            if (mc.player != null && statusS2CPacket.getEntity(mc.world) == mc.player) {
                release();
            }
        }
    }

    @Subscribe
    public void onPreGameTick(final PreGameTickEvent event) {
        if (mc.player == null || mc.currentScreen != null || mc.getOverlay() != null) {
            resetCycle();
            this.release();
        }
    }

    @Subscribe
    public void onPostHandleInput(final PostHandleInputEvent event) {
        if (mc.player == null || module.getAction() != NoSlowdownModule.Action.BLOCKABLE) {
            return;
        }

        if (this.stopUse && mc.player.isUsingItem()) {
            this.block();
            assert mc.interactionManager != null;
            mc.interactionManager.stopUsingItem(mc.player);

            this.stopUse = false;
        }
    }

    @Subscribe(priority = 1)
    public void onMouseHandleInput(final MouseHandleInputEvent event) {
        if (mc.player == null) {
            return;
        }

        final MouseButton rightButton = MouseHelper.getRightButton();

        runThisTick = false;

        if (rightButton.isPressed() && module.getAction() == NoSlowdownModule.Action.BLOCKABLE) {
            final int age = mc.player.age;

            if (nextCycleTick < 0) {
                nextCycleTick = age;
            }

            if (age >= nextCycleTick) {
                if (this.outboundNetworkHolder.isBlocking()) {
                    release();
                }

                runThisTick = true;
                nextCycleTick = age + 2;
            } else if (!this.outboundNetworkHolder.isBlocking()) {
                block();
            }
        } else {
            resetCycle();
            if (!mc.player.isUsingItem()) {
                release();
            } else if (!this.outboundNetworkHolder.isBlocking() && module.getAction() == NoSlowdownModule.Action.BLOCKABLE) {
                block();
            }
        }

        if (module.getAction() == NoSlowdownModule.Action.BLOCKABLE) {
            if (rightButton.isPressed()) {
                if (runThisTick) {
                    if (!mc.player.isUsingItem() || !this.outboundNetworkHolder.isBlocking()) {
                        final Block blockOver = PlayerUtil.getBlockOver();
                        if (PlayerUtil.isBlockInteractable(blockOver) || mc.interactionManager.isBreakingBlock()) {
                            return;
                        }

                        this.stopUse = true;
                        rightButton.setPressed();
                    } else {
                        rightButton.setDisabled();
                    }
                } else {
                    rightButton.setDisabled();
                    if (!this.outboundNetworkHolder.isBlocking()) {
                        block();
                    }
                }
            } else {
                this.stopUse = false;
            }
        } else {
            this.stopUse = false;
        }
    }

    private void block() {
        this.outboundNetworkHolder.block();
    }

    private void release() {
        this.outboundNetworkHolder.release();
    }

    private void resetCycle() {
        this.stopUse = false;
        this.runThisTick = false;
        this.nextCycleTick = -1;
    }

    @Override
    public void onDisable() {
        this.release();
        resetCycle();
        super.onDisable();
    }

    @Override
    public Enum<?> getEnumValue() {
        return NoSlowdownModule.Mode.FAKE;
    }
}
