package com.example.locosounds;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class ClientSounds {
    // Настройки: под какие значения звук выходит на максимум
    static final double MAX_SPEED = 20.0;  // блоков/с
    static final double FULL_ACCEL = 1.0;  // разгон = полный газ
    static final double FULL_DECEL = 1.5;  // замедление = полный тормоз
    static final double HEAR_DISTANCE = 64.0;

    enum Kind { ROLL, MOTOR, BRAKE }

    static void tick(SoundBlockEntity be) {
        Vec3 pos = worldPos(be);
        if (be.lastPos != null) {
            double raw = pos.distanceTo(be.lastPos) * 20.0;
            if (raw < 200) { // большие скачки = телепорт или портал
                double old = be.speed;
                be.speed += (raw - be.speed) * 0.2;
                be.acceleration += ((be.speed - old) * 20.0 - be.acceleration) * 0.15;
            }
        }
        be.lastPos = pos;

        var player = Minecraft.getInstance().player;
        if (player == null || player.position().distanceTo(pos) > HEAR_DISTANCE) return;

        boolean metro = ((SoundBlock) be.getBlockState().getBlock()).metro;
        LocoSounds.Set set = metro ? LocoSounds.METRO_SET : LocoSounds.GROUND_SET;
        SoundEvent[] events = { set.roll.get(), set.motor.get(), set.brake.get() };
        if (be.layers == null) be.layers = new Object[3];
        for (Kind kind : Kind.values()) {
            int i = kind.ordinal();
            if (!(be.layers[i] instanceof Layer layer) || layer.isStopped()) {
                Layer created = new Layer(events[i], kind, be, metro);
                be.layers[i] = created;
                Minecraft.getInstance().getSoundManager().play(created);
            }
        }
    }

    static Vec3 worldPos(SoundBlockEntity be) {
        return SableCompanion.INSTANCE.projectOutOfSubLevel(be.getLevel(), Vec3.atCenterOf(be.getBlockPos()));
    }

    static final class Layer extends AbstractTickableSoundInstance {
        private final Kind kind;
        private final SoundBlockEntity be;
        private final boolean metro;

        Layer(SoundEvent event, Kind kind, SoundBlockEntity be, boolean metro) {
            super(event, SoundSource.BLOCKS, SoundInstance_random());
            this.kind = kind;
            this.be = be;
            this.metro = metro;
            this.looping = true;
            this.delay = 0;
            this.volume = 0.0f;
            move(worldPos(be));
        }

        private static net.minecraft.util.RandomSource SoundInstance_random() {
            return net.minecraft.util.RandomSource.create();
        }

        private void move(Vec3 p) {
            x = p.x;
            y = p.y;
            z = p.z;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            var mc = Minecraft.getInstance();
            if (be.isRemoved() || be.getLevel() != mc.level || mc.player == null) {
                stop();
                return;
            }
            Vec3 p = worldPos(be);
            if (mc.player.position().distanceTo(p) > HEAR_DISTANCE + 8) {
                stop();
                return;
            }
            move(p);

            float s = (float) Mth.clamp(be.speed / MAX_SPEED, 0, 1);
            float moving = (float) Mth.clamp(be.speed / 1.0, 0, 1);
            float gas = (float) Mth.clamp(be.acceleration / FULL_ACCEL, 0, 1) * moving;
            float brake = (float) Mth.clamp(-be.acceleration / FULL_DECEL, 0, 1) * moving;

            switch (kind) {
                case ROLL -> {
                    volume = moving * (0.3f + 0.7f * s);
                    pitch = 0.6f + 1.0f * s;
                }
                case MOTOR -> {
                    float idle = metro ? 0.0f : 0.25f; // дизель тарахтит и на стоянке
                    volume = idle + moving * 0.15f + gas * 0.6f;
                    pitch = metro ? 0.6f + 1.4f * s : 0.8f + 0.5f * s + 0.3f * gas;
                }
                case BRAKE -> {
                    volume += (brake * 0.55f - volume) * 0.15f; // плавное нарастание
                    pitch = 0.85f + 0.15f * s;
                }
            }
        }
    }
}
