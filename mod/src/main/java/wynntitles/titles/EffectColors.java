package wynntitles.titles;

import java.awt.Color;
import java.util.List;
import java.util.Map;

/**
 * The color of every letter of an effect at a given moment: the palettes and
 * the animations. Pure Java, so it is unit tested, and the only place effects
 * are colored, so nametags, chat and screens all draw them the same. Time is
 * wall-clock milliseconds, which keeps every player's copy of a title in step.
 */
public final class EffectColors {
	private static final int WHITE = 0xFFFFFF;
	/** Vanilla's bright colors in hue order, with blue lifted to read (see {@link #readable}). */
	private static final List<Integer> RAINBOW = List.of(0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5555FF, 0xFF55FF)
			.stream().map(EffectColors::readable).toList();
	/** The hue wheel for plain rainbow, sampled once, with its dark blues lifted to read. */
	private static final int[] HUES = new int[256];

	static {
		for (int i = 0; i < HUES.length; i++) {
			HUES[i] = readable(Color.HSBtoRGB(i / (float) HUES.length, 0.8f, 0.9f) & 0xFFFFFF);
		}
	}

	/**
	 * Each palette is its own look, ordered as it lies along a word. Every color
	 * on the way, stops and the blends between them, reads at least as well as
	 * vanilla red on a shop chip's dark stone (see {@link #MIN_CONTRAST}), and a
	 * nametag's backing is darker still, so no stop is a deep shade.
	 */
	static final Map<String, List<Integer>> PALETTES = Map.ofEntries(
			Map.entry("rainbow", RAINBOW),
			// Corrupted: one saturated red, scarlet to a hot coral.
			Map.entry("red", List.of(0xFF4050, 0xFF6470, 0xFF9C92, 0xFF6470)),
			// Blood Moon: red turning through rose to violet.
			Map.entry("red_purple", List.of(0xFF4A55, 0xE8559A, 0xB47CFF)),
			// Molten: a white-hot core through gold and orange to red tips.
			Map.entry("flame", List.of(0xFFF2A8, 0xFFC93C, 0xFF8A1F, 0xFF5A2A)),
			// Dwarven: copper coals glowing amber, no white or yellow.
			Map.entry("ember", List.of(0xE0702A, 0xF08A35, 0xFFB45A, 0xF08A35)),
			// Sun-Stained: violet sky, pink, orange, the last gold.
			Map.entry("sunset", List.of(0xC86BFA, 0xFF6B9A, 0xFF9F45, 0xFFE066)),
			// Seaskipper: saturated blue to teal and seafoam.
			Map.entry("ocean", List.of(0x4F86FF, 0x2FB0EA, 0x22D3C5, 0x9DF7E5)),
			// Underice: pale frost blues, lighter and greyer than Seaskipper.
			Map.entry("ice", List.of(0xC4F1FF, 0x86D6F7, 0x5BB4EE, 0xA9E4FB)),
			// Grootslang: acid yellow-lime to neon green, louder than Taproot.
			Map.entry("toxic", List.of(0xE4FF3A, 0x9CFF1E, 0x3CF04F)),
			// Taproot: leaf, moss and lichen, ending in bark brown.
			Map.entry("forest", List.of(0x45B05A, 0x6CBF55, 0xA8C860, 0xB58A55)),
			// Fruman: a band of gold across regal purple, like a crown.
			Map.entry("royal", List.of(0xA070FF, 0xC4A2FF, 0xF7C948, 0xC4A2FF, 0xA070FF)),
			// Dernic: cold periwinkle and violet starlight, bluer than Fruman.
			Map.entry("void", List.of(0x7C8CFF, 0x9F7BFF, 0x8C9CFF, 0xD8CCFF)),
			// Ahmsord: candy pink through orchid to cornflower, a night sky for comets.
			Map.entry("nebula", List.of(0xFF7AD0, 0xD58BFF, 0x8FA8FF)),
			// Nesaak: northern lights, mint green through cyan and violet to pink.
			Map.entry("borealis", List.of(0x4CF0A0, 0x3CD8E8, 0x9F92FF, 0xFF86D8)),
			// Thunderborn: lightning, electric blue to cyan to a yellow spark.
			Map.entry("storm", List.of(0x70A8FF, 0x5CE1FF, 0xFFF27A)),
			// Aldorei: soft rose and petal pink to peach, warmer than Blood Moon.
			Map.entry("blossom", List.of(0xFF7EB6, 0xFFA8CC, 0xFFC9A8, 0xFFA8CC)),
			// Corkian: verdigris teal through sage to brass and copper, like old gears.
			Map.entry("brass", List.of(0x45D0B8, 0x9CD890, 0xF0C050, 0xE89458)),
			// Lutho: ash greys lifting to the bone-white glow of the obelisk.
			Map.entry("ash", List.of(0xAAA6B2, 0xD4CFC6, 0xF4F0E0, 0xD4CFC6)),
			// The Eye's Gaze: a crimson rim through amber to a pale iris. Sold animated only.
			Map.entry("gaze", List.of(0xFF5A6E, 0xFFB454, 0xFFE9A8)));

	/**
	 * The least contrast (WCAG ratio) a palette color may have against {@link #CHIP},
	 * the stone behind shop chips: vanilla red (#FF5555) has 3.4 there.
	 */
	static final double MIN_CONTRAST = 3.0;
	/** The fill of a shop chip, WynnUi's darkest common text background after nametags. */
	static final int CHIP = 0x443D41;

