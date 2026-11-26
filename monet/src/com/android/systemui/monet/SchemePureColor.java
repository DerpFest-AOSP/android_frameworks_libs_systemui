package com.android.systemui.monet;

import com.google.ux.material.libmonet.dynamiccolor.ColorSpec.SpecVersion;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme.Platform;
import com.google.ux.material.libmonet.dynamiccolor.Variant;
import com.google.ux.material.libmonet.hct.Hct;
import com.google.ux.material.libmonet.palettes.TonalPalette;
import com.google.ux.material.libmonet.scheme.SchemeVibrant;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SchemePureColor extends DynamicScheme {
    private final PureColorPaletteSpec mPureColorSpec;
    private final Map<String, TonalPalette> mPinnedPalettes;

    public SchemePureColor(PureColorPaletteSpec spec, boolean isDark, double contrastLevel,
            SpecVersion specVersion, Platform platform) {
        this(spec, isDark, contrastLevel, specVersion, platform,
                new SchemeVibrant(Hct.fromInt(spec.pureColorAccentSeedArgb),
                        isDark, contrastLevel, specVersion, platform));
    }

    private SchemePureColor(PureColorPaletteSpec spec, boolean isDark, double contrastLevel,
            SpecVersion specVersion, Platform platform, SchemeVibrant vibrant) {
        super(
                Hct.fromInt(spec.pureColorAccentSeedArgb),
                Variant.VIBRANT,
                isDark,
                contrastLevel,
                platform,
                specVersion,
                /*primary*/ vibrant.primaryPalette,
                /*secondary*/ vibrant.secondaryPalette,
                /*tertiary*/ vibrant.tertiaryPalette,
                /*neutral*/ neutralFrom(spec),
                /*neutralVariant*/ neutralFrom(spec),
                Optional.of(vibrant.errorPalette));
        mPureColorSpec = spec;
        Map<String, TonalPalette> pinned = new HashMap<>();
        if (isColorPureHere()) {
            pinned.put("primary", TonalPalette.fromInt(spec.pureColorAccentAnchorArgb));
        } else if (pureColorAccentDerivedHere()) {
            pinned.put("primary", TonalPalette.fromInt(pureColorAccentArgb()));
        }
        // El secundario es la mezcla exacta y no depende del modo.
        pinned.put("secondary", TonalPalette.fromInt(pureColorSecondaryArgb()));
        if (isTertiaryColorPureHere()) {
            pinned.put("tertiary", TonalPalette.fromInt(spec.pureColorTertiarySeedArgb));
        }
        if (isColorPureHere() || pureColorAccentDerivedHere()) {
            pinned.put("onPrimary", TonalPalette.fromInt(pureColorAccentArgb()));
        }
        if (spec.pureColorNeutralAnchorArgb != 0) {
            pinned.put("background", TonalPalette.fromInt(spec.pureColorNeutralAnchorArgb));
        }
        mPinnedPalettes = pinned;
    }

    private static TonalPalette neutralFrom(PureColorPaletteSpec spec) {
        Hct seed = Hct.fromInt(spec.pureColorNeutralSeedArgb);
        return TonalPalette.fromHueAndChroma(seed.getHue(), spec.pureColorNeutralChroma);
    }

    /** true = fijar al ancla; false = generar con Vibrant. */
    public boolean isColorPureHere() {
        String p = mPureColorSpec.pureColorPurityValue;
        if (p == null) p = "INHERIT";
        return "BOTH".equals(p)
                || "INHERIT".equals(p)
                || (isDark ? "DARK".equals(p) : "LIGHT".equals(p));
    }

    /** true = fijar el contraste; false = generar con Vibrant. */
    public boolean isTertiaryColorPureHere() {
        String p = mPureColorSpec.pureColorTertiaryPurityValue;
        if (p == null) p = "INHERIT";
        return "BOTH".equals(p)
                || "INHERIT".equals(p)
                || (isDark ? "DARK".equals(p) : "LIGHT".equals(p));
    }
    /** true = el modo no está cubierto por boals_pure y hay derivado. */
    public boolean pureColorAccentDerivedHere() {
        if (isColorPureHere()) return false;
        return isDark ? mPureColorSpec.pureColorTonalAccentDarkArgb != 0
                      : mPureColorSpec.pureColorTonalAccentLightArgb != 0;
    }

    /** Ancla vigente del acento; 0 cuando se usa la rampa Vibrant. */
    public int pureColorAccentArgb() {
        if (isColorPureHere()) return mPureColorSpec.pureColorAccentAnchorArgb;
        return isDark ? mPureColorSpec.pureColorTonalAccentDarkArgb
                      : mPureColorSpec.pureColorTonalAccentLightArgb;
    }

    /** El secundario no tiene semilla propia: sigue al acento vigente. */
    public int pureColorSecondaryArgb() {
        return pureColorAccentDerivedHere() ? pureColorAccentArgb()
                : mPureColorSpec.pureColorAccentAnchorArgb;
    }

    private double pureColorAccentTone() {
        return isDark ? mPureColorSpec.pureColorTonalAccentDarkTone
                      : mPureColorSpec.pureColorTonalAccentLightTone;
    }

    public double anchorToneFor(String role) {
        return switch (role) {
            case "primary" -> isColorPureHere()
                    ? mPureColorSpec.pureColorAccentAnchorTone
                    : pureColorAccentDerivedHere() ? pureColorAccentTone()
                    : (isDark ? 80.0 : 40.0);
            case "secondary" -> pureColorAccentDerivedHere()
                    ? pureColorAccentTone()
                    : mPureColorSpec.pureColorAccentAnchorTone;
            case "onPrimary" -> 10.0;
            case "tertiary" -> isTertiaryColorPureHere()
                    ? mPureColorSpec.pureColorTertiaryAnchorTone
                    : (isDark ? 80.0 : 40.0);
            case "background" -> mPureColorSpec.pureColorNeutralAnchorArgb != 0
                    ? mPureColorSpec.pureColorNeutralAnchorTone
                    : (isDark ? 4.0 : (platform == Platform.PHONE ? 97.0 : 98.0));
            default -> 50.0;
        };
    }

    /** shade = 1000 - 10 x tone; es la clave del mapa de pines. */
    public int pureColorAnchorShade(String role) {
        return (int) (1000 - 10 * anchorToneFor(role));
    }

    /** Paleta del ancla: en ese tone devuelve el hex fijado, sin cambios. */
    public TonalPalette paletteFor(String role) {
        TonalPalette pinned = mPinnedPalettes.get(role);
        if (pinned != null) return pinned;
        return switch (role) {
            case "background" -> neutralPalette;
            case "secondary" -> secondaryPalette;
            case "tertiary" -> tertiaryPalette;
            default -> primaryPalette;
        };
    }

    public boolean hasPinnedNeutralBackground() {
        return mPinnedPalettes.containsKey("background");
    }

    public PureColorPaletteSpec getPureColorSpec() {
        return mPureColorSpec;
    }
}
