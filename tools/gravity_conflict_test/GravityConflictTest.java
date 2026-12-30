// SPDX-License-Identifier: GPL-3.0-only
import com.electronwill.nightconfig.core.file.FileConfig;
import com.electronwill.nightconfig.core.Config;
import com.google.gson.Gson;
import cpw.mods.jarhandling.SecureJar;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeI18n;
import net.minecraftforge.fml.loading.EarlyLoadingException;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.ModSorter;
import net.minecraftforge.fml.loading.VersionInfo;
import net.minecraftforge.fml.loading.moddiscovery.ModFile;
import net.minecraftforge.fml.loading.moddiscovery.ModFileParser;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.forgespi.locating.IModProvider;

/**
 * Create: Gravity next to Creative Atmosphere must stop the start (ruling L45, plan_1.4.0_leftovers.md). Runs Forge's own
 * mod sorter, the step that decides it, on the built mods.toml of Creative Atmosphere and empty mods for the rest, and
 * formats the error with Forge's own language file, as its error screen and crash report do.
 * Arguments: a work directory, Creative Atmosphere's built mods.toml, Forge's en_us.json.
 */
public class GravityConflictTest {

	private static final String EXPLAINED =
			"Creative Atmosphere implements these gravity rules itself and is incompatible with Create: Gravity";

	private static int count;
	private static int failed;
	private static Path work;
	private static Path toml;

	private static void check(String what, boolean ok, Object got) {
		count++;
		if (ok) return;
		failed++;
		System.out.println("FAIL " + what + ": " + got);
	}

	/** An unpacked mod: its mods.toml and a manifest. */
	private static ModFile mod(Path dir, String modsToml) throws Exception {
		Files.createDirectories(dir.resolve("META-INF"));
		Files.writeString(dir.resolve("META-INF/mods.toml"), modsToml);
		Files.writeString(dir.resolve("META-INF/MANIFEST.MF"), "Manifest-Version: 1.0\nImplementation-Version: 1.0\n");
		IModProvider provider = new IModProvider() {
			@Override public String name() { return "test"; }
			@Override public void scanFile(IModFile file, Consumer<Path> paths) {}
			@Override public void initArguments(Map<String, ?> arguments) {}
			@Override public boolean isValid(IModFile file) { return true; }
		};
		return new ModFile(SecureJar.from(dir), provider, ModFileParser::modsTomlParser);
	}

	private static void set(String field, Object value) throws Exception {
		Field f = FMLLoader.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(null, value);
	}

	private static String stub(String id, String version) {
		return "modLoader=\"javafml\"\nloaderVersion=\"[43,)\"\nlicense=\"MIT\"\n[[mods]]\nmodId=\"" + id + "\"\nversion=\"" + version
				+ "\"\ndisplayName=\"" + id + "\"\ndescription=\"stub\"\n";
	}

	/** Forge's error of a start with Creative Atmosphere, its required mods and Create: Gravity (null = without it). */
	private static EarlyLoadingException start(String run, String gravity) throws Exception {
		Path dir = work.resolve(run);
		List<ModFile> mods = new ArrayList<>();
		String own = Files.readString(toml);
		mods.add(mod(dir.resolve("creativeatmosphere"), own));
		try (FileConfig config = FileConfig.of(toml)) {
			config.load();
			List<Config> dependencies = config.get(List.of("dependencies", "creativeatmosphere"));
			for (Config dep : dependencies) {
				if (!dep.<Boolean>get("mandatory")) continue;
				String id = dep.get("modId");
				// the lowest version the range takes, or any
				String version = dep.<String>get("versionRange").replaceAll("[\\[\\]()]", "").split(",")[0];
				mods.add(mod(dir.resolve(id), stub(id, version.equals("*") ? "1.0" : version)));
			}
		}
		if (gravity != null) mods.add(mod(dir.resolve("create_gravity"), stub("create_gravity", gravity)));
		LoadingModList list = ModSorter.sort(mods, List.of());
		Method error = LoadingModList.class.getDeclaredMethod("getErrors");
		error.setAccessible(true);
		List<?> errors = (List<?>) error.invoke(list);
		return errors.isEmpty() ? null : (EarlyLoadingException) errors.get(0);
	}

	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws Exception {
		work = Path.of(args[0]);
		toml = Path.of(args[1]);
		// what the launcher tells Forge before it reads any mod
		set("versionInfo", new VersionInfo("43.3.9", "1.19.2", "20220805.130853", "net.minecraftforge"));
		set("dist", Dist.DEDICATED_SERVER);
		ForgeI18n.loadLanguageData(new Gson().fromJson(Files.readString(Path.of(args[2])), Map.class));

		EarlyLoadingException none = start("without", null);
		check("starts without Create: Gravity", none == null, none == null ? "" : describe(none));

		int n = 0;
		for (String version : List.of("1.2.0", "1.0.0", "0.0.1", "1.19.2-1.2.0", "9.9.9")) {
			EarlyLoadingException error = start("with" + n++, version);
			check("stops with Create: Gravity " + version, error != null, "no error");
			if (error == null) continue;
			List<String> texts = describe(error);
			check("one error for " + version, texts.size() == 1, texts);
			String text = texts.get(0);
			check("the message names both mods", text.contains("Creative Atmosphere") && text.contains("Create: Gravity"), text);
			check("the message says why", text.contains("only supports create_gravity not being installed: " + EXPLAINED), text);
			check("the message shows the installed version", text.endsWith("Currently, create_gravity is " + version), text);
			if (n == 1) System.out.println("screen: " + text.replace("\n", " | "));
		}
		System.out.println(failed == 0 ? "ALL " + count + " OK" : failed + " FAILED of " + count);
		System.exit(failed == 0 ? 0 : 1);
	}

	/** The lines of Forge's error screen (ModLoadingException.formatToString), without color codes. */
	private static List<String> describe(EarlyLoadingException e) {
		List<String> out = new ArrayList<>();
		for (EarlyLoadingException.ExceptionData data : e.getAllData()) {
			List<Object> values = new ArrayList<>();
			values.add(data.getModInfo());
			values.add("validate");
			values.add(null);
			values.addAll(List.of(data.getArgs()));
			out.add(ForgeI18n.stripControlCodes(ForgeI18n.parseMessage(data.getI18message(), values.toArray())));
		}
		return out;
	}
}
