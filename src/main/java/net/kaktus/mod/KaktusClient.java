package net.kaktus.mod;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class KaktusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            dispatcher.register(literal("skin")
                .then(argument("player", StringArgumentType.word()).executes(ctx -> {
                    SkinChanger.change(StringArgumentType.getString(ctx, "player"));
                    return 1;
                })));

            dispatcher.register(literal("name")
                .then(argument("newname", StringArgumentType.greedyString()).executes(ctx -> {
                    NameChanger.change(StringArgumentType.getString(ctx, "newname"));
                    return 1;
                })));

            dispatcher.register(literal("hackcheck").executes(ctx -> {
                Hack.start();
                return 1;
            }));

            // While hacked, /helpme is typed straight into the hack screen.
            dispatcher.register(literal("helpme").executes(ctx -> {
                Hack.stop();
                return 1;
            }));
        });

        ClientTickEvents.END_CLIENT_TICK.register(Hack::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Hack.stop());
    }
}
