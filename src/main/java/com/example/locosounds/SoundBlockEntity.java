package com.example.locosounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SoundBlockEntity extends BlockEntity {
    // Только для клиента
    Vec3 lastPos;
    double speed;         // блоков в секунду
    double acceleration;  // блоков в секунду за секунду
    Object[] layers;

    public SoundBlockEntity(BlockPos pos, BlockState state) {
        super(LocoSounds.ENTITY.get(), pos, state);
    }
}
