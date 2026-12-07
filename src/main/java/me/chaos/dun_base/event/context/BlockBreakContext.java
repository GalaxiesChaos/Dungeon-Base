package me.chaos.dun_base.event.context;

import me.chaos.dun_base.event.EventContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/** The subject (always a player) broke a block. */
public class BlockBreakContext extends EventContext {
	private final BlockPos pos;
	private final BlockState state;

	public BlockBreakContext(Player player, BlockPos pos, BlockState state) {
		super(player);
		this.pos = pos;
		this.state = state;
	}

	public Player player() {
		return (Player) subject();
	}

	public BlockPos pos() {
		return pos;
	}

	public BlockState state() {
		return state;
	}
}
