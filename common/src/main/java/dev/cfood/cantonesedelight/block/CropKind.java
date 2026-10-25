package dev.cfood.cantonesedelight.block;

public enum CropKind {
    SOYBEAN("soybean", "wild_soybeans"), SCALLION("scallion", "wild_scallions"),
    GINGER("ginger", "wild_ginger"), GARLIC("garlic", "wild_garlic"),
    WATER_SPINACH("water_spinach", "wild_water_spinach"), BELL_PEPPER("bell_pepper", "wild_bell_peppers");
    public final String id, wildId;
    CropKind(String id, String wildId) { this.id=id; this.wildId=wildId; }
}
