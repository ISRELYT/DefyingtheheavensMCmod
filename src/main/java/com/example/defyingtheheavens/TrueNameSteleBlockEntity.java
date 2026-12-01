package com.example.defyingtheheavens;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A true-name stele's realm (its corpse's index: TrueNameSteleBlock), sent to the client with the chunk so its renderer knows whose true name
 * to cut into its face.
 */
public class TrueNameSteleBlockEntity extends BlockEntity {
	private int corpse = -1;

	public TrueNameSteleBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.TRUE_NAME_STELE, pos, state);
	}

	/** The corpse realm whose stele it is (-1: none yet). */
	public int corpse() {
		return corpse;
	}

	public void setCorpse(int index) {
		corpse = index;
		setChanged();
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.putInt("Corpse", corpse);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		corpse = tag.contains("Corpse") ? tag.getInt("Corpse") : -1;
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
