package com.android.systemui.monet;

import com.google.ux.material.libmonet.dynamiccolor.ColorSpec.SpecVersion;
import com.google.ux.material.libmonet.dynamiccolor.DynamicColor;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme.Platform;
import com.google.ux.material.libmonet.dynamiccolor.MaterialDynamicColors;
import com.google.ux.material.libmonet.dynamiccolor.Variant;
import com.google.ux.material.libmonet.hct.Hct;
import com.google.ux.material.libmonet.palettes.TonalPalette;
import com.google.ux.material.libmonet.scheme.SchemeVibrant;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SchemePureColor extends DynamicScheme {
    /** Roles de superficie que ESTAILO reconstruye desde su semilla. */
    public static final List<String> UI_STYLE_SURFACE_ROLES = Arrays.asList(
            "surface", "surface_dim", "surface_bright",
            "surface_container_lowest", "surface_container_low",
            "surface_container", "surface_container_high",
            "surface_container_highest", "surface_variant");

    private final MaterialDynamicColors mMaterialColors = new MaterialDynamicColors();
    private final PureColorPaletteSpec mPureColorSpec;
    private final Map<String, TonalPalette> mPinnedPalettes;
    private final TonalPalette mUIStyleSurfacePalette;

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
                /*neutral*/ neutralFrom(spec, typographyChroma(spec)),
                /*neutralVariant*/ neutralFrom(spec, typographyChroma(spec)),
                Optional.of(vibrant.errorPalette));
        mPureColorSpec = spec;
        mUIStyleSurfacePalette = spec.pureColorNeutralAnchorArgb != 0
                ? TonalPalette.fromHueAndChroma(
                        Hct.fromInt(spec.pureColorNeutralSeedArgb).getHue(),
                        spec.pureColorNeutralChroma)
                : null;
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

    /** La tipografía no hereda el croma de ESTAILO; sólo las superficies. */
    private static double typographyChroma(PureColorPaletteSpec spec) {
        return spec.pureColorNeutralAnchorArgb != 0 ? 0.0 : spec.pureColorNeutralChroma;
    }

    private static TonalPalette neutralFrom(PureColorPaletteSpec spec, double chroma) {
        Hct seed = Hct.fromInt(spec.pureColorNeutralSeedArgb);
        return TonalPalette.fromHueAndChroma(seed.getHue(), chroma);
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

    /** true cuando ESTAILO inyectó semilla y ancla en este modo. */
    public boolean hasUIStyleSurfaces() {
        return mPureColorSpec.pureColorNeutralAnchorArgb != 0;
    }

    /** Paleta de la rampa: la misma que usa Material para cada rol. */
    public TonalPalette surfacePaletteFor(String role) {
        if (mUIStyleSurfacePalette != null) {
            return mUIStyleSurfacePalette;
        }
        return "surface_variant".equals(role) ? neutralVariantPalette : neutralPalette;
    }

    /**
     * Rampa de superficies derivada del seed. En oscuro los containers bajos se
     * aplanan en la base y la elevación aparece en high/bright/highest; en claro
     * la rampa desciende desde la base. El contraste Material (-1..1) ensancha o
     * reduce el escalón.
     */
    public double surfaceToneFor(String role) {
        if (!hasUIStyleSurfaces()) {
            return materialSurface(role).tone.apply(this);
        }
        double base = Hct.fromInt(mPureColorSpec.pureColorNeutralSeedArgb).getTone();
        double step = isDark ? 2.8 + 1.5 * contrastLevel : 2.0 + 1.0 * contrastLevel;
        double tone = switch (role) {
            case "surface" -> base;
            case "surface_dim" -> isDark ? base : base - 5.5 * step;
            case "surface_container_lowest" -> isDark ? base - 0.5 * step : base + step;
            case "surface_container_low" -> isDark ? base : base - step;
            case "surface_container" -> isDark ? base : base - 2.0 * step;
            case "surface_container_high" ->
                    isDark ? base + 2.75 * step : base - 3.0 * step;
            case "surface_container_highest" ->
                    isDark ? base + 3.75 * step : base - 4.0 * step;
            case "surface_bright" -> isDark ? base + 2.75 * step : base;
            case "surface_variant" -> isDark ? base + 3.25 * step : base - 4.0 * step;
            default -> base;
        };
        return Math.max(0.0, Math.min(100.0, tone));
    }

    private DynamicColor materialSurface(String role) {
        return switch (role) {
            case "surface" -> mMaterialColors.surface();
            case "surface_dim" -> mMaterialColors.surfaceDim();
            case "surface_bright" -> mMaterialColors.surfaceBright();
            case "surface_container_lowest" -> mMaterialColors.surfaceContainerLowest();
            case "surface_container_low" -> mMaterialColors.surfaceContainerLow();
            case "surface_container" -> mMaterialColors.surfaceContainer();
            case "surface_container_high" -> mMaterialColors.surfaceContainerHigh();
            case "surface_container_highest" -> mMaterialColors.surfaceContainerHighest();
            case "surface_variant" -> mMaterialColors.surfaceVariant();
            default -> mMaterialColors.surface();
        };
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