	private static final Map<String, Integer> NAMED = Map.ofEntries(
			Map.entry("black", 0x000000), Map.entry("dark_blue", 0x0000AA), Map.entry("dark_green", 0x00AA00),
			Map.entry("dark_aqua", 0x00AAAA), Map.entry("dark_red", 0xAA0000), Map.entry("dark_purple", 0xAA00AA),
			Map.entry("gold", 0xFFAA00), Map.entry("gray", 0xAAAAAA), Map.entry("dark_gray", 0x555555),
			Map.entry("blue", 0x5555FF), Map.entry("green", 0x55FF55), Map.entry("aqua", 0x55FFFF),
			Map.entry("red", 0xFF5555), Map.entry("light_purple", 0xFF55FF), Map.entry("yellow", 0xFFFF55),
			Map.entry("white", 0xFFFFFF));

	/** Shimmer: the share of the beat the gleam takes to cross, then a rest. */
	private static final float SWEEP = 0.55f;
	/** Wave: letters per ripple. */
	private static final float WAVELENGTH = 7f;
	/** Comet: the share of the beat the head takes to cross, and the tail's length in letters. */
	private static final float COMET_SWEEP = 0.6f;
	private static final float COMET_TAIL = 4f;
	/** Aurora: the second gradient's period and the blend's, as shares of the beat (6000ms → 3700ms, 11400ms). */
	private static final float AURORA_SECOND = 0.617f;
	private static final float AURORA_BLEND = 1.9f;
	/** Charge: where in the beat filling, the flash and draining end; dim the rest. */
	private static final float CHARGE_FILL = 0.45f;
	private static final float CHARGE_FLASH = 0.6f;
	private static final float CHARGE_DRAIN = 0.8f;
	/** Ripple: letters between rings. */
	private static final float RING = 4f;
	/** Converge: where in the beat the gleams meet and the flash ends; it rests after. */
	private static final float CONVERGE_MEET = 0.4f;
	private static final float CONVERGE_FLASH = 0.55f;
	/** Decipher: the share of the beat letters take to start resolving, left to right, and how long each shows as a rune. */
	private static final float DECIPHER_SPREAD = 0.3f, RUNE_SPAN = 0.08f;
	/** Decipher: when in the beat the word starts scrambling again, from the right. */
	private static final float HIDE = 0.88f;
	/** Glitch: how long a burst lasts and how often its letters re-roll, in ms. */
	private static final int BURST_MS = 260, JOLT_MS = 65;
	private static final int GLITCH_CYAN = 0x55FFFF, GLITCH_MAGENTA = 0xFF55FF;
	/** Eclipse: the share of the beat the shadow takes to cross, then a rest. */
	private static final float CROSSING = 0.7f;
	/** Strike: how long the flash holds, and the warning flickers before it, in ms. */
	private static final int FLASH_MS = 70, WARNING_MS = 250;
	/** Heartbeat: where in the beat the two thumps fall, and how wide each is. */
	private static final float LUB = 0.08f, DUB = 0.26f, THUMP = 0.045f;
	/** Ascend: the share of the beat the climb takes, and the flash the last color lands in; it holds after. */
	private static final float ASCEND_CLIMB = 0.55f, ASCEND_FLASH = 0.07f;
	/** Reel: the share of the beat the letters take to lock, left to right, and how long each flares. */
	private static final float REEL_SPIN = 0.4f, REEL_FLARE = 0.06f;
	/** Prism: the share of the beat the flash takes to scatter to the ends, and the share it gathers over before the next. */
	private static final float PRISM_SCATTER = 0.3f, PRISM_GATHER = 0.1f;
	/** Oculus: when in the beat the lids finish opening and start closing, the share they take to shut, and the iris's glances per beat. */
	private static final float OCULUS_OPEN = 0.14f, OCULUS_CLOSE = 0.82f, OCULUS_SHUT = 0.1f;
	private static final int OCULUS_GLANCES = 4;
	/** Phase: rifts per beat, and the share of each one's turn it stays open. */
	private static final int RIFTS = 3;
	private static final float RIFT_OPEN = 0.42f;
	/** Undertow: when the tide is fully in, and where the wet end of the palette starts. */
	private static final float HIGH_TIDE = 0.35f, WET = 0.5f;
	/** Coalesce: when the last letters lock, the colors have swapped, and the word starts scattering. */
	private static final float LOCKED = 0.46f, SWAPPED = 0.56f, SCATTER = 0.9f;
	/** Kaleido: slips per beat, and the share of letters that slip each time. */
	private static final int SLIPS = 8;
	private static final float SLIP_SHARE = 0.06f;
	/** Lullaby: how far the colors rock along the word, and the strength of the glow that follows them. */
	private static final float ROCK = 0.22f, GLOW = 0.28f;
	/** Vigil: when letters start falling and the last is gone, when the word starts relighting and is lit, and how long a letter takes to fall or catch. */
	private static final float VIGIL_FALL = 0.1f, VIGIL_ALONE = 0.5f, VIGIL_RELIGHT = 0.72f, VIGIL_LIT = 0.86f, VIGIL_SNAP = 0.03f;
	/**
	 * Breach: when the titan starts rising, swings its left arm out, then its right, starts holding, and starts
	 * sinking back; and how far out from the middle its body reaches before the arms swing.
	 */
	private static final float BREACH_RISE = 0.22f, BREACH_LEFT = 0.42f, BREACH_RIGHT = 0.56f, BREACH_HOLD = 0.7f,
			BREACH_SINK = 0.88f, BREACH_BODY = 0.35f;
	/** Breach: how often a portal letter may spark, in ms, and the share that do. */
	private static final int BREACH_SPARK_MS = 140;
	private static final float BREACH_SPARKS = 0.07f;

	/** How a letter is drawn besides its color: as itself, scrambled (obfuscated), or as its Wynnic rune. */
	public enum Glyph { PLAIN, SCRAMBLED, RUNE }

	/** One letter of an effect at a moment. Most animations only color; native ones may also bold or scramble it. */
	public record Letter(int color, boolean bold, Glyph glyph) {
		static Letter of(int color) {
			return new Letter(color, false, Glyph.PLAIN);
		}
	}

