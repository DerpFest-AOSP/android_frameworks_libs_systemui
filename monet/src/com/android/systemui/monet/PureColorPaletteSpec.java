package com.android.systemui.monet;

import android.annotation.ColorInt;

import com.google.ux.material.libmonet.hct.Hct;

/** Especificación cromática BOALS: semillas + anclas fijadas por rol. */
public final class PureColorPaletteSpec {
    @ColorInt public final int pureColorAccentSeedArgb;
    @ColorInt public final int pureColorAccentAnchorArgb;
    @ColorInt public final int pureColorTertiarySeedArgb;
    @ColorInt public final int pureColorNeutralSeedArgb;
    @ColorInt public final int pureColorNeutralAnchorArgb;
    public final double pureColorAccentAnchorTone;
    public final double pureColorTertiaryAnchorTone;
    public final double pureColorNeutralAnchorTone;
    public final double pureColorTertiaryHueDelta;
    public final double pureColorTertiaryChromaFactor;
    public final double pureColorNeutralChroma;
    /** Valor crudo de boals_pure_*. INHERIT/BOTH fijan en ambos modos. */
    public String pureColorPurityValue = "INHERIT";
    /** Valor crudo de boals_tertiary_pure_*. INHERIT/BOTH fijan en ambos modos. */
    public String pureColorTertiaryPurityValue = "INHERIT";
    /** 0 = sin derivado; el modo correspondiente cae a Vibrant. */
    @ColorInt public int pureColorTonalAccentLightArgb = 0;
    @ColorInt public int pureColorTonalAccentDarkArgb = 0;
    public double pureColorTonalAccentLightTone = 0.0;
    public double pureColorTonalAccentDarkTone = 0.0;

    public PureColorPaletteSpec(
            @ColorInt int pureColorAccentSeedArgb,
            @ColorInt int pureColorAccentAnchorArgb,
            @ColorInt int pureColorTertiarySeedArgb,
            @ColorInt int pureColorNeutralSeedArgb,
            double pureColorAccentAnchorTone,
            double pureColorTertiaryAnchorTone,
            double pureColorTertiaryHueDelta,
            double pureColorTertiaryChromaFactor,
            double pureColorNeutralChroma,
            @ColorInt int pureColorNeutralAnchorArgb,
            double pureColorNeutralAnchorTone) {
        this.pureColorAccentSeedArgb = pureColorAccentSeedArgb;
        this.pureColorAccentAnchorArgb = pureColorAccentAnchorArgb;
        this.pureColorTertiarySeedArgb = pureColorTertiarySeedArgb;
        this.pureColorNeutralSeedArgb = pureColorNeutralSeedArgb;
        this.pureColorAccentAnchorTone = pureColorAccentAnchorTone;
        this.pureColorTertiaryAnchorTone = pureColorTertiaryAnchorTone;
        this.pureColorTertiaryHueDelta = pureColorTertiaryHueDelta;
        this.pureColorTertiaryChromaFactor = pureColorTertiaryChromaFactor;
        this.pureColorNeutralChroma = pureColorNeutralChroma;
        this.pureColorNeutralAnchorArgb = pureColorNeutralAnchorArgb;
        this.pureColorNeutralAnchorTone = pureColorNeutralAnchorTone;
    }

    /** Para preview y tests que no tienen acceso a Settings. */
    public static PureColorPaletteSpec fromSeed(int seed) {
        double tone = Hct.fromInt(seed).getTone();
        return new  PureColorPaletteSpec(seed, seed, seed, seed, tone, tone, 60.0, 0.65,
                0.0, 0, 0.0);
    }

    /** Fase 2: el ancla es el color declarado, que también es el seed. */
    public PureColorPaletteSpec withNeutralSeed(
            int newNeutralSeed, double neutralChroma, int neutralAnchorArgb) {
        PureColorPaletteSpec copy = new PureColorPaletteSpec(
                pureColorAccentSeedArgb, pureColorAccentAnchorArgb,
                pureColorTertiarySeedArgb, newNeutralSeed, pureColorAccentAnchorTone,
                pureColorTertiaryAnchorTone, pureColorTertiaryHueDelta,
                pureColorTertiaryChromaFactor, neutralChroma,
                neutralAnchorArgb,
                neutralAnchorArgb != 0 ? Hct.fromInt(neutralAnchorArgb).getTone() : 0.0);
                copy.pureColorPurityValue = pureColorPurityValue;
                copy.pureColorTertiaryPurityValue = pureColorTertiaryPurityValue;
                copy.pureColorTonalAccentLightArgb = pureColorTonalAccentLightArgb;
                copy.pureColorTonalAccentDarkArgb = pureColorTonalAccentDarkArgb;
                copy.pureColorTonalAccentLightTone = pureColorTonalAccentLightTone;
                copy.pureColorTonalAccentDarkTone = pureColorTonalAccentDarkTone;
                return copy;
    }
}