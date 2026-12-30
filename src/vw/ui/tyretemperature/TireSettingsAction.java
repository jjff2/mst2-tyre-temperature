/*
 * Decompiled with CFR 0.152.
 */
package vw.ui.tyretemperature;

import vw.ui.tyretemperature.DisplayPreference;

public final class TireSettingsAction {
    public static final String VIEW = "CAR_SETUP_TIRES_SETTINGS";
    public static final String ROW = "JFVAG_TyreTemperature_Display";
    public static final String BUTTON = "JFVAG_TyreTemperature_Checkbox";
    private final DisplayPreference pref;
    private final Row row;

    public TireSettingsAction(Row row) {
        this(DisplayPreference.instance(), row);
    }

    public TireSettingsAction(DisplayPreference displayPreference, Row row) {
        this.pref = displayPreference;
        this.row = row;
        row.checked(displayPreference.get());
    }

    public boolean release() {
        boolean bl = this.pref.set(!this.pref.get());
        this.row.checked(this.pref.get());
        return bl;
    }

    public void refresh() {
        this.row.checked(this.pref.get());
    }

    public static interface Row {
        public void checked(boolean var1);
    }
}