	private EffectColors() {}

	/** Whether this mod knows the palette; unknown ones draw as rainbow. */
	public static boolean knowsPalette(String palette) {
		return PALETTES.containsKey(palette);
	}

	/** The first palette stop, independent of its animation phase. */
	public static int firstColor(TitleEffect effect) {
		return Ramp.of(effect).at(0);
	}

	/** The colors of a run's letters at {@code nowMs}. */
	public static int[] colors(TitleEffect effect, int length, long nowMs) {
		Letter[] letters = letters(effect, length, nowMs);
		int[] out = new int[length];
		for (int i = 0; i < length; i++) {
			out[i] = letters[i].color();
		}
		return out;
	}

	/** A run's letters at {@code nowMs}: their colors, and for native animations whether each is bold or scrambled. */
	public static Letter[] letters(TitleEffect effect, int length, long nowMs) {
		Letter[] out = new Letter[length];
		Ramp ramp = Ramp.of(effect);
		TitleAnimation animation = effect.animated() ? TitleAnimation.byId(effect.animation()) : null;
		if (effect.animated() && animation == null) {
			animation = TitleAnimation.FLOW; // added by a newer catalog
		}
		int cycle = effect.cycleMs() > 0 ? effect.cycleMs() : animation == null ? 1 : animation.defaultCycleMs;
		for (int i = 0; i < length; i++) {
			out[i] = letter(ramp, animation, cycle, i, length, nowMs);
		}
		return out;
	}

	/** A color from the rainbow, for things that cycle with it (0 to 1 is once round). */
	public static int rainbow(float t) {
		float scaled = frac(t) * HUES.length;
		int left = Math.min((int) scaled, HUES.length - 1);
		return mixRgb(HUES[left], HUES[(left + 1) % HUES.length], scaled - left);
	}

	/**
	 * The color mixed toward white just enough to read on a chip, with a little
	 * headroom over {@link #MIN_CONTRAST} so blends between neighbours pass too.
	 */
	static int readable(int color) {
		for (int step = 0; step <= 50; step++) {
			int lifted = mixRgb(color, WHITE, step / 50f);
			if (contrast(lifted, CHIP) >= MIN_CONTRAST + 0.1) {
				return lifted;
			}
		}
		return WHITE;
	}

	/**
	 * The color mixed toward black as far as it still reads on a chip, with the
	 * same headroom as {@link #readable}: the darkest shade an effect may dip to.
	 */
	static int shade(int color) {
		int best = color;
		for (int step = 1; step <= 50; step++) {
			int darker = mixRgb(color, 0x000000, step / 50f);
			if (contrast(darker, CHIP) < MIN_CONTRAST + 0.1) {
				break;
			}
			best = darker;
		}
		return best;
	}

	private static Letter letter(Ramp ramp, TitleAnimation animation, int cycle, int i, int length, long now) {
		float position = length <= 1 ? 0f : (float) i / (length - 1);
		if (animation == null) {
			return Letter.of(ramp.at(position));
		}
		float phase = (now % cycle) / (float) cycle;
		return switch (animation) {
			// The gradient scrolls along the word and round again without a seam.
			case FLOW -> Letter.of(ramp.loop(position + phase));
			// Every letter at once, out through the palette and back.
			case PULSE -> Letter.of(ramp.at(0.5f - 0.5f * (float) Math.cos(2 * Math.PI * phase)));
			case SHIMMER -> Letter.of(shimmer(ramp.at(position), i, length, phase));
			case WAVE -> Letter.of(wave(ramp, i, phase));
			case FLICKER -> Letter.of(flicker(ramp, position, i, now, cycle));
			case SPARKLE -> Letter.of(sparkle(ramp, position, i, now, cycle));
			case COMET -> Letter.of(comet(ramp.at(position), ramp, i, length, phase));
			case AURORA -> Letter.of(aurora(ramp, position, now, cycle));
			case CHARGE -> Letter.of(charge(ramp, position, i, length, phase));
			case RIPPLE -> Letter.of(ripple(ramp, i, length, phase));
			case CONVERGE -> Letter.of(converge(ramp.at(position), ramp, i, length, phase));
			case DECIPHER -> decipher(ramp, position, phase);
			case GLITCH -> glitch(ramp, position, i, now, cycle);
			case ECLIPSE -> Letter.of(eclipse(ramp, ramp.at(position), i, length, phase));
			case STRIKE -> Letter.of(strike(ramp.at(position), i, now, cycle));
			case HEARTBEAT -> Letter.of(heartbeat(ramp.at(position), phase));
			case SWELL -> swell(ramp, position, i, length, phase);
			case ASCEND -> ascend(ramp, i, length, phase);
			case REEL -> reel(ramp, position, i, length, phase);
			case PRISM -> Letter.of(prism(ramp, position, phase));
			case OCULUS -> oculus(ramp, position, i, length, phase, now / cycle);
			case PHASE -> phase(ramp, position, i, length, phase, now / Math.max(cycle / RIFTS, 1));
			case UNDERTOW -> undertow(ramp, i, length, phase);
			case COALESCE -> coalesce(ramp, position, i, phase, now / cycle);
			case KALEIDO -> kaleido(ramp, position, i, now, cycle);
			case LULLABY -> Letter.of(lullaby(ramp, position, phase));
			case VIGIL -> vigil(ramp, position, i, length, phase, now / cycle);
			case BREACH -> breach(ramp, position, i, length, phase, now);
		};
	}

