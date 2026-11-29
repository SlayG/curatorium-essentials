package dev.curatorium.essentials.discord;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DiscordEmojisTest {
    @Test
    void defaultShortcodesBecomeUnicodeForDiscord() {
        assertEquals("gg 👍 :nope: 😄", DiscordEmojis.toDiscord("gg :thumbsup: :nope: :smile:"));
        assertEquals("👍👎", DiscordEmojis.toDiscord(":+1::-1:"));
        assertEquals(":no😄", DiscordEmojis.toDiscord(":no:smile:"));
        assertEquals("12:30:45", DiscordEmojis.toDiscord("12:30:45"));
    }
}
