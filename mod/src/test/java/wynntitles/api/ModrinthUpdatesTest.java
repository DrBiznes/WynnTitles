package wynntitles.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModrinthUpdatesTest {
	private static String versions(String... entries) {
		return "[" + String.join(",", entries) + "]";
	}

	private static String version(String number, String type) {
		return "{\"version_number\":\"" + number + "\",\"version_type\":\"" + type + "\"}";
	}

	@Test
	void comparesPartsAsNumbers() {
		assertTrue(ModrinthUpdates.compare("0.10.0", "0.9.9") > 0);
		assertTrue(ModrinthUpdates.compare("0.22.0", "0.21.4") > 0);
		assertEquals(0, ModrinthUpdates.compare("1.0", "1.0.0"));
	}

	@Test
	void findsTheNewestReleaseWhateverTheOrder() {
		String body = versions(version("0.21.3", "release"), version("0.22.1", "release"), version("0.22.0", "release"));
		assertEquals("0.22.1", ModrinthUpdates.newerRelease("0.21.3", body));
	}

	@Test
	void ignoresBetasAndAlphas() {
		String body = versions(version("0.23.0", "beta"), version("0.22.0", "alpha"), version("0.21.3", "release"));
		assertNull(ModrinthUpdates.newerRelease("0.21.3", body));
	}

	@Test
	void nothingWhenAlreadyLatestOrAhead() {
		String body = versions(version("0.21.3", "release"));
		assertNull(ModrinthUpdates.newerRelease("0.21.3", body));
		// An unreleased build is ahead of everything on Modrinth.
		assertNull(ModrinthUpdates.newerRelease("0.22.0", body));
		assertNull(ModrinthUpdates.newerRelease("0.21.3", "[]"));
	}

	@Test
	void toleratesTagStyleNumbersAndBuildSuffixes() {
		String body = versions(version("v0.22.0+1.21.11", "release"));
		assertEquals("0.22.0", ModrinthUpdates.newerRelease("v0.21.3", body));
	}
}