	/**
	 * Annihilation leaving its portal. The first half of the colors is the portal,
	 * swirling in toward the middle and spitting sparks; the second half is the
	 * titan. It rises out of the middle letter, flings its left arm out to the end
	 * of the word and then its right, the hand bold and white-hot, looms, and sinks
	 * back from the ends in. No letter is ever scrambled, and only a swinging hand
	 * is bold, one at a time, so the word barely changes width.
	 */
	private static Letter breach(Ramp ramp, float position, int i, int length, float phase, long now) {
		int last = Math.max(ramp.stops() - 1, 1);
		float portalEnd = (ramp.stops() / 2 - 1f) / last, titanStart = (ramp.stops() / 2f) / last;
		boolean left = position <= 0.5f;
		float reach = Math.abs(position - 0.5f) * 2;
		float halfSpan = Math.max((length - 1) / 2f, 1);

		// How far from the middle the titan reaches on this side, and whether that edge is moving.
		float extent;
		boolean moving = true, arm = false;
		if (phase < BREACH_RISE) {
			extent = -1;
			moving = false;
		} else if (phase < BREACH_LEFT) {
			extent = BREACH_BODY * smooth((phase - BREACH_RISE) / (BREACH_LEFT - BREACH_RISE));
		} else if (phase < BREACH_HOLD) {
			float from = left ? BREACH_LEFT : BREACH_RIGHT, to = left ? BREACH_RIGHT : BREACH_HOLD;
			float swing = Math.clamp((phase - from) / (to - from), 0f, 1f);
			extent = BREACH_BODY + (1.05f - BREACH_BODY) * smooth(swing);
			moving = arm = swing > 0 && swing < 1;
		} else if (phase < BREACH_SINK) {
			extent = 1.05f;
			moving = false;
		} else {
			extent = 1.05f - 1.15f * smooth((phase - BREACH_SINK) / (1 - BREACH_SINK));
		}

		float inside = (extent - reach) * halfSpan; // letters inside the edge; under 0 is portal
		if (inside >= 0) {
			int body = ramp.at(titanStart + (1 - titanStart) * reach);
			if (moving && inside < 1) {
				return new Letter(mix(ramp.at(1), WHITE, 0.55f), arm, Glyph.PLAIN);
			}
			if (phase >= BREACH_HOLD && phase < BREACH_SINK) {
				float loom = (float) Math.sin(Math.PI * (phase - BREACH_HOLD) / (BREACH_SINK - BREACH_HOLD));
				return Letter.of(mix(body, WHITE, 0.25f * loom * loom));
			}
			return Letter.of(body);
		}

		float swirl = 0.5f + 0.5f * (float) Math.sin(2 * Math.PI * (1.2f * reach + 4 * phase));
		int portal = ramp.at(portalEnd * swirl);
		if (moving && inside > -1) {
			return Letter.of(mix(portal, WHITE, 0.35f)); // the portal flares around the titan
		}
		if (phase < BREACH_RISE) {
			// It stirs: the middle of the portal brightens just before it rises.
			portal = mix(portal, ramp.at(portalEnd), (1 - reach) * smooth(phase / BREACH_RISE));
		}
		if (hash01(i, now / BREACH_SPARK_MS) < BREACH_SPARKS) {
			return Letter.of(mix(ramp.at(portalEnd), WHITE, 0.45f));
		}
		return Letter.of(portal);
	}

	/**
	 * Rifts open at a new random spot a few times a beat: the letters inside
	 * scramble and the ones beside them catch the light, then the word is whole.
	 */
	private static Letter phase(Ramp ramp, float position, int i, int length, float phase, long rift) {
		int base = ramp.loop(0.5f * position + phase);
		if (frac(phase * RIFTS) > RIFT_OPEN) {
			return Letter.of(base);
		}
		float d = Math.abs(i - hash01(rift, 3) * (length - 1));
		if (d <= 1.1f) {
			return new Letter(mix(ramp.lightest(), WHITE, 0.4f), false, Glyph.SCRAMBLED);
		}
		return Letter.of(d <= 2.2f ? mix(base, WHITE, 0.45f) : base);
	}

	/**
	 * The tide comes in fast over the palette's dry first color and drains
	 * slowly, darker the deeper it runs. The letter at the waterline rides the
	 * foam, bold; only that one is, so the word barely changes width.
	 */
	private static Letter undertow(Ramp ramp, int i, int length, float phase) {
		float level = phase < HIGH_TIDE ? smooth(phase / HIGH_TIDE) : 1 - smooth((phase - HIGH_TIDE) / (1 - HIGH_TIDE));
		float depth = level * (length + 3) - 1.5f - i;
		if (Math.abs(depth) < 0.6f) {
			return new Letter(ramp.at(1f / Math.max(ramp.stops() - 1, 1)), true, Glyph.PLAIN);
		}
		if (depth < 0) {
			return Letter.of(ramp.at(0));
		}
		float swell = 0.08f * (float) Math.sin(2 * Math.PI * (phase * 3 - i / 5f));
		return Letter.of(ramp.at(Math.clamp(WET + (1 - WET) * depth / length + swell, WET - 0.05f, 1f)));
	}

	/**
	 * Letters scatter, lock in from both ends to the middle with a flash, and
	 * land with the gradient flipped, so each beat starts where the last ended.
	 */
	private static Letter coalesce(Ramp ramp, float position, int i, float phase, long beat) {
		float before = (beat & 1) == 0 ? position : 1 - position;
		float lock = 0.04f + 0.34f * (1 - Math.abs(position - 0.5f) * 2);
		if (phase < lock) {
			return new Letter(ramp.loop(position + hash01(i, (long) (phase * 50))), false, Glyph.SCRAMBLED);
		}
		if (phase < LOCKED) {
			return Letter.of(mix(ramp.at(before), WHITE, 1 - (phase - lock) / 0.05f));
		}
		int flipped = ramp.at(1 - before);
		if (phase < SWAPPED) {
			return Letter.of(mix(WHITE, flipped, (phase - LOCKED) / (SWAPPED - LOCKED)));
		}
		if (hash01(i, beat + 5) >= (phase - SCATTER) / (1 - SCATTER)) {
			return Letter.of(flipped);
		}
		return new Letter(ramp.loop(position + hash01(i, beat)), false, Glyph.SCRAMBLED);
	}

