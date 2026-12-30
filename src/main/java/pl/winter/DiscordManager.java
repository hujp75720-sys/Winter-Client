package pl.winter;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.RichPresence;

import java.time.OffsetDateTime;

public final class DiscordManager {
    private static final long APP_ID = 1587919950562205887L;

    private static IPCClient client;
    private static volatile boolean stopped;

    public static void start() {
        OffsetDateTime startTime = OffsetDateTime.now();

        // osobny wątek, żeby Discord nie blokował startu gry
        Thread thread = new Thread(() -> {
            try {
                IPCClient ipc = new IPCClient(APP_ID);
                ipc.setListener(new IPCListener() {
                    @Override
                    public void onReady(IPCClient ready) {
                        try {
                            ready.sendRichPresence(new RichPresence.Builder()
                                    .setDetails("Winter Client")
                                    .setState("Minecraft Client")
                                    .setStartTimestamp(startTime)
                                    .setLargeImage("winter_logo")
                                    .build());
                        } catch (Throwable e) {
                            System.err.println("[Winter Client] Błąd statusu Discord: " + e);
                        }
                    }
                });
                client = ipc;
                ipc.connect();
                if (stopped) ipc.close();
            } catch (Throwable e) {
                System.err.println("[Winter Client] Discord niedostępny: " + e);
            }
        }, "WinterClient-Discord");
        thread.setDaemon(true);
        thread.start();
    }

    public static void stop() {
        stopped = true;
        if (client == null) return;
        try {
            client.sendRichPresence(null);
        } catch (Throwable ignored) {
            // brak połączenia, nie ma czego czyścić
        }
        try {
            client.close();
        } catch (Throwable ignored) {
        }
    }
}
