package net.kaktus.mod;

import com.google.gson.JsonParser;
import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.PlayerSkin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Looks up a real player's skin and shows it on you, on your screen only. */
public final class SkinChanger {
    /** null means "use my normal skin". */
    public static volatile PlayerSkin override;
    private static int latestRequest;

    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10)).build();

    public static void change(String name) {
        int request = ++latestRequest;

        if (name.equalsIgnoreCase("reset")) {
            override = null;
            Messages.show("Skin reset");
            return;
        }
        if (!name.matches("[A-Za-z0-9_]{1,16}")) {
            Messages.show("That is not a valid player name");
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Messages.show("Getting skin of " + name + "...");

        CompletableFuture.supplyAsync(() -> lookUp(mc, name))
            .thenCompose(result -> mc.getSkinManager().get(result.profile()))
            .whenComplete((skin, error) -> mc.execute(() -> {
                if (request != latestRequest) return; // a newer /skin replaced this one
                if (error != null || skin == null || skin.isEmpty()) {
                    Messages.show("Could not get the skin of " + name);
                    return;
                }
                override = skin.get();
                Messages.show("Skin changed to " + name);
            }));
    }

    private static ProfileResult lookUp(Minecraft mc, String name) {
        try {
            HttpRequest req = HttpRequest.newBuilder(
                    URI.create("https://api.mojang.com/users/profiles/minecraft/" + name))
                .timeout(Duration.ofSeconds(10)).GET().build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) throw new IllegalStateException("No such player");

            String id = JsonParser.parseString(res.body()).getAsJsonObject().get("id").getAsString();
            UUID uuid = UUID.fromString(id.replaceFirst(
                "(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));

            ProfileResult result = mc.services().sessionService().fetchProfile(uuid, true);
            if (result == null) throw new IllegalStateException("No profile");
            return result;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
