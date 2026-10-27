package dev.cfood.cantonesedelight.block.entity;

/** Owner-frozen Gate 11.2 parameters; active batches retain their saved parameter snapshot. */
public record WokParameters(int chargesPerBottle, int chargesPerBatch, int maxOilCharges,
                            long stageOneTicks, long stageTwoTicks, long safeTicks, long overcookTicks) {
    public static final WokParameters RELEASE=new WokParameters(4,1,8,160,160,300,200);
    public WokParameters {
        if (chargesPerBottle <= 0 || chargesPerBatch <= 0 || maxOilCharges < chargesPerBottle
            || maxOilCharges < chargesPerBatch || stageOneTicks <= 0 || stageTwoTicks <= 0
            || safeTicks <= 0 || overcookTicks <= 0) throw new IllegalArgumentException("Wok parameters must be positive and fit the oil reserve");
    }
    public net.minecraft.nbt.CompoundTag save() {
        var t=new net.minecraft.nbt.CompoundTag();
        t.putInt("PerBottle",chargesPerBottle);t.putInt("PerBatch",chargesPerBatch);t.putInt("Maximum",maxOilCharges);
        t.putLong("StageOne",stageOneTicks);t.putLong("StageTwo",stageTwoTicks);t.putLong("Safe",safeTicks);t.putLong("Overcook",overcookTicks);return t;
    }
    public static WokParameters load(net.minecraft.nbt.CompoundTag t) {
        try{return new WokParameters(t.getInt("PerBottle"),t.getInt("PerBatch"),t.getInt("Maximum"),t.getLong("StageOne"),t.getLong("StageTwo"),t.getLong("Safe"),t.getLong("Overcook"));}
        catch(IllegalArgumentException invalid){return null;}
    }
}