	/**
	 * Rings mirrored about the middle spin one way through a gradient drifting
	 * the other, blended round the hue wheel at a speed that never lines up with
	 * either. A letter or two slips out of reality now and then.
	 */
	private static Letter kaleido(Ramp ramp, float position, int i, long now, int cycle) {
		float distance = Math.abs(position - 0.5f) * 2;
		float rings = (now % cycle) / (float) cycle;
		long slow = Math.max(1, Math.round(cycle * AURORA_SECOND));
		long blend = Math.max(1, Math.round(cycle * AURORA_BLEND));
		float drift = (now % slow) / (float) slow;
		float k = 0.5f + 0.5f * (float) Math.sin(2 * Math.PI * ((now % blend) / (float) blend + distance));
		int color = mixHue(ramp.loop(0.9f * distance - rings), ramp.loop(0.7f * position + drift), k);
		long slip = now / Math.max(cycle / SLIPS, 1);
		return hash01(i, slip) < SLIP_SHARE ? new Letter(mix(color, WHITE, 0.3f), false, Glyph.SCRAMBLED) : Letter.of(color);
	}

	/** The gradient rocks slowly side to side like a cradle, a soft glow swaying with it. */
	private static int lullaby(Ramp ramp, float position, float phase) {
		float sway = (float) Math.sin(2 * Math.PI * phase);
		float glow = 0.5f + 0.5f * (float) Math.cos(2 * Math.PI * (position - 0.5f - 0.5f * sway));
		return mix(ramp.loop(0.6f * position + ROCK * sway), WHITE, GLOW * glow * glow);
	}

	/**
	 * The last one standing: letters break and fall dark at random, leaving one
	 * burning bold alone, which relights the word outward from where it stands.
	 * A different letter survives each beat. Only it is ever bold, so the word
	 * barely changes width.
	 */
	private static Letter vigil(Ramp ramp, float position, int i, int length, float phase, long beat) {
		int base = ramp.at(position);
		int survivor = (int) (hash01(beat, 0x1A57) * length);
		if (i == survivor) {
			if (phase >= VIGIL_LIT) {
				return Letter.of(base);
			}
			if (phase >= VIGIL_ALONE) {
				float burn = 0.5f + 0.25f * (float) Math.sin(2 * Math.PI * phase * 14);
				return new Letter(mix(ramp.lightest(), WHITE, burn), true, Glyph.PLAIN);
			}
			return Letter.of(mix(base, ramp.lightest(), (phase - VIGIL_FALL) / (VIGIL_ALONE - VIGIL_FALL)));
		}
		float falls = VIGIL_FALL + (VIGIL_ALONE - VIGIL_SNAP - VIGIL_FALL) * hash01(i, beat);
		if (phase < falls) {
			return Letter.of(base);
		}
		if (phase < falls + VIGIL_SNAP) {
			return new Letter(mix(base, WHITE, 0.5f), false, Glyph.SCRAMBLED);
		}
		float lit = VIGIL_RELIGHT + (VIGIL_LIT - VIGIL_SNAP - VIGIL_RELIGHT) * Math.abs(i - survivor) / Math.max(length - 1, 1);
		return Letter.of(phase < lit ? readable(mix(ramp.darkest(), 0x5A5A5A, 0.75f)) : mix(WHITE, base, (phase - lit) / VIGIL_SNAP));
	}

	/**
	 * A white head streaks across, trailing a bright tail of the palette that
	 * fades back into the still gradient, then rests until the next pass.
	 */
	private static int comet(int base, Ramp ramp, int i, int length, float phase) {
		float progress = phase / COMET_SWEEP;
		if (progress > 1f) {
			return base;
		}
		float head = -1f + progress * (length + COMET_TAIL + 1f);
		float behind = head - i;
		if (behind < -1f || behind > COMET_TAIL) {
			return base; // not reached yet, or the tail has passed
		}
		if (behind < 0.5f) {
			return mix(base, WHITE, 0.9f * smooth(1f - Math.abs(behind) / 1.5f));
		}
		float k = 1f - (behind - 0.5f) / (COMET_TAIL - 0.5f);
		return mix(base, mix(ramp.lightest(), WHITE, 0.35f), k * k);
	}

	/**
	 * Two looped gradients drift opposite ways at speeds that never line up,
	 * blended by a slower sine, so the curtains never move the same way twice.
	 */
	private static int aurora(Ramp ramp, float position, long now, int cycle) {
		long slow = Math.max(1, Math.round(cycle * AURORA_SECOND));
		long blend = Math.max(1, Math.round(cycle * AURORA_BLEND));
		float a = (now % cycle) / (float) cycle;
		float b = (now % slow) / (float) slow;
		float c = (now % blend) / (float) blend;
		float k = 0.5f + 0.5f * (float) Math.sin(2 * Math.PI * c);
		return mixHue(ramp.loop(position * 0.8f + a), ramp.loop(position * 0.6f - b + 0.5f), k);
	}

	/**
	 * Like mix, but round the hue wheel, so mint and pink meet through blue
	 * rather than grey; lifted if the hues between are darker than the ends.
	 */
	private static int mixHue(int a, int b, float t) {
		float[] x = Color.RGBtoHSB(a >> 16 & 0xFF, a >> 8 & 0xFF, a & 0xFF, null);
		float[] y = Color.RGBtoHSB(b >> 16 & 0xFF, b >> 8 & 0xFF, b & 0xFF, null);
		float turn = y[0] - x[0];
		turn -= Math.round(turn); // the short way round
		int mixed = Color.HSBtoRGB(frac(x[0] + turn * t), lerp(x[1], y[1], t), lerp(x[2], y[2], t)) & 0xFFFFFF;
		return readable(mixed);
	}

