package dev.cfood.cantonesedelight.block;

public enum CropKind {
    SOYBEAN("soybean", "wild_soybeans"), SCALLION("scallion", "wild_scallions"),
    GINGER("ginger", "wild_ginger"), GARLIC("garlic", "wild_garlic"),
    WATER_SPINACH("water_spinach", "wild_water_spinach"), BELL_PEPPER("bell_pepper", "wild_bell_peppers"),
    CHINESE_KALE("chinese_kale", "wild_chinese_kale");
    // The kale blockstates share the single-block pepper geometry until dedicated art lands.
    int geometryIndex() { return this == CHINESE_KALE ? BELL_PEPPER.ordinal() : ordinal(); }
    String seedId() { return this == CHINESE_KALE ? "chinese_kale_seeds" : id; }
    public final String id, wildId;
    CropKind(String id, String wildId) { this.id=id; this.wildId=wildId; }
}
