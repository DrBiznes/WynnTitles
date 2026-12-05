package wynntitles.titles;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import wynntitles.catalog.Catalog.Achievement;
import wynntitles.catalog.Catalog.ShopItem;

class EffectColorsTest {
	private static final String WORD = "Sentinel";
	private static final long T0 = 1_700_000_000_000L;

	private static TitleEffect animated(String palette, TitleAnimation animation) {
		return new TitleEffect("gradient", null, palette, true, 0, animation.id);
	}

	@Test
	void staticGradientRunsAcrossThePalette() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#000000", "white"), null, false, 0, null);
		int[] colors = EffectColors.colors(effect, 3, T0);
		assertArrayEquals(new int[] {0x000000, 0x808080, 0xFFFFFF}, colors);
		// Not animated, so time does not matter.
		assertArrayEquals(colors, EffectColors.colors(effect, 3, T0 + 1234));
	}

	@Test
	void everyAnimationMovesAndIsTheSameEverywhereAtOneMoment() {
		for (TitleAnimation animation : TitleAnimation.values()) {
			TitleEffect effect = animated("ocean", animation);
			Set<String> frames = new HashSet<>();
			for (int ms = 0; ms < 3000; ms += 37) {
				frames.add(Arrays.toString(EffectColors.colors(effect, WORD.length(), T0 + ms)));
			}
			assertTrue(frames.size() > 5, animation + " should move, got " + frames.size() + " frames");
			assertArrayEquals(EffectColors.colors(effect, WORD.length(), T0 + 500),
					EffectColors.colors(effect, WORD.length(), T0 + 500), animation + " should not be random per call");
		}
	}

	@Test
	void pulseColorsTheWholeWordAtOnce() {
		for (int ms = 0; ms < 2400; ms += 150) {
			int[] colors = EffectColors.colors(animated("red", TitleAnimation.PULSE), WORD.length(), T0 + ms);
			assertEquals(1, Arrays.stream(colors).distinct().count());
		}
	}

	@Test
	void flowGoesRoundWithoutASeam() {
		TitleEffect effect = animated("sunset", TitleAnimation.FLOW);
		long start = T0 - T0 % 5000;
		assertArrayEquals(EffectColors.colors(effect, WORD.length(), start),
				EffectColors.colors(effect, WORD.length(), start + 5000));
		// Neighbouring letters stay close: no jump from the last color to the first.
		for (int ms = 0; ms < 5000; ms += 250) {
			int[] colors = EffectColors.colors(effect, 30, start + ms);
			for (int i = 1; i < colors.length; i++) {
				assertTrue(distance(colors[i - 1], colors[i]) < 90, "seam at " + ms + "ms letter " + i);
			}
		}
	}

	@Test
	void shimmerRestsBetweenGleams() {
		TitleEffect effect = animated("ice", TitleAnimation.SHIMMER);
		long start = T0 - T0 % 2600;
		int[] resting = EffectColors.colors(effect, WORD.length(), start + 2500);
		int[] still = EffectColors.colors(new TitleEffect("gradient", null, "ice", false, 0, null), WORD.length(), start);
		assertArrayEquals(still, resting);
		assertFalse(Arrays.equals(still, EffectColors.colors(effect, WORD.length(), start + 700)));
	}

	@Test
	void cometAndConvergeRestAtTheStillGradient() {
		int[] still = EffectColors.colors(new TitleEffect("gradient", null, "nebula", false, 0, null), WORD.length(), T0);
		for (TitleAnimation animation : List.of(TitleAnimation.COMET, TitleAnimation.CONVERGE)) {
			int beat = animation.defaultCycleMs;
			long start = T0 - T0 % beat;
			TitleEffect effect = animated("nebula", animation);
			assertArrayEquals(still, EffectColors.colors(effect, WORD.length(), start + beat - 50), animation + " should rest");
			assertFalse(Arrays.equals(still, EffectColors.colors(effect, WORD.length(), start + beat / 5)), animation + " should move");
		}
		// Comet: the head is lightest, and letters it has not reached keep their color.
		long start = T0 - T0 % 3200;
		int[] mid = EffectColors.colors(animated("nebula", TitleAnimation.COMET), WORD.length(), start + 900);
		assertEquals(still[WORD.length() - 1], mid[WORD.length() - 1]);
	}

	@Test
	void chargeFillsFromTheLeftAndRestsDim() {
		TitleEffect effect = animated("storm", TitleAnimation.CHARGE);
		long start = T0 - T0 % 3000;
		int[] resting = EffectColors.colors(effect, WORD.length(), start + 2900);
		assertEquals(1, Arrays.stream(resting).distinct().count());
		int dim = resting[0];
		int[] half = EffectColors.colors(effect, WORD.length(), start + 700);
		assertNotEquals(dim, half[0]);
		assertEquals(dim, half[WORD.length() - 1]);
	}

	@Test
	void rippleSpreadsEvenlyFromTheMiddle() {
		TitleEffect effect = animated("blossom", TitleAnimation.RIPPLE);
		for (int ms = 0; ms < 2000; ms += 130) {
			int[] colors = EffectColors.colors(effect, 9, T0 + ms);
			for (int i = 0; i < 4; i++) {
				assertEquals(colors[i], colors[8 - i], "letter " + i + " at " + ms + "ms");
			}
		}
	}

	@Test
	void auroraDoesNotRepeatEachBeat() {
		TitleEffect effect = animated("borealis", TitleAnimation.AURORA);
		assertFalse(Arrays.equals(EffectColors.colors(effect, WORD.length(), T0),
				EffectColors.colors(effect, WORD.length(), T0 + 6000)));
	}

	@Test
	void plainRainbowAndUnknownAnimationsStillDraw() {
		int[] rainbow = EffectColors.colors(new TitleEffect("rainbow", null, null, true, 0, null), WORD.length(), T0);
		assertEquals(WORD.length(), rainbow.length);
		// A newer catalog's animation flows rather than breaking.
		assertArrayEquals(EffectColors.colors(animated("ocean", TitleAnimation.FLOW), 5, T0),
				EffectColors.colors(new TitleEffect("gradient", null, "ocean", true, 0, "spin"), 5, T0));
	}

	/**
	 * The real shop: this mod knows every item, no two animated looks match, and
	 * every color any item can show, in any frame, reads against a shop chip's
	 * stone as well as vanilla red does. Nametag backings are darker, so they pass too.
	 */
	@Test
	void shopItemsAreReadableAndDistinct() throws Exception {
		ShopItem[] shop = new Gson().fromJson(Files.readString(Path.of("../server/catalog/shop.json")), ShopItem[].class);
		Set<String> looks = new HashSet<>();
		for (ShopItem item : shop) {
			assertTrue(item.supported(), item.id() + " should be supported");
			TitleEffect effect = switch (item.kind()) {
				case ShopItem.PALETTE -> new TitleEffect("gradient", null, item.palette(), false, 0, null);
				case ShopItem.ANIMATED_PALETTE -> new TitleEffect("gradient", null, item.palette(), true, 0, item.animation());
				case ShopItem.RAINBOW -> new TitleEffect("rainbow", null, null, true, 0, null);
				default -> null;
			};
			if (effect == null) {
				continue;
			}
			if (ShopItem.ANIMATED_PALETTE.equals(item.kind())) {
				assertNotEquals(null, item.motion(), item.id());
				assertTrue(looks.add(item.palette() + "/" + item.animation()), item.id() + " repeats a look");
				// Flow wraps the last stop into the first, so check that blend as well.
				TitleEffect flow = new TitleEffect("gradient", null, item.palette(), true, 5000, null);
				for (int ms = 0; ms < 5000; ms += 50) {
					assertReadable(item.id() + " flowing", EffectColors.colors(flow, 40, T0 + ms));
				}
			}
			for (int ms = 0; ms < 6000; ms += 23) {
				assertReadable(item.id() + " at " + ms + "ms", EffectColors.colors(effect, 12, T0 + ms));
			}
			assertReadable(item.id() + " long", EffectColors.colors(effect, 40, T0));
		}
		assertEquals(18, looks.size());
	}

	/** Every native effect, in every frame, reads as well as the shop's do. */
	@Test
	void nativeStylesAreReadable() throws Exception {
		Achievement[] achievements = new Gson().fromJson(
				Files.readString(Path.of("../server/catalog/achievements.json")), Achievement[].class);
		int effects = 0;
		for (Achievement achievement : achievements) {
			for (TitleWord word : new TitleWord[] {achievement.rewards().prefix(), achievement.rewards().suffix()}) {
				if (word == null) {
					continue;
				}
				for (TitleRun run : word.runs()) {
					if (run.effect() == null) {
						continue;
					}
					effects++;
					String what = achievement.id() + " " + run.text();
					for (int ms = 0; ms < 10_000; ms += 23) {
						assertReadable(what + " at " + ms + "ms", EffectColors.colors(run.effect(), run.text().length(), T0 + ms));
					}
					assertReadable(what + " long", EffectColors.colors(run.effect(), 40, T0));
				}
			}
		}
		assertTrue(effects > 30, "only " + effects + " native effects");
	}

	@Test
	void decipherScramblesThenReadsLeftToRight() {
		TitleEffect effect = animated("royal", TitleAnimation.DECIPHER);
		int beat = TitleAnimation.DECIPHER.defaultCycleMs;
		long start = T0 - T0 % beat;
		assertTrue(Arrays.stream(EffectColors.letters(effect, WORD.length(), start))
				.allMatch(l -> l.glyph() == EffectColors.Glyph.SCRAMBLED));
		// Partway in, the first letters read, one shows as a rune and the rest are still scrambled.
		List<EffectColors.Glyph> glyphs = Arrays.stream(EffectColors.letters(effect, WORD.length(), start + beat / 5))
				.map(EffectColors.Letter::glyph).toList();
		assertEquals(EffectColors.Glyph.PLAIN, glyphs.get(0));
		assertTrue(glyphs.contains(EffectColors.Glyph.RUNE), glyphs.toString());
		assertEquals(EffectColors.Glyph.SCRAMBLED, glyphs.get(WORD.length() - 1));
		assertTrue(Arrays.stream(EffectColors.letters(effect, WORD.length(), start + beat * 3 / 4))
				.allMatch(l -> l.glyph() == EffectColors.Glyph.PLAIN));
	}

	@Test
	void glitchIsMostlyStill() {
		TitleEffect effect = animated("void", TitleAnimation.GLITCH);
		int[] still = EffectColors.colors(new TitleEffect("gradient", null, "void", false, 0, null), WORD.length(), T0);
		int plain = 0, frames = 0;
		for (int ms = 0; ms < 19_000; ms += 31, frames++) {
			if (Arrays.equals(still, EffectColors.colors(effect, WORD.length(), T0 + ms))) {
				plain++;
			}
		}
		assertTrue(plain > frames * 0.8, plain + " of " + frames + " frames still");
	}

	@Test
	void heartbeatBrightensOnTheBeatWithoutBolding() {
		TitleEffect heart = animated("red", TitleAnimation.HEARTBEAT);
		int beat = TitleAnimation.HEARTBEAT.defaultCycleMs;
		long start = T0 - T0 % beat;
		for (int ms = 0; ms < beat; ms += 10) {
			assertTrue(Arrays.stream(EffectColors.letters(heart, WORD.length(), start + ms)).noneMatch(EffectColors.Letter::bold));
		}
		int[] thump = EffectColors.colors(heart, WORD.length(), start + beat * 8 / 100);
		int[] rest = EffectColors.colors(heart, WORD.length(), start + beat / 2);
		assertTrue(EffectColors.luma(thump[0]) > EffectColors.luma(rest[0]));
	}

	@Test
	void swellBoldsOneLetterAtMost() {
		TitleEffect swell = animated("sunset", TitleAnimation.SWELL);
		for (int ms = 0; ms < 2600; ms += 50) {
			long bold = Arrays.stream(EffectColors.letters(swell, WORD.length(), T0 + ms)).filter(EffectColors.Letter::bold).count();
			assertTrue(bold <= 1, bold + " letters bold at " + ms + "ms");
		}
	}

	@Test
	void ascendClimbsItsColorsThenHoldsBold() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#D98A4E", "#D0DAE6", "#FFD23C"), null, true, 0, TitleAnimation.ASCEND.id);
		int beat = TitleAnimation.ASCEND.defaultCycleMs;
		long start = T0 - T0 % beat;
		for (EffectColors.Letter letter : EffectColors.letters(effect, WORD.length(), start)) {
			assertEquals(EffectColors.Letter.of(0xD98A4E), letter);
		}
		// Most of the way through the first wipe, the second color has reached all but the end.
		EffectColors.Letter[] climbing = EffectColors.letters(effect, WORD.length(), start + beat / 5);
		assertEquals(0xD0DAE6, climbing[0].color());
		assertEquals(0xD98A4E, climbing[WORD.length() - 1].color());
		for (EffectColors.Letter letter : EffectColors.letters(effect, WORD.length(), start + beat * 9 / 10)) {
			assertEquals(new EffectColors.Letter(0xFFD23C, true, EffectColors.Glyph.PLAIN), letter);
		}
	}

	@Test
	void reelLocksLeftToRightThenSettles() {
		TitleEffect effect = animated("flame", TitleAnimation.REEL);
		int beat = TitleAnimation.REEL.defaultCycleMs;
		long start = T0 - T0 % beat;
		assertTrue(Arrays.stream(EffectColors.letters(effect, WORD.length(), start))
				.allMatch(l -> l.glyph() == EffectColors.Glyph.SCRAMBLED));
		EffectColors.Letter[] locking = EffectColors.letters(effect, WORD.length(), start + beat / 5);
		assertEquals(EffectColors.Glyph.PLAIN, locking[0].glyph());
		assertEquals(EffectColors.Glyph.SCRAMBLED, locking[WORD.length() - 1].glyph());
		int[] still = EffectColors.colors(new TitleEffect("gradient", null, "flame", false, 0, null), WORD.length(), start);
		assertArrayEquals(still, EffectColors.colors(effect, WORD.length(), start + beat * 47 / 100));
	}

	@Test
	void prismFlashesWhiteThenScattersFromTheMiddle() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#DFF6FF", "#C0C8FF", "#F4C4FF", "#FFD0E0", "#C0FFE8"), null, true, 0, TitleAnimation.PRISM.id);
		int beat = TitleAnimation.PRISM.defaultCycleMs;
		long start = T0 - T0 % beat;
		assertEquals(1, Arrays.stream(EffectColors.colors(effect, 9, start)).distinct().count());
		int[] scattering = EffectColors.colors(effect, 9, start + beat * 20 / 100);
		assertNotEquals(0xFFFFFF, scattering[4]);
		assertTrue(EffectColors.luma(scattering[0]) > EffectColors.luma(scattering[4]), "the ends should still be brighter");
	}

	private static long scrambled(EffectColors.Letter[] letters) {
		return Arrays.stream(letters).filter(l -> l.glyph() == EffectColors.Glyph.SCRAMBLED).count();
	}

	@Test
	void phaseOpensARiftThenTheWordIsWhole() {
		TitleEffect effect = animated("ice", TitleAnimation.PHASE);
		int beat = TitleAnimation.PHASE.defaultCycleMs;
		long start = T0 - T0 % beat;
		assertTrue(scrambled(EffectColors.letters(effect, 12, start + 10)) > 0, "the rift should be open");
		assertEquals(0, scrambled(EffectColors.letters(effect, 12, start + beat / 4)));
	}

	@Test
	void undertowComesInFastAndCarriesOneBoldLetter() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#F0E2B6", "#E6FFF4", "#6FE8D0", "#38B6E8", "#5A97F2"), null, true, 0, TitleAnimation.UNDERTOW.id);
		int beat = TitleAnimation.UNDERTOW.defaultCycleMs;
		long start = T0 - T0 % beat;
		int dry = 0xF0E2B6;
		assertEquals(dry, EffectColors.colors(effect, 9, start)[8]);
		int[] high = EffectColors.colors(effect, 9, start + beat * 35 / 100);
		assertTrue(Arrays.stream(high).noneMatch(c -> c == dry), "high tide should cover the word");
		for (int ms = 0; ms < beat; ms += 41) {
			assertTrue(Arrays.stream(EffectColors.letters(effect, 9, start + ms)).filter(EffectColors.Letter::bold).count() <= 2);
		}
	}

	@Test
	void coalesceLocksFromTheEndsAndFlipsItsColors() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#FF6FB0", "#A78BFF", "#6FE3FF"), null, true, 0, TitleAnimation.COALESCE.id);
		int beat = TitleAnimation.COALESCE.defaultCycleMs;
		long even = (T0 / beat + (T0 / beat & 1)) * beat;
		EffectColors.Letter[] locking = EffectColors.letters(effect, 9, even + beat / 5);
		assertEquals(EffectColors.Glyph.PLAIN, locking[0].glyph());
		assertEquals(EffectColors.Glyph.SCRAMBLED, locking[4].glyph());
		int[] settled = EffectColors.colors(effect, 9, even + beat * 70 / 100);
		assertEquals(0x6FE3FF, settled[0]);
		assertEquals(0xFF6FB0, settled[8]);
		assertEquals(0xFF6FB0, EffectColors.colors(effect, 9, even + beat + beat * 70 / 100)[0]);
	}

	@Test
	void kaleidoMirrorsItsRingsAndKeepsTheWordReadable() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#FF5FD2", "#FF9A3D", "#FFF04D", "#5CFF8F", "#4DE8FF", "#B57CFF"), null, true, 0, TitleAnimation.KALEIDO.id);
		int slips = 0, frames = 0, length = 5;
		for (int ms = 0; ms < 42_000; ms += 29, frames++) {
			slips += (int) scrambled(EffectColors.letters(effect, length, T0 + ms));
		}
		assertTrue(slips > 0, "letters should slip now and then");
		assertTrue(slips < frames * length * 0.12, "most letters should stay readable, got " + slips);
	}

	@Test
	void lullabyOnlyChangesColor() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#FFB0A8", "#FFD3A1", "#E8C3FF", "#BFE3A0"), null, true, 0, TitleAnimation.LULLABY.id);
		int beat = TitleAnimation.LULLABY.defaultCycleMs;
		for (int ms = 0; ms < beat; ms += 53) {
			assertTrue(Arrays.stream(EffectColors.letters(effect, 9, T0 + ms))
					.allMatch(l -> !l.bold() && l.glyph() == EffectColors.Glyph.PLAIN));
		}
		assertArrayEquals(EffectColors.colors(effect, 9, T0), EffectColors.colors(effect, 9, T0 + beat));
	}

	@Test
	void vigilLeavesOneLetterBurningThenRelightsTheWord() {
		List<String> colors = List.of("#F2E6CF", "#FFC86B", "#FF9548", "#EE6A3C");
		TitleEffect effect = new TitleEffect("gradient", colors, null, true, 0, TitleAnimation.VIGIL.id);
		int[] still = EffectColors.colors(new TitleEffect("gradient", colors, null, false, 0, null), WORD.length(), T0);
		int beat = TitleAnimation.VIGIL.defaultCycleMs;
		long start = T0 - T0 % beat;
		Set<Integer> survivors = new HashSet<>();
		for (int round = 0; round < 12; round++, start += beat) {
			assertArrayEquals(still, EffectColors.colors(effect, WORD.length(), start + beat / 20));
			EffectColors.Letter[] alone = EffectColors.letters(effect, WORD.length(), start + beat * 6 / 10);
			assertEquals(1, Arrays.stream(alone).filter(EffectColors.Letter::bold).count(), "one letter burns");
			survivors.add(Arrays.asList(alone).indexOf(Arrays.stream(alone).filter(EffectColors.Letter::bold).findFirst().orElseThrow()));
			assertEquals(2, Arrays.stream(alone).mapToInt(EffectColors.Letter::color).distinct().count(), "the rest are dark");
			assertArrayEquals(still, EffectColors.colors(effect, WORD.length(), start + beat * 95 / 100));
			for (int ms = 0; ms < beat; ms += 41) {
				assertTrue(Arrays.stream(EffectColors.letters(effect, WORD.length(), start + ms)).filter(EffectColors.Letter::bold).count() <= 1);
			}
		}
		assertTrue(survivors.size() > 1, "a different letter should survive");
		assertEquals(1, EffectColors.colors(effect, 1, T0).length);
	}

	@Test
	void breachRisesFromTheMiddleThenFlingsOutEachArm() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#B57BFF", "#E2B8FF", "#FF5A4E", "#FF9A66"), null, true, 0,
				TitleAnimation.BREACH.id);
		String word = "Annihilator";
		int n = word.length(), mid = n / 2;
		int beat = TitleAnimation.BREACH.defaultCycleMs;
		long start = T0 - T0 % beat;
		for (int round = 0; round < 3; round++, start += beat) {
			long at = start;
			java.util.function.IntFunction<EffectColors.Letter[]> frame = pct -> EffectColors.letters(effect, n, at + (long) beat * pct / 100);
			assertTrue(Arrays.stream(frame.apply(10)).noneMatch(EffectColorsTest::red), "only the portal at first");
			EffectColors.Letter[] risen = frame.apply(41);
			assertTrue(red(risen[mid]), "risen from the middle");
			assertFalse(red(risen[0]) || red(risen[n - 1]), "arms still in the portal");
			EffectColors.Letter[] leftOut = frame.apply(57);
			assertTrue(red(leftOut[0]), "left arm out");
			assertFalse(red(leftOut[n - 1]), "right arm not yet");
			assertTrue(Arrays.stream(frame.apply(80)).allMatch(EffectColorsTest::red), "fully out");
			assertTrue(Arrays.stream(frame.apply(99)).noneMatch(EffectColorsTest::red), "sunk back into the portal");
			int boldFrames = 0;
			for (int pct = 0; pct < 100; pct++) {
				assertTrue(Arrays.stream(frame.apply(pct)).allMatch(l -> l.glyph() == EffectColors.Glyph.PLAIN), "never scrambled");
				long bold = Arrays.stream(frame.apply(pct)).filter(EffectColors.Letter::bold).count();
				assertTrue(bold <= 1, "one hand at a time at " + pct + "%");
				boldFrames += bold > 0 ? 1 : 0;
			}
			assertTrue(boldFrames > 0, "the hands should swing bold");
		}
		assertEquals(1, EffectColors.colors(effect, 1, T0).length);
	}

	/** Annie's reds and the white-hot hand lean red; the portal's purples and sparks lean blue. */
	private static boolean red(EffectColors.Letter letter) {
		return (letter.color() >> 16 & 0xFF) > (letter.color() & 0xFF);
	}

	@Test
	void oculusOpensFromTheMiddleGlancesThenShuts() {
		TitleEffect effect = new TitleEffect("gradient", List.of("#C9A2FF", "#E8D0FF", "#7CE8E0"), null, true, 0, TitleAnimation.OCULUS.id);
		int beat = TitleAnimation.OCULUS.defaultCycleMs;
		long start = T0 - T0 % beat;
		EffectColors.Letter[] opening = EffectColors.letters(effect, 9, start + beat / 20);
		assertEquals(EffectColors.Glyph.SCRAMBLED, opening[0].glyph());
		assertEquals(EffectColors.Glyph.PLAIN, opening[4].glyph());
		Set<Integer> irises = new HashSet<>();
		for (int ms = beat * 20 / 100; ms < beat * 80 / 100; ms += 50) {
			EffectColors.Letter[] letters = EffectColors.letters(effect, 9, start + ms);
			assertTrue(Arrays.stream(letters).allMatch(l -> l.glyph() == EffectColors.Glyph.PLAIN));
			assertEquals(1, Arrays.stream(letters).filter(EffectColors.Letter::bold).count(), "one bold iris");
			irises.add(Arrays.asList(letters).indexOf(Arrays.stream(letters).filter(EffectColors.Letter::bold).findFirst().orElseThrow()));
		}
		assertTrue(irises.size() > 1, "the iris should move");
		assertTrue(Arrays.stream(EffectColors.letters(effect, 9, start + beat * 95 / 100))
				.allMatch(l -> l.glyph() == EffectColors.Glyph.SCRAMBLED && !l.bold()));
	}

	@Test
	void heldStillEveryLetterIsPlain() {
		for (TitleAnimation animation : TitleAnimation.values()) {
			for (EffectColors.Letter letter : EffectColors.letters(animated("ice", animation).still(), WORD.length(), T0)) {
				assertEquals(EffectColors.Letter.of(letter.color()), letter, animation.id);
			}
		}
	}

	@Test
	void rainbowIsLiftedOnlyWhereItIsDark() {
		for (int i = 0; i < 100; i++) {
			assertTrue(EffectColors.contrast(EffectColors.rainbow(i / 100f), EffectColors.CHIP) >= EffectColors.MIN_CONTRAST);
		}
		// Yellow already reads, so it keeps its color; pure blue is lifted, but stays blue.
		assertEquals(0xFFFF55, EffectColors.readable(0xFFFF55));
		int blue = EffectColors.readable(0x0000FF);
		assertTrue((blue & 0xFF) == 0xFF && (blue >> 16 & 0xFF) < 0xC0, Integer.toHexString(blue));
	}

	private static void assertReadable(String what, int[] colors) {
		for (int color : colors) {
			double contrast = EffectColors.contrast(color, EffectColors.CHIP);
			assertTrue(contrast >= EffectColors.MIN_CONTRAST, String.format(
					"%s shows #%06x, contrast %.2f on a chip; needs %.1f", what, color, contrast, EffectColors.MIN_CONTRAST));
		}
	}

	private static double distance(int a, int b) {
		int dr = (a >> 16 & 0xFF) - (b >> 16 & 0xFF), dg = (a >> 8 & 0xFF) - (b >> 8 & 0xFF), db = (a & 0xFF) - (b & 0xFF);
		return Math.sqrt(dr * dr + dg * dg + db * db);
	}
}