	/**
	 * The word fills with the palette from a dim grey, left to right behind a
	 * white tip, flashes when full, drains from the right, then rests dim.
	 */
	private static int charge(Ramp ramp, float position, int i, int length, float phase) {
		int base = ramp.at(position);
		int dim = readable(mix(ramp.darkest(), 0x5A5A5A, 0.75f));
		if (phase < CHARGE_FILL) {
			float front = phase / CHARGE_FILL * (length + 1f);
			float filled = front - i;
			int color = mix(dim, base, filled);
			return filled > 0f ? mix(color, WHITE, 0.8f * Math.max(0f, 1f - Math.abs(filled - 0.5f))) : color;
		}
		if (phase < CHARGE_FLASH) {
			float t = (phase - CHARGE_FILL) / (CHARGE_FLASH - CHARGE_FILL);
			return mix(base, WHITE, 0.7f * (float) Math.sin(Math.PI * t));
		}
		if (phase < CHARGE_DRAIN) {
			float edge = length - (phase - CHARGE_FLASH) / (CHARGE_DRAIN - CHARGE_FLASH) * (length + 1f);
			return mix(dim, base, edge - i);
		}
		return dim;
	}

	/** Rings of the palette spread out from the middle letter; crests catch the light. */
	private static int ripple(Ramp ramp, int i, int length, float phase) {
		float distance = Math.abs(i - (length - 1) / 2f);
		float s = 0.5f + 0.5f * (float) Math.sin(2 * Math.PI * (phase - distance / RING));
		int color = ramp.at(s);
		return s > 0.8f ? mix(color, WHITE, (s - 0.8f) / 0.2f * 0.3f) : color;
	}

	/** Gleams start at both ends and meet in the middle, the word flashes, then rests. */
	private static int converge(int base, Ramp ramp, int i, int length, float phase) {
		if (phase < CONVERGE_MEET) {
			float progress = phase / CONVERGE_MEET;
			float middle = (length - 1) / 2f;
			float left = -2f + progress * (middle + 2f);
			float right = length + 1f - progress * (length + 1f - middle);
			float k = Math.max(0f, 1f - Math.min(Math.abs(i - left), Math.abs(i - right)) / 1.8f);
			return mix(base, WHITE, 0.85f * smooth(k));
		}
		if (phase < CONVERGE_FLASH) {
			float t = (phase - CONVERGE_MEET) / (CONVERGE_FLASH - CONVERGE_MEET);
			return mix(base, mix(ramp.lightest(), WHITE, 0.5f), (float) Math.sin(Math.PI * t));
		}
		return base;
	}

	/** A white gleam a few letters wide crosses the word, then rests until the next beat. */
	private static int shimmer(int base, int i, int length, float phase) {
		float progress = phase / SWEEP;
		if (progress > 1f) {
			return base;
		}
		float center = -2.5f + progress * (length + 4f);
		float k = smooth(Math.max(0f, 1f - Math.abs(i - center) / 2.2f));
		return mix(base, WHITE, 0.85f * k);
	}

	/** Each letter swings through the palette a little behind the one before it; crests catch the light. */
	private static int wave(Ramp ramp, int i, float phase) {
		float s = 0.5f + 0.5f * (float) Math.sin(2 * Math.PI * (phase - i / WAVELENGTH));
		int color = ramp.at(s);
		return s > 0.85f ? mix(color, WHITE, (s - 0.85f) / 0.15f * 0.3f) : color;
	}

	/**
	 * Each letter's heat wanders at random from beat to beat, and now and then
	 * one flares bright or gutters to the palette's darkest color for a beat.
	 */
	private static int flicker(Ramp ramp, float position, int i, long now, int beat) {
		long b = now / beat;
		float t = smooth((now % beat) / (float) beat);
		float heat = lerp(hash01(i, b), hash01(i, b + 1), t);
		int color = ramp.at(0.35f * position + 0.65f * heat);
		float roll = hash01(i * 31L + 7, b);
		if (roll < 0.07f) {
			return mix(ramp.lightest(), WHITE, 0.35f);
		}
		if (roll > 0.95f) {
			return ramp.darkest(); // gutters, but never darker than the palette
		}
		return color;
	}

	/**
	 * The still gradient, whose letters each keep their own clock; in some beats
	 * a letter twinkles, flashing to near white and fading. Nothing is dimmed, so
	 * the word stays as readable as the palette.
	 */
	private static int sparkle(Ramp ramp, float position, int i, long now, int cycle) {
		int base = ramp.at(position);
		long local = now + (long) (hash01(i, 0x5EED) * cycle);
		long round = local / cycle;
		float phase = (local % cycle) / (float) cycle;
		if (hash01(i, round) >= 0.45f || phase >= 0.3f) {
			return base;
		}
		float glow = (float) Math.sin(Math.PI * phase / 0.3f);
		return mix(base, mix(ramp.lightest(), WHITE, 0.6f), glow);
	}

	/**
	 * Every letter starts scrambled, shows as its Wynnic rune, then resolves
	 * with a flash, left to right. The word holds, then scrambles again from
	 * the right.
	 */
	private static Letter decipher(Ramp ramp, float position, float phase) {
		int base = ramp.at(position);
		float rune = 0.04f + DECIPHER_SPREAD * position;
		float read = rune + RUNE_SPAN;
		float hide = HIDE + 0.08f * (1 - position);
		if (phase < rune || phase >= hide) {
			return new Letter(mix(base, ramp.darkest(), 0.5f), false, Glyph.SCRAMBLED);
		}
		if (phase < read) {
			return new Letter(ramp.lightest(), false, Glyph.RUNE);
		}
		return Letter.of(mix(base, WHITE, 1 - (phase - read) / 0.04f));
	}

