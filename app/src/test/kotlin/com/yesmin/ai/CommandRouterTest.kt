package com.yesmin.ai

import com.yesmin.ai.domain.command.Command
import com.yesmin.ai.domain.command.CommandRouter
import com.yesmin.ai.domain.command.SensitiveGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandRouterTest {
    @Test fun hinglishOpen() = assertEquals(Command.OpenApp("youtube"), CommandRouter.parse("Yesmin, YouTube kholo."))
    @Test fun openWithOpenKaro() = assertEquals(Command.OpenApp("whatsapp"), CommandRouter.parse("WhatsApp open karo"))
    @Test fun englishOpen() = assertEquals(Command.OpenApp("chrome"), CommandRouter.parse("open chrome"))
    @Test fun customAssistantName() = assertEquals(Command.OpenApp("camera"), CommandRouter.parse("Riya, camera kholo", "Riya"))
    @Test fun youtubeSongs() = assertEquals(Command.YouTubeSearch("arijit singh songs"), CommandRouter.parse("Arijit Singh ka gana chalao"))
    @Test fun youtubeGenre() = assertEquals(Command.YouTubeSearch("romantic songs"), CommandRouter.parse("romantic songs play karo"))
    @Test fun youtubePar() = assertEquals(Command.YouTubeSearch("latest hindi songs"), CommandRouter.parse("YouTube par latest Hindi songs search karo"))
    @Test fun remember() = assertEquals(Command.Remember("mujhe chai pasand hai"), CommandRouter.parse("remember: mujhe chai pasand hai"))
    @Test fun yaadRakho() = assertEquals(Command.Remember("kal meeting hai"), CommandRouter.parse("Yesmin yaad rakho ki kal meeting hai"))
    @Test fun normalChatIsNotACommand() = assertNull(CommandRouter.parse("aaj mood kharab hai, kuch baat karo"))
    @Test fun longOpenSentenceIsNotACommand() = assertNull(CommandRouter.parse("open the door and tell me what the weather is like today"))

    @Test fun sensitiveBlocked() {
        assertTrue(SensitiveGuard.looksSensitive("my password is abc123"))
        assertTrue(SensitiveGuard.looksSensitive("card 4111111111111111"))
        assertTrue(SensitiveGuard.looksSensitive("OTP 4821"))
    }
    @Test fun normalAllowed() = assertFalse(SensitiveGuard.looksSensitive("mujhe chai pasand hai"))
}
