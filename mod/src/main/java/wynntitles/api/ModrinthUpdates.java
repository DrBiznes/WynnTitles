package wynntitles.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Asks Modrinth for the newest WynnTitles release, whatever Minecraft version it is built
 * for: the mod follows Wynntils onto each new Minecraft, so players want to move with it.
 * Modrinth answers 404 while the project is unlisted or in review, which counts as no update.
 */
public final class ModrinthUpdates {
	public static final String PROJECT_ID = "iOBrPdQc";
	private static final String VERSIONS = "https://api.modrinth.com/v2/project/" + PROJECT_ID + "/version";
	private static final Duration TIMEOUT = Duration.ofSeconds(10);

	private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
	private final String modVersion;

	public ModrinthUpdates(String modVersion) {
		this.modVersion = modVersion;
	}

	/** The newest release above this mod's version, or null when there is none or Modrinth did not answer. */
	public CompletableFuture<String> newerRelease() {
		HttpRequest request = HttpRequest.newBuilder(URI.create(VERSIONS + "?loaders=" + encode("[\"fabric\"]")))
				.timeout(TIMEOUT)
				// Modrinth asks API clients for a User-Agent that names the project.
				.header("User-Agent", "WynnTitles/" + modVersion + " (github.com/DrBiznes/WynnTitles)")
				.GET()
				.build();
		return http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
			if (response.statusCode() != 200) {
				throw new ApiException(response.statusCode(), "Modrinth answered " + response.statusCode());
			}
			return newerRelease(modVersion, response.body());
		});
	}

	/** The highest release-type version_number in a Modrinth version list, if it is above current. */
	static String newerRelease(String current, String body) {
		String newest = null;
		for (JsonElement element : JsonParser.parseString(body).getAsJsonArray()) {
			JsonObject version = element.getAsJsonObject();
			if (!version.has("version_number") || !"release".equals(stringOrNull(version, "version_type"))) {
				continue;
			}
			String number = clean(version.get("version_number").getAsString());
			if (newest == null || compare(number, newest) > 0) {
				newest = number;
			}
		}
		return newest != null && compare(newest, clean(current)) > 0 ? newest : null;
	}

	/** Compares dotted version numbers part by part, so 0.10.0 is above 0.9.9. */
	static int compare(String a, String b) {
		String[] left = a.split("\\."), right = b.split("\\.");
		for (int i = 0; i < Math.max(left.length, right.length); i++) {
			int diff = Integer.compare(part(left, i), part(right, i));
			if (diff != 0) {
				return diff;
			}
		}
		return 0;
	}

	/** Drops a leading "v" and any "+build" or "-pre" suffix. */
	private static String clean(String version) {
		String v = version.trim();
		if (v.startsWith("v")) {
			v = v.substring(1);
		}
		int cut = v.indexOf('+');
		v = cut < 0 ? v : v.substring(0, cut);
		cut = v.indexOf('-');
		return cut < 0 ? v : v.substring(0, cut);
	}

	private static int part(String[] parts, int i) {
		if (i >= parts.length) {
			return 0;
		}
		try {
			return Integer.parseInt(parts[i]);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static String stringOrNull(JsonObject object, String key) {
		JsonElement value = object.get(key);
		return value == null || value.isJsonNull() ? null : value.getAsString();
	}

	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}
}
