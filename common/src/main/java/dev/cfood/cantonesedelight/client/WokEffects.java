package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity.Phase;
import dev.cfood.cantonesedelight.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/** One sound channel per loaded pan. The sound engine owns clip duration, including resource packs. */
final class WokEffects implements Runnable {
    private static final DustParticleOptions OIL = new DustParticleOptions(new Vector3f(1F,.73F,.21F),.35F);
    private final WokBlockEntity wok;
    private final RandomSource random = RandomSource.create();
    private Clip current;
    private ResourceLocation last;
    private int lastStir;
    private int retry;

    WokEffects(WokBlockEntity wok) { this.wok = wok; }

    private boolean nearby() {
        var mc = Minecraft.getInstance();
        return mc.level != null && mc.level == wok.getLevel() && !wok.isRemoved()
            && mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(wok.getBlockPos().getCenter()) < 144;
    }

    @Override public void run() {
        boolean active = wok.phase() != Phase.IDLE;
        if ((!active && wok.oilCharges() == 0) || !nearby() || !wok.heated()) {
            stopClip();
            lastStir = wok.clientStirCount();
            return;
        }
        boolean smoking = wok.phase() == Phase.OVERCOOKING || wok.phase() == Phase.BURNT;
        var sounds = Minecraft.getInstance().getSoundManager();
        if (current != null && (!active || current.smoking != smoking)) stopClip();
        if (active && (current == null || !sounds.isActive(current))) {
            if (retry <= 0) {
                current = new Clip(smoking);
                sounds.play(current);
                retry = 10; // Back off if sounds are muted or unavailable.
            } else retry--;
        } else retry = 0;

        var level = wok.getLevel();
        var pos = wok.getBlockPos();
        double x = pos.getX()+.5, y = pos.getY()+.23, z = pos.getZ()+.5;
        if (lastStir != wok.clientStirCount()) {
            lastStir = wok.clientStirCount();
            if (level.getGameTime() - wok.clientStirTick() <= 2) {
                double angle = random.nextDouble()*Math.PI*2;
                for (int i=0; i<4; i++, angle+=.48) {
                    level.addParticle(OIL, x+.19*Math.cos(angle), y+.03+random.nextDouble()*.12,
                        z+.19*Math.sin(angle), .02*Math.cos(angle), .032, .02*Math.sin(angle));
                }
            }
        }
        if (!smoking && wok.oilForDrop()>0 && random.nextInt(12)==0)
            level.addParticle(OIL,x+random.triangle(0,.11),pos.getY()+.14,z+random.triangle(0,.11),0,.012,0);
        if (!active) return;
        boolean cooking = wok.phaseElapsedTicks() < wok.phaseDurationTicks()
            && (wok.phase()==Phase.STAGE_1 || wok.phase()==Phase.STAGE_2 && wok.stageTwoStirred());
        if (random.nextInt(smoking ? 4 : cooking ? 7 : 30)==0)
            level.addParticle(smoking ? ParticleTypes.SMOKE : ParticleTypes.CLOUD,
                x+random.triangle(0,.13),y,z+random.triangle(0,.13),0,smoking?.04:.014,0);
    }

    private void stopClip() {
        if (current != null) Minecraft.getInstance().getSoundManager().stop(current);
        current = null;
        retry = 0;
    }

    private final class Clip extends AbstractTickableSoundInstance {
        private final boolean smoking;

        Clip(boolean smoking) {
            super(smoking ? ModSounds.WOK_OVERCOOK.get() : ModSounds.WOK_SIZZLE.get(),
                SoundSource.BLOCKS, WokEffects.this.random);
            this.smoking = smoking;
            x = wok.getBlockPos().getX()+.5;
            y = wok.getBlockPos().getY()+.22;
            z = wok.getBlockPos().getZ()+.5;
            pitch = .95F + random.nextFloat()*.10F;
            volume = targetVolume();
        }

        private float targetVolume() {
            if (wok.phase()==Phase.BURNT) return .22F;
            if (smoking) return .67F;
            return wok.phase()==Phase.DONE ? .32F : .52F;
        }

        @Override public WeighedSoundEvents resolve(SoundManager manager) {
            var event = super.resolve(manager);
            // Respect custom event weights and tolerate a resource pack with only one variant.
            for (int i=0; i<8 && event!=null && sound.getLocation().equals(last); i++)
                event = super.resolve(manager);
            if (event != null) last = sound.getLocation();
            return event;
        }

        @Override public void tick() {
            if (this != current || !nearby() || wok.phase()==Phase.IDLE || !wok.heated()) stop();
            else volume += (targetVolume() - volume) * .25F;
        }
    }
}
