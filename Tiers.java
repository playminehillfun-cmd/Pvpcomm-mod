package pvp.tiers;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.*;
import net.minecraft.util.Identifier;

public final class Tiers {
    private static final List<String> ORDER = List.of("HT1","LT1","HT2","LT2","HT3","LT3","HT4","LT4","HT5","LT5");
    private static final List<String> MODES = List.of("sword","axe","mace","spearmace","netheritepot","diamondpot","crystal","uhc","smp","cart","diamondsmp");
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static volatile Map<String, Text> tags = Map.of();
    private static long next;

    public static Text get(String name) {
        if (System.currentTimeMillis() > next) refresh();
        return tags.get(name.toLowerCase(Locale.ROOT));
    }

    private static void refresh() {
        next = System.currentTimeMillis() + 60_000;
        try {
            Path file = FabricLoader.getInstance().getConfigDir().resolve("pvptiers.txt");
            if (!Files.exists(file)) Files.writeString(file, "http://localhost:8080");
            String url = Files.readString(file).trim().replaceAll("/+$", "") + "/api/tiers";
            HTTP.sendAsync(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> load(res.body()))
                .exceptionally(err -> { System.out.println("[pvptiers] " + err); return null; });
        } catch (Exception err) {
            System.out.println("[pvptiers] " + err);
        }
    }

    private static void load(String body) {
        Map<String, Text> found = new HashMap<>();
        for (JsonElement element : JsonParser.parseString(body).getAsJsonObject().getAsJsonArray("players")) {
            JsonObject player = element.getAsJsonObject();
            String mode = null;
            int best = 99;
            for (var entry : player.getAsJsonObject("tiers").entrySet()) {
                int rank = ORDER.indexOf(entry.getValue().getAsString());
                if (rank >= 0 && rank < best) { best = rank; mode = entry.getKey(); }
            }
            if (mode == null) continue;
            int icon = MODES.indexOf(mode.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", ""));
            MutableText tag = Text.literal(" | ").styled(s -> s.withColor(0x808080));
            tag.append(Text.literal(ORDER.get(best) + " ").styled(s -> s.withColor(0xFFC53D)));
            if (icon >= 0) tag.append(Text.literal(String.valueOf((char) (0xE000 + icon)))
                .styled(s -> s.withFont(Identifier.tryParse("pvptiers:icons")).withColor(0xFFFFFF)));
            found.put(player.get("name").getAsString().toLowerCase(Locale.ROOT), tag);
        }
        tags = found;
    }
}
