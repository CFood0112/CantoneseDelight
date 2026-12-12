package dev.cfood.cantonesedelight.entity;

import dev.cfood.cantonesedelight.world.LoadedChunks;
import dev.cfood.cantonesedelight.registry.ModEntities;
import dev.cfood.cantonesedelight.registry.ModSounds;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** A territorial animal, never a Chicken or TamableAnimal. All targets/timers are transient. */
public final class GooseEntity extends Animal {
    public enum Behavior {CALM,WARNING,ATTACK}
    public static final TagKey<net.minecraft.world.item.Item> FOOD=TagKey.create(Registries.ITEM,ResourceLocation.parse("cantonesedelight:goose_food"));
    private static final EntityDataAccessor<Integer> BEHAVIOR=SynchedEntityData.defineId(GooseEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DOMESTIC=SynchedEntityData.defineId(GooseEntity.class,EntityDataSerializers.BOOLEAN);
    public static final int CHASE_TICKS=200;
    public static final double GROUP_RADIUS=10,CHASE_RADIUS=12;
    private Player intruder;
    private Vec3 chaseOrigin;
    private int warningTicks,attackTicks,calmCooldown,unseenTicks,waterTicks;
    private boolean protectingYoung;
    public GooseEntity(EntityType<? extends GooseEntity> type,Level level){
        super(type,level);setPathfindingMalus(PathType.WATER,0);setPathfindingMalus(PathType.WATER_BORDER,0);
    }
    public static AttributeSupplier.Builder attributes(){return Animal.createMobAttributes().add(Attributes.MAX_HEALTH,10).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.FOLLOW_RANGE,16).add(Attributes.ATTACK_DAMAGE,2).add(Attributes.ATTACK_KNOCKBACK,.2);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(BEHAVIOR,0);builder.define(DOMESTIC,false);}
    public Behavior behavior(){return Behavior.values()[Math.clamp(entityData.get(BEHAVIOR),0,2)];}
    public boolean isDomestic(){return entityData.get(DOMESTIC);}
    public boolean protectingYoung(){return protectingYoung;}
    public int remainingChaseTicks(){return attackTicks;}
    public double warningRadius(){return protectingYoung?5:isDomestic()?2:3;}
    public double attackRadius(){return protectingYoung?2.5:isDomestic()?1.25:1.75;}
    public int warningDuration(){return protectingYoung?20:isDomestic()?60:40;}
    private void setBehavior(Behavior state){entityData.set(BEHAVIOR,state.ordinal());}
    @Override protected PathNavigation createNavigation(Level level){return new AmphibiousPathNavigation(this,level);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new PanicGoal(this,1.3){@Override public boolean canUse(){return (isBaby()||isOnFire())&&super.canUse();}});
        goalSelector.addGoal(1,new MeleeAttackGoal(this,1.2,false){@Override public boolean canUse(){return !isBaby()&&behavior()==Behavior.ATTACK&&super.canUse();}@Override public boolean canContinueToUse(){return !isBaby()&&behavior()==Behavior.ATTACK&&super.canContinueToUse();}});
        goalSelector.addGoal(1,new WarningGoal());
        goalSelector.addGoal(2,new BreedGoal(this,1));
        goalSelector.addGoal(3,new TemptGoal(this,1.05,this::isFood,false){@Override public boolean canUse(){return behavior()==Behavior.CALM&&super.canUse();}});
        goalSelector.addGoal(4,new FollowParentGoal(this,1.05));
        goalSelector.addGoal(5,new WaterAndShoreGoal());
        goalSelector.addGoal(6,new CohesionGoal());
        goalSelector.addGoal(7,new RandomStrollGoal(this,.85,100));
        goalSelector.addGoal(8,new LookAtPlayerGoal(this,Player.class,6));
        goalSelector.addGoal(9,new RandomLookAroundGoal(this));
    }
    @Override public boolean isFood(ItemStack stack){return stack.is(FOOD);}
    @Override public GooseEntity getBreedOffspring(ServerLevel level,AgeableMob partner){var baby=ModEntities.GOOSE.get().create(level);if(baby!=null)baby.entityData.set(DOMESTIC,true);return baby;}
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level,DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData group){return super.finalizeSpawn(level,difficulty,reason,group==null?new AgeableMobGroupData(.15F):group);}
    @Override public int getMaxSpawnClusterSize(){return 4;}
    @Override protected void customServerAiStep(){super.customServerAiStep();tickTerritory();}
    /** Also exercised directly by isolated state-machine tests; production calls this only from server AI. */
    public void tickTerritory(){
        if(level().isClientSide)return;
        waterTicks=isInWater()?waterTicks+1:0;
        if(isBaby()){if(behavior()!=Behavior.CALM||getTarget()!=null)calmDown();return;}
        if(tickCount%20==0){
            var found=new ArrayList<GooseEntity>(1);
            level().getEntities(ModEntities.GOOSE.get(),getBoundingBox().inflate(6),g->g!=this&&g.isAlive()&&g.isBaby()&&distanceToSqr(g)<=36,found,1);
            protectingYoung=!found.isEmpty();
        }
        if(behavior()==Behavior.ATTACK){
            if(!eligible(intruder)||--attackTicks<=0||distanceToSqr(intruder)>CHASE_RADIUS*CHASE_RADIUS||chaseOrigin==null||position().distanceToSqr(chaseOrigin)>CHASE_RADIUS*CHASE_RADIUS){calmDown();return;}
            unseenTicks=getSensing().hasLineOfSight(intruder)?0:unseenTicks+1;if(unseenTicks>=40)calmDown();return;
        }
        if(calmCooldown>0){calmCooldown--;return;}
        if(behavior()==Behavior.WARNING){
            if(!eligible(intruder)||distanceToSqr(intruder)>Math.pow(warningRadius()+.75,2)||!getSensing().hasLineOfSight(intruder)||(!protectingYoung&&holdsFood(intruder))){calmDown();return;}
            if(++warningTicks>=warningDuration()&&distanceToSqr(intruder)<=attackRadius()*attackRadius())beginAttack(intruder);
            return;
        }
        if(tickCount%10!=0)return;
        var nearby=level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(warningRadius()),p->eligible(p)&&distanceToSqr(p)<=warningRadius()*warningRadius()&&(protectingYoung||!holdsFood(p))&&getSensing().hasLineOfSight(p));
        intruder=nearby.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(intruder!=null){warningTicks=0;setBehavior(Behavior.WARNING);navigation.stop();playSound(ModSounds.GOOSE_WARNING.get(),.65F,1F);}
    }
    private boolean eligible(Player player){return player!=null&&player.isAlive()&&!player.isCreative()&&!player.isSpectator()&&player.level()==level()&&canAttack(player);}
    private boolean holdsFood(Player player){return isFood(player.getMainHandItem())||isFood(player.getOffhandItem());}
    private void beginAttack(Player player){
        if(isBaby()||!eligible(player))return;
        if(behavior()==Behavior.ATTACK&&intruder==player)return; // Repeated damage never extends this pursuit.
        intruder=player;chaseOrigin=position();attackTicks=CHASE_TICKS;unseenTicks=0;setTarget(player);setBehavior(Behavior.ATTACK);playSound(ModSounds.GOOSE_ATTACK.get(),.65F,1F);
    }
    private void calmDown(){intruder=null;setTarget(null);navigation.stop();setBehavior(Behavior.CALM);warningTicks=attackTicks=unseenTicks=0;chaseOrigin=null;calmCooldown=200;}
    @Override public boolean hurt(DamageSource source,float amount){
        boolean hurt=super.hurt(source,amount);
        if(hurt&&!level().isClientSide&&source.getEntity() instanceof Player player&&eligible(player)){
            if(!isBaby()&&isAlive())beginAttack(player);
            // One bounded search, no recursive propagation from ally to ally.
            for(var ally:level().getEntitiesOfClass(GooseEntity.class,getBoundingBox().inflate(GROUP_RADIUS),g->g!=this&&!g.isBaby()&&g.isAlive()&&distanceToSqr(g)<=GROUP_RADIUS*GROUP_RADIUS))ally.beginAttack(player);
        }
        return hurt;
    }
    @Override public boolean doHurtTarget(Entity target){return !isBaby()&&behavior()==Behavior.ATTACK&&super.doHurtTarget(target);}
    @Override public void travel(Vec3 input){
        if(isEffectiveAi()&&isInWater()){
            moveRelative(.05F,input);move(MoverType.SELF,getDeltaMovement());
            double lift=getFluidHeight(FluidTags.WATER)>getBbHeight()*.45?.03:-.01;
            setDeltaMovement(getDeltaMovement().scale(.8).add(0,lift,0));
            // Swimming feet are not grounded, so ordinary ground-step logic can stall at a bank.
            var shore=navigation.getTargetPos();
            if(horizontalCollision&&shore!=null&&LoadedChunks.contains(level(),shore)&&level().getFluidState(shore).isEmpty())setDeltaMovement(getDeltaMovement().add(0,.08,0));
        }else super.travel(input);
    }
    @Override protected SoundEvent getAmbientSound(){return ModSounds.GOOSE_AMBIENT.get();}
    @Override protected SoundEvent getHurtSound(DamageSource source){return ModSounds.GOOSE_HURT.get();}
    @Override protected SoundEvent getDeathSound(){return ModSounds.GOOSE_DEATH.get();}
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putBoolean("Domestic",isDomestic());}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);entityData.set(DOMESTIC,tag.getBoolean("Domestic"));calmDown();}
    private final class WarningGoal extends Goal {
        WarningGoal(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        public boolean canUse(){return behavior()==Behavior.WARNING;}
        public boolean canContinueToUse(){return canUse();}
        public boolean requiresUpdateEveryTick(){return true;}
        public void tick(){navigation.stop();if(intruder!=null)getLookControl().setLookAt(intruder,30,30);}
    }
    private final class CohesionGoal extends Goal {
        private GooseEntity neighbor;private int remaining;
        CohesionGoal(){setFlags(EnumSet.of(Flag.MOVE));}
        public boolean canUse(){
            if(isBaby()||behavior()!=Behavior.CALM||random.nextInt(40)!=0)return false;
            neighbor=level().getEntitiesOfClass(GooseEntity.class,getBoundingBox().inflate(8),g->g!=GooseEntity.this&&g.isAlive()&&!g.isBaby()&&g.behavior()==Behavior.CALM&&distanceToSqr(g)>16&&distanceToSqr(g)<=64).stream().min(Comparator.comparingDouble(GooseEntity.this::distanceToSqr)).orElse(null);return neighbor!=null;
        }
        public void start(){remaining=60;}
        public boolean canContinueToUse(){return remaining>0&&neighbor!=null&&neighbor.isAlive()&&behavior()==Behavior.CALM&&distanceToSqr(neighbor)>9;}
        public void tick(){remaining--;navigation.moveTo(neighbor,.9);}
        public void stop(){navigation.stop();neighbor=null;}
    }
    private final class WaterAndShoreGoal extends Goal {
        private net.minecraft.world.level.pathfinder.Path path;private int remaining;
        WaterAndShoreGoal(){setFlags(EnumSet.of(Flag.MOVE));}
        public boolean canUse(){
            if(behavior()!=Behavior.CALM||random.nextInt(60)!=0||(isInWater()&&waterTicks<200))return false;
            boolean seekWater=!isInWater();int pathBudget=2;
            for(int i=0;i<24;i++){
                var pos=blockPosition().offset(random.nextInt(13)-6,random.nextInt(5)-2,random.nextInt(13)-6);
                if(!LoadedChunks.contains(level(),pos))continue;
                boolean water=level().getFluidState(pos).is(FluidTags.WATER)&&level().getFluidState(pos.above()).isEmpty();
                boolean land=level().getBlockState(pos).isAir()&&level().getBlockState(pos.above()).isAir()&&level().getBlockState(pos.below()).isFaceSturdy(level(),pos.below(),Direction.UP);
                if(!(seekWater?water:land))continue;
                path=navigation.createPath(pos,0);if(path!=null&&path.canReach())return true;
                if(--pathBudget==0)break;
            }return false;
        }
        public void start(){remaining=160;navigation.moveTo(path,1);}
        public boolean canContinueToUse(){return behavior()==Behavior.CALM&&--remaining>0&&!navigation.isDone();}
        public void stop(){navigation.stop();path=null;}
    }
}