	/**
	 * The still gradient, broken at the start of each beat by a burst: some
	 * letters scramble in cyan or magenta while the rest jump along the
	 * palette. One beat in four bursts harder.
	 */
	private static Letter glitch(Ramp ramp, float position, int i, long now, int beat) {
		long b = now / beat;
		long into = now % beat;
		if (into >= Math.min(BURST_MS, beat / 2)) {
			return Letter.of(ramp.at(position));
		}
		long jolt = into / JOLT_MS;
		float share = hash01(b, 0x6117) < 0.25f ? 0.55f : 0.25f;
		if (hash01(i, b * 16 + jolt) < share) {
			return new Letter(hash01(i * 7L + jolt, b) < 0.5f ? GLITCH_CYAN : GLITCH_MAGENTA, false, Glyph.SCRAMBLED);
		}
		return Letter.of(ramp.loop(position + 0.35f));
	}

	/** A shadow, as dark as still reads, crosses the word with a bright rim on both sides, then rests. */
	private static int eclipse(Ramp ramp, int base, int i, int length, float phase) {
		float progress = phase / CROSSING;
		if (progress > 1f) {
			return base;
		}
		float d = Math.abs(i - (-3f + progress * (length + 6f)));
		if (d < 1.3f) {
			return mix(base, shade(ramp.darkest()), smooth(1 - d / 1.3f));
		}
		if (d < 2.6f) {
			return mix(base, WHITE, 0.7f * smooth(1 - (d - 1.3f) / 1.3f));
		}
		return base;
	}

	/**
	 * Lightning at the start of each beat: the word flashes white and each
	 * letter cools back to the palette at its own pace. Just before the next
	 * strike, a letter or two flickers.
	 */
	private static int strike(int base, int i, long now, int beat) {
		long into = now % beat;
		if (into < FLASH_MS) {
			return WHITE;
		}
		if (into > beat - WARNING_MS && hash01(i, now / 60) < 0.2f) {
			return mix(base, WHITE, 0.5f);
		}
		float cool = (into - FLASH_MS) / (400f + 700f * hash01(i, now / beat));
		return mix(WHITE, base, smooth(Math.min(cool, 1f)));
	}

	/**
	 * Two thumps and a rest; each brightens the whole word. It never bolds: that
	 * would widen every letter at once and shake a centered nametag on each beat.
	 */
	private static int heartbeat(int base, float phase) {
		float k = Math.max(thump(phase, LUB), 0.65f * thump(phase, DUB));
		return mix(base, WHITE, 0.6f * k);
	}

	private static float thump(float phase, float at) {
		float d = (phase - at) / THUMP;
		return (float) Math.exp(-d * d);
	}

	/**
	 * The gradient flows along the word while a crest rolls across it once a
	 * beat: one letter bold and brighter, its neighbours a little lit. Only one
	 * letter is ever bold, so the word barely changes width.
	 */
	private static Letter swell(Ramp ramp, float position, int i, int length, float phase) {
		int base = ramp.loop(0.6f * position - phase);
		int d = Math.abs(i - ((int) Math.floor(phase * (length + 4)) - 2));
		if (d == 0) {
			return new Letter(mix(base, WHITE, 0.45f), true, Glyph.PLAIN);
		}
		return Letter.of(d == 1 ? mix(base, WHITE, 0.2f) : base);
	}

	/**
	 * Climbing the ranks: the word starts on its first color, and each later one
	 * wipes over it from the left behind a bold, white-hot edge. The last lands in
	 * a flash and holds, bold, until the next beat drops it back to the bottom.
	 */
	private static Letter ascend(Ramp ramp, int i, int length, float phase) {
		if (phase >= ASCEND_CLIMB) {
			return new Letter(mix(ramp.at(1), WHITE, 1 - (phase - ASCEND_CLIMB) / ASCEND_FLASH), true, Glyph.PLAIN);
		}
		int wipes = Math.max(ramp.stops() - 1, 1);
		float climb = phase / ASCEND_CLIMB * wipes;
		int wipe = (int) climb;
		// Past the edge when negative, ahead of it from 1; it enters and leaves off the word.
		float d = i + 1 - (climb - wipe) * (length + 1);
		if (d >= 1) {
			return Letter.of(ramp.at((float) wipe / wipes));
		}
		int reached = ramp.at((wipe + 1f) / wipes);
		return d > 0 ? new Letter(mix(reached, WHITE, 0.7f), true, Glyph.PLAIN) : Letter.of(mix(reached, WHITE, 0.7f * (1 + d)));
	}

	/**
	 * Like a leaderboard's reels: every letter spins, scrambled and running
	 * through the colors, then each locks in from the left with a white flare.
	 * Once the word has settled, one gleam crosses it before the next spin.
	 */
	private static Letter reel(Ramp ramp, float position, int i, int length, float phase) {
		float lock = REEL_SPIN * (i + 1) / length;
		if (phase < lock) {
			return new Letter(ramp.loop(position + 5 * phase), false, Glyph.SCRAMBLED);
		}
		int base = ramp.at(position);
		float flare = (phase - lock) / REEL_FLARE;
		return Letter.of(flare < 1 ? mix(base, WHITE, 1 - flare) : shimmer(base, i, length, frac(phase - REEL_SPIN - REEL_FLARE)));
	}

	/** The word gathers to white and flashes, then the light scatters from the middle into its colors, which drift. */
	private static int prism(Ramp ramp, float position, float phase) {
		float scatter = PRISM_SCATTER * (0.5f + Math.abs(position - 0.5f));
		float blaze = Math.max(1 - phase / scatter, (phase - 1 + PRISM_GATHER) / PRISM_GATHER);
		return mix(ramp.loop(0.5f * position + phase), WHITE, blaze);
	}

	/**
	 * An eye: scrambled lids open from the middle behind a bright edge, and a bold
	 * iris glances somewhere new each beat before they shut. Only the iris is ever
	 * bold, so the word barely changes width.
	 */
	private static Letter oculus(Ramp ramp, float position, int i, int length, float phase, long beat) {
		int base = ramp.at(position);
		float open = phase < OCULUS_OPEN ? phase / OCULUS_OPEN : 1 - (phase - OCULUS_CLOSE) / OCULUS_SHUT;
		open = Math.min(open, 1f);
		float distance = Math.abs(position - 0.5f) * 2;
		if (distance > open + 0.02f) {
			return new Letter(shade(ramp.darkest()), false, Glyph.SCRAMBLED);
		}
		if (open < 1f && distance > open - 0.15f) {
			return Letter.of(mix(base, WHITE, 0.8f));
		}
		float look = (phase - OCULUS_OPEN) / (OCULUS_CLOSE - OCULUS_OPEN) * OCULUS_GLANCES;
		int glance = Math.clamp((long) Math.floor(look), 0, OCULUS_GLANCES - 1);
		float from = hash01(beat, glance) * (length - 1), to = hash01(beat, glance + 1) * (length - 1);
		int d = Math.abs(i - Math.round(lerp(from, to, smooth(Math.clamp((look - glance) * 3, 0f, 1f)))));
		if (d == 0) {
			return new Letter(mix(base, WHITE, 0.8f), true, Glyph.PLAIN);
		}
		return Letter.of(d == 1 ? mix(base, WHITE, 0.25f) : base);
	}

	/** Colors along 0 to 1, from a palette, explicit colors, or the hue wheel for plain rainbow. */
	private record Ramp(List<Integer> colors) {
		static Ramp of(TitleEffect effect) {
			if (!effect.colors().isEmpty()) {
				return new Ramp(effect.colors().stream().map(EffectColors::colorValue).toList());
			}
			if ("rainbow".equals(effect.type()) && effect.palette() == null) {
				return new Ramp(null);
			}
			return new Ramp(PALETTES.getOrDefault(effect.palette(), RAINBOW));
		}

		int at(float t) {
			if (colors == null) {
				return rainbow(Math.clamp(t, 0f, 1f));
			}
			return gradient(colors, Math.clamp(t, 0f, 1f));
		}

		/** Like at, but the last color runs back into the first, so it can go round forever. */
		int loop(float t) {
			t = frac(t);
			if (colors == null) {
				return rainbow(t);
			}
			int n = colors.size();
			float scaled = t * n;
			int left = Math.min((int) scaled, n - 1);
			return mixRgb(colors.get(left), colors.get((left + 1) % n), scaled - left);
		}

		/** How many colors it has; the hue wheel counts as three. */
		int stops() {
			return colors == null ? 3 : colors.size();
		}

		int lightest() {
			return colors == null ? WHITE : extreme(true);
		}

		int darkest() {
			return colors == null ? rainbow(0f) : extreme(false);
		}

		private int extreme(boolean light) {
			int best = colors.get(0);
			for (int color : colors) {
				if (light ? luma(color) > luma(best) : luma(color) < luma(best)) {
					best = color;
				}
			}
			return best;
		}
	}

	private static int gradient(List<Integer> colors, float position) {
		if (colors.size() == 1) {
			return colors.get(0);
		}
		float scaled = position * (colors.size() - 1);
		int left = Math.min((int) scaled, colors.size() - 2);
		return mixRgb(colors.get(left), colors.get(left + 1), scaled - left);
	}

	/** {@code a} moved {@code t} of the way to {@code b}. */
	static int mix(int a, int b, float t) {
		return mixRgb(a, b, Math.clamp(t, 0f, 1f));
	}

	private static int mixRgb(int a, int b, float t) {
		return channel(a >> 16, b >> 16, t) << 16 | channel(a >> 8, b >> 8, t) << 8 | channel(a, b, t);
	}

	private static int channel(int a, int b, float t) {
		return Math.round(lerp(a & 0xFF, b & 0xFF, t));
	}

	static float luma(int color) {
		return 0.2126f * (color >> 16 & 0xFF) + 0.7152f * (color >> 8 & 0xFF) + 0.0722f * (color & 0xFF);
	}

	/** The WCAG contrast ratio between two colors, from 1 (same) to 21 (black on white). */
	static double contrast(int a, int b) {
		double la = luminance(a), lb = luminance(b);
		return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
	}

	private static double luminance(int color) {
		return 0.2126 * linear(color >> 16 & 0xFF) + 0.7152 * linear(color >> 8 & 0xFF) + 0.0722 * linear(color & 0xFF);
	}

	private static double linear(int channel) {
		double c = channel / 255.0;
		return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
	}

	private static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}

	private static float smooth(float t) {
		return t * t * (3 - 2 * t);
	}

	private static float frac(float t) {
		return t - (float) Math.floor(t);
	}

	/** A fixed pseudo-random number in [0, 1) for a pair of values, the same on every client. */
	private static float hash01(long a, long b) {
		long h = a * 0x9E3779B97F4A7C15L + b * 0xC2B2AE3D27D4EB4FL;
		h ^= h >>> 33;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		h *= 0xC4CEB9FE1A85EC53L;
		h ^= h >>> 33;
		return (h >>> 40) / (float) (1L << 24);
	}

	/** A Minecraft color name or #rrggbb; anything else is white. */
	public static int colorValue(String color) {
		if (color == null) {
			return WHITE;
		}
		Integer named = NAMED.get(color.toLowerCase(java.util.Locale.ROOT));
		if (named != null) {
			return named;
		}
		if (color.length() == 7 && color.charAt(0) == '#') {
			try {
				return Integer.parseInt(color.substring(1), 16);
			} catch (NumberFormatException e) {
				return WHITE;
			}
		}
		return WHITE;
	}
}
