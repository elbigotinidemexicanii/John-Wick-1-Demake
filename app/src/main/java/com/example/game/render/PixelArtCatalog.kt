package com.example.game.render

import androidx.compose.ui.graphics.ImageBitmap
import com.example.game.model.CharacterId

/**
 * Character appearance tokens carefully modeled after the John Wick (2014) cast.
 */
data class CharacterLook(
    val skin: Int,
    val skinShadow: Int,
    val skinHighlight: Int,
    val hair: Int,
    val hairHighlight: Int,
    val hairShadow: Int,
    val eyeColor: Int,
    val suit: Int,
    val suitLight: Int,
    val suitShadow: Int,
    val shirt: Int,
    val tie: Int,
    val beard: Int? = null,
    val hasGlasses: Boolean = false,
    val isFemale: Boolean = false,
    val isLongHair: Boolean = false,
    val isBald: Boolean = false,
    val isHeavy: Boolean = false,
    val hasTrenchCoat: Boolean = false,
    val hasVest: Boolean = false,
    val hasHatOrCap: Boolean = false,
    val isDog: Boolean = false,
    val hairStyle: String = "short" // wick, silver, iosef, marcus, winston, bald, bob, ponytail, slick, heavy_helmet, dog_beagle, dog_pitbull
)

object CharacterLooks {
    private val OUTLINE = argb(0xFF1A0D1CL)

    val outlineColor: Int get() = OUTLINE

    fun of(id: CharacterId): CharacterLook = when (id) {
        CharacterId.JOHN_WICK -> CharacterLook(
            skin = argb(0xFFEEC4A2L), skinShadow = argb(0xFFC99272L), skinHighlight = argb(0xFFFBE0C8L),
            hair = argb(0xFF1E1924L), hairHighlight = argb(0xFF423850L), hairShadow = argb(0xFF100C16L),
            eyeColor = argb(0xFF3E4C66L),
            suit = argb(0xFF20222CL), suitLight = argb(0xFF343848L), suitShadow = argb(0xFF13141CL),
            shirt = argb(0xFF1D202AL), tie = argb(0xFF101218L),
            beard = argb(0xFF221C28L), isLongHair = true, hairStyle = "wick"
        )
        CharacterId.VIGGO -> CharacterLook(
            skin = argb(0xFFECC09EL), skinShadow = argb(0xFFC38D6BL), skinHighlight = argb(0xFFF8DBBFL),
            hair = argb(0xFF8B909CL), hairHighlight = argb(0xFFBAC0CCL), hairShadow = argb(0xFF5D626EL),
            eyeColor = argb(0xFF4A6678L),
            suit = argb(0xFF2F3340L), suitLight = argb(0xFF494F62L), suitShadow = argb(0xFF1B1E28L),
            shirt = argb(0xFFF0EBE3L), tie = argb(0xFF7D1E2EL),
            beard = argb(0xFF7C818CL), hairStyle = "silver"
        )
        CharacterId.IOSEF -> CharacterLook(
            skin = argb(0xFFF2CCB0L), skinShadow = argb(0xFFC9997CL), skinHighlight = argb(0xFFFFE5D0L),
            hair = argb(0xFF5E3F2AL), hairHighlight = argb(0xFF875E40L), hairShadow = argb(0xFF3B2416L),
            eyeColor = argb(0xFF466988L),
            suit = argb(0xFF8A2232L), suitLight = argb(0xFFBA384BL), suitShadow = argb(0xFF52121CL),
            shirt = argb(0xFF262A36L), tie = argb(0xFFE0B341L),
            beard = argb(0xFF6B4830L), hairStyle = "iosef"
        )
        CharacterId.MARCUS -> CharacterLook(
            skin = argb(0xFFE3B18EL), skinShadow = argb(0xFFB57F5FL), skinHighlight = argb(0xFFF5D0B4L),
            hair = argb(0xFF615955L), hairHighlight = argb(0xFF8E857FL), hairShadow = argb(0xFF3A3431L),
            eyeColor = argb(0xFF50707CL),
            suit = argb(0xFF3A3438L), suitLight = argb(0xFF594F54L), suitShadow = argb(0xFF221E20L),
            shirt = argb(0xFF555E6BL), tie = argb(0xFF2D333CL),
            beard = argb(0xFF5A524FL), hasTrenchCoat = true, hairStyle = "marcus"
        )
        CharacterId.WINSTON -> CharacterLook(
            skin = argb(0xFFECBF9CL), skinShadow = argb(0xFFC48C68L), skinHighlight = argb(0xFFFADBBEL),
            hair = argb(0xFFC9C4BBL), hairHighlight = argb(0xFFECE7DEL), hairShadow = argb(0xFF8E8880L),
            eyeColor = argb(0xFF4D6373L),
            suit = argb(0xFF282B36L), suitLight = argb(0xFF404456L), suitShadow = argb(0xFF161820L),
            shirt = argb(0xFFF7F2E8L), tie = argb(0xFFB48C32L),
            beard = argb(0xFFBDB7ADL), hairStyle = "winston"
        )
        CharacterId.CHARON -> CharacterLook(
            skin = argb(0xFF8E5A3EL), skinShadow = argb(0xFF633A26L), skinHighlight = argb(0xFFB37959L),
            hair = argb(0xFF2B1C14L), hairHighlight = argb(0xFF402B20L), hairShadow = argb(0xFF1B100CL),
            eyeColor = argb(0xFF261D1AL),
            suit = argb(0xFF1D2230L), suitLight = argb(0xFF31394FL), suitShadow = argb(0xFF10131CL),
            shirt = argb(0xFFF4EFE6L), tie = argb(0xFF2A6278L),
            isBald = true, hairStyle = "bald"
        )
        CharacterId.MS_PERKINS -> CharacterLook(
            skin = argb(0xFFEDBF9EL), skinShadow = argb(0xFFC38D6BL), skinHighlight = argb(0xFFFBE0C8L),
            hair = argb(0xFF4A281EL), hairHighlight = argb(0xFF7A4434L), hairShadow = argb(0xFF2A140EL),
            eyeColor = argb(0xFF4E6D4CL),
            suit = argb(0xFF2C232EL), suitLight = argb(0xFF4A3B4DL), suitShadow = argb(0xFF18121AL),
            shirt = argb(0xFFB83254L), tie = argb(0xFFE0B341L),
            isFemale = true, hairStyle = "ponytail"
        )
        CharacterId.AVI -> CharacterLook(
            skin = argb(0xFFEEC6A6L), skinShadow = argb(0xFFC49474L), skinHighlight = argb(0xFFFCE2CCL),
            hair = argb(0xFF4A413CL), hairHighlight = argb(0xFF70655EL), hairShadow = argb(0xFF292320L),
            eyeColor = argb(0xFF364552L),
            suit = argb(0xFF323C4EL), suitLight = argb(0xFF4C5973L), suitShadow = argb(0xFF1B212DL),
            shirt = argb(0xFFF5F1E9L), tie = argb(0xFF4B6C8BL),
            hasGlasses = true, hairStyle = "slick"
        )
        CharacterId.AURELIO -> CharacterLook(
            skin = argb(0xFFD99E76L), skinShadow = argb(0xFFA86F4CL), skinHighlight = argb(0xFFEDBE9AL),
            hair = argb(0xFF2B221EL), hairHighlight = argb(0xFF4A3C36L), hairShadow = argb(0xFF16100EL),
            eyeColor = argb(0xFF2F2824L),
            suit = argb(0xFF3A4552L), suitLight = argb(0xFF536375L), suitShadow = argb(0xFF222932L),
            shirt = argb(0xFF8C6239L), tie = argb(0xFFE0B341L),
            beard = argb(0xFF2E2420L), isHeavy = true, hairStyle = "slick"
        )
        CharacterId.KIRILL -> CharacterLook(
            skin = argb(0xFFE4B494L), skinShadow = argb(0xFFB58062L), skinHighlight = argb(0xFFF4D0B6L),
            hair = argb(0xFF2C2626L), hairHighlight = argb(0xFF474040L), hairShadow = argb(0xFF191414L),
            eyeColor = argb(0xFF3E6178L),
            suit = argb(0xFF1E1F28L), suitLight = argb(0xFF353746L), suitShadow = argb(0xFF101016L),
            shirt = argb(0xFF3C1E28L), tie = argb(0xFFFF2E63L),
            beard = argb(0xFF3B302AL), isBald = true, isHeavy = true, hairStyle = "bald"
        )
        CharacterId.FRANCIS -> CharacterLook(
            skin = argb(0xFFE5B594L), skinShadow = argb(0xFFB88364L), skinHighlight = argb(0xFFF6D2B8L),
            hair = argb(0xFF2B2622L), hairHighlight = argb(0xFF4D453EL), hairShadow = argb(0xFF181412L),
            eyeColor = argb(0xFF384654L),
            suit = argb(0xFF232530L), suitLight = argb(0xFF393C4EL), suitShadow = argb(0xFF14151CL),
            shirt = argb(0xFFECE7DFL), tie = argb(0xFF363948L),
            beard = argb(0xFF38312CL), isHeavy = true, hairStyle = "bald"
        )
        CharacterId.HARRY -> CharacterLook(
            skin = argb(0xFFDFAD8BL), skinShadow = argb(0xFFB37E5FL), skinHighlight = argb(0xFFF2CAAEL),
            hair = argb(0xFF4F4640L), hairHighlight = argb(0xFF786C64L), hairShadow = argb(0xFF2E2723L),
            eyeColor = argb(0xFF42545EL),
            suit = argb(0xFF2F383CL), suitLight = argb(0xFF49565CL), suitShadow = argb(0xFF1C2226L),
            shirt = argb(0xFFDFDAD0L), tie = argb(0xFF5A4236L),
            beard = argb(0xFF4F4640L), hairStyle = "slick"
        )
        CharacterId.DOCTOR -> CharacterLook(
            skin = argb(0xFFE8BEA0L), skinShadow = argb(0xFFBA8D70L), skinHighlight = argb(0xFFF8DABFL),
            hair = argb(0xFF7E7B78L), hairHighlight = argb(0xFFAFA9A4L), hairShadow = argb(0xFF4A4744L),
            eyeColor = argb(0xFF365466L),
            suit = argb(0xFFE3DED6L), suitLight = argb(0xFFF7F4EFL), suitShadow = argb(0xFFB0A89EL),
            shirt = argb(0xFF2D4354L), tie = argb(0xFF9C2C3BL),
            hasGlasses = true, hairStyle = "silver"
        )
        CharacterId.CHARLIE -> CharacterLook(
            skin = argb(0xFFDDA988L), skinShadow = argb(0xFFAF7A5BL), skinHighlight = argb(0xFFF0C6A8L),
            hair = argb(0xFF544B44L), hairHighlight = argb(0xFF7C7067L), hairShadow = argb(0xFF302A26L),
            eyeColor = argb(0xFF3B4C58L),
            suit = argb(0xFF363C44L), suitLight = argb(0xFF525A66L), suitShadow = argb(0xFF1E2228L),
            shirt = argb(0xFF262A32L), tie = argb(0xFF737C8AL),
            hairStyle = "slick"
        )
        CharacterId.JIMMY -> CharacterLook(
            skin = argb(0xFFE8BA9AL), skinShadow = argb(0xFFBC8A6CL), skinHighlight = argb(0xFFF7D6BBL),
            hair = argb(0xFF3A2C22L), hairHighlight = argb(0xFF5C4738L), hairShadow = argb(0xFF1E1610L),
            eyeColor = argb(0xFF3E5970L),
            suit = argb(0xFF1F3B68L), suitLight = argb(0xFF335B96L), suitShadow = argb(0xFF12233EL),
            shirt = argb(0xFF385A8CL), tie = argb(0xFFE0B341L),
            hasHatOrCap = true, hairStyle = "slick"
        )
        CharacterId.HELEN -> CharacterLook(
            skin = argb(0xFFF7D1B7L), skinShadow = argb(0xFFD19E82L), skinHighlight = argb(0xFFFFEADFL),
            hair = argb(0xFF7D5239L), hairHighlight = argb(0xFFA87657L), hairShadow = argb(0xFF4B2D1DL),
            eyeColor = argb(0xFF52463BL),
            suit = argb(0xFFB5D8E8L), suitLight = argb(0xFFD5ECF5L), suitShadow = argb(0xFF7EA6BDL),
            shirt = argb(0xFFE3D28CL), tie = argb(0xFFD63B52L),
            isFemale = true, hairStyle = "bob"
        )
        CharacterId.DAISY -> CharacterLook(
            skin = argb(0xFFF5EFE6L), skinShadow = argb(0xFFC9BFAFL), skinHighlight = argb(0xFFFFFFFFL),
            hair = argb(0xFFB8763CL), hairHighlight = argb(0xFFDC9854L), hairShadow = argb(0xFF6B3E1EL),
            eyeColor = argb(0xFF2B1B14L),
            suit = argb(0xFF292424L), suitLight = argb(0xFF453D3DL), suitShadow = argb(0xFF151212L),
            shirt = argb(0xFFF5EFE6L), tie = argb(0xFFFF2E63L),
            isDog = true, hairStyle = "dog_beagle"
        )
        CharacterId.PITBULL -> CharacterLook(
            skin = argb(0xFF8C8684L), skinShadow = argb(0xFF635E5CL), skinHighlight = argb(0xFFB8B0ACL),
            hair = argb(0xFF6B6462L), hairHighlight = argb(0xFF948C8AL), hairShadow = argb(0xFF403A38L),
            eyeColor = argb(0xFF2B1B14L),
            suit = argb(0xFFF0EAE3L), suitLight = argb(0xFFFFFFFFL), suitShadow = argb(0xFFC2B9AFL),
            shirt = argb(0xFFF0EAE3L), tie = argb(0xFF38BDF8L),
            isDog = true, hairStyle = "dog_pitbull"
        )
        CharacterId.GOON_BASIC -> CharacterLook(
            skin = argb(0xFFE5B595L), skinShadow = argb(0xFFB88365L), skinHighlight = argb(0xFFF6D2B8L),
            hair = argb(0xFF3D2E28L), hairHighlight = argb(0xFF634D44L), hairShadow = argb(0xFF201613L),
            eyeColor = argb(0xFFFF5566L),
            suit = argb(0xFF3E2D3AL), suitLight = argb(0xFF5D4457L), suitShadow = argb(0xFF241822L),
            shirt = argb(0xFFD63E4FL), tie = argb(0xFF1B1520L),
            hairStyle = "slick"
        )
        CharacterId.GOON_TACTICAL -> CharacterLook(
            skin = argb(0xFFE0B090L), skinShadow = argb(0xFFB07E60L), skinHighlight = argb(0xFFF2CAAEL),
            hair = argb(0xFF28262EL), hairHighlight = argb(0xFF44404EL), hairShadow = argb(0xFF151318L),
            eyeColor = argb(0xFF00E5FFL),
            suit = argb(0xFF283447L), suitLight = argb(0xFF3E5270L), suitShadow = argb(0xFF161D28L),
            shirt = argb(0xFF1C232EL), tie = argb(0xFF00E5FFL),
            hasVest = true, hairStyle = "slick"
        )
        CharacterId.GOON_HEAVY -> CharacterLook(
            skin = argb(0xFFDFA988L), skinShadow = argb(0xFFAD7759L), skinHighlight = argb(0xFFF0C6A8L),
            hair = argb(0xFF2B2428L), hairHighlight = argb(0xFF4D4248L), hairShadow = argb(0xFF181416L),
            eyeColor = argb(0xFFFFA73BL),
            suit = argb(0xFF4A252BL), suitLight = argb(0xFF703842L), suitShadow = argb(0xFF281216L),
            shirt = argb(0xFF2B2024L), tie = argb(0xFFFFA73BL),
            isHeavy = true, hasVest = true, hairStyle = "heavy_helmet"
        )
    }
}

/**
 * Generates and caches BOTH:
 * - Chibi adventure sprites (28x36) matching `aventura_9ffca0a9.jpg`
 * - Detailed waist-up portraits (72x88) matching `conversaci_n_ac77fb04.jpeg`
 */
object PixelArtCatalog {
    private val spriteCache = mutableMapOf<String, ImageBitmap>()
    private val portraitCache = mutableMapOf<String, ImageBitmap>()

    fun getSprite(id: CharacterId, frame: Int = 0): ImageBitmap {
        val f = frame.coerceIn(0, 3)
        val key = "${id.name}_$f"
        return spriteCache.getOrPut(key) { buildChibiSprite(id, f) }
    }

    fun getPortrait(id: CharacterId, mood: String = "normal"): ImageBitmap {
        val key = "${id.name}_$mood"
        return portraitCache.getOrPut(key) { buildDetailedPortrait(id, mood) }
    }

    // -----------------------------------------------------------------------------------------
    // CHIBI GAMEPLAY SPRITES (28 x 36) — bold outline, big head, crisp eye glint, shaded suit
    // Directly mirrors the aesthetic of reference image `aventura_9ffca0a9.jpg`!
    // -----------------------------------------------------------------------------------------
    private fun buildChibiSprite(id: CharacterId, frame: Int): ImageBitmap {
        val look = CharacterLooks.of(id)
        if (look.isDog) {
            return buildDogSprite(look, frame)
        }

        val buf = PixelBuffer(28, 36)
        val bob = when (frame) {
            1 -> -1
            2 -> 0
            3 -> 2 // dash crouch
            else -> 0
        }
        val legSpread = when (frame) {
            1 -> 2
            2 -> -2
            3 -> 3
            else -> 0
        }
        val bodyW = if (look.isHeavy) 12 else 10
        val bodyX = 14 - bodyW / 2

        // Back arm
        buf.rect(bodyX - 2, 20 + bob, 3, 6, look.suitShadow)

        // Legs & boots
        val leftLegX = 11 + (if (legSpread > 0) 1 else if (legSpread < 0) -1 else 0)
        val rightLegX = 15 + (if (legSpread > 0) -1 else if (legSpread < 0) 1 else 0)
        val legLiftL = if (frame == 1) -1 else 0
        val legLiftR = if (frame == 2) -1 else 0
        buf.rect(leftLegX, 27 + bob + legLiftL, 3, 6, look.suitShadow)
        buf.rect(rightLegX, 27 + bob + legLiftR, 3, 6, look.suit)
        // Boot sheen highlights (like the shiny armor highlights in aventura_9ffca0a9.jpg)
        buf.rect(leftLegX, 31 + bob + legLiftL, 3, 2, argb(0xFF141118L))
        buf.rect(rightLegX, 31 + bob + legLiftR, 3, 2, argb(0xFF141118L))
        buf.set(rightLegX + 2, 31 + bob + legLiftR, look.suitLight)
        buf.set(leftLegX + 1, 29 + bob + legLiftL, look.suitLight)

        // Torso / Suit jacket
        buf.roundRect(bodyX, 18 + bob, bodyW, 10, 2, look.suit)
        // Left shadow side & right keylight
        buf.rect(bodyX, 19 + bob, 2, 8, look.suitShadow)
        buf.rect(bodyX + bodyW - 2, 19 + bob, 2, 8, look.suitLight)
        if (look.hasTrenchCoat) {
            buf.rect(bodyX - 1, 24 + bob, bodyW + 2, 4, look.suitShadow)
            buf.hline(bodyX, bodyX + bodyW - 1, 27 + bob, look.suitLight)
        }
        // Shirt V + tie / tactical vest plates
        if (look.hasVest) {
            buf.rect(bodyX + 2, 20 + bob, bodyW - 4, 6, argb(0xFF181C26L))
            buf.hline(bodyX + 2, bodyX + bodyW - 3, 21 + bob, look.tie)
            buf.rect(bodyX + 3, 23 + bob, bodyW - 6, 2, look.suitLight)
        } else {
            buf.rect(12, 19 + bob, 4, 5, look.shirt)
            buf.vline(13, 19 + bob, 25 + bob, look.tie)
            buf.set(14, 19 + bob, look.tie)
            // Collar ticks
            buf.set(11, 19 + bob, look.suitLight)
            buf.set(16, 19 + bob, look.suitLight)
        }
        // Belt & buckle
        buf.hline(bodyX + 1, bodyX + bodyW - 2, 26 + bob, argb(0xFF16131CL))
        buf.rect(13, 26 + bob, 2, 1, argb(0xFFE0B341L))

        // Front arm
        buf.rect(bodyX + bodyW - 1, 20 + bob, 3, 6, look.suit)
        buf.rect(bodyX + bodyW, 24 + bob, 2, 2, look.skin)

        // Back hair for long-haired characters (John Wick, Helen, Ms. Perkins)
        if (look.isLongHair) {
            buf.rect(6, 9 + bob, 4, 11, look.hairShadow)
            buf.rect(18, 9 + bob, 4, 10, look.hair)
        } else if (look.hairStyle == "bob") {
            buf.rect(5, 8 + bob, 5, 8, look.hairShadow)
            buf.rect(18, 8 + bob, 5, 8, look.hair)
        } else if (look.hairStyle == "ponytail") {
            buf.polygon(listOf(4 to 10 + bob, 9 to 8 + bob, 8 to 17 + bob, 3 to 15 + bob), look.hairShadow)
        }

        // Oversized chibi head (16x13, ratio matching aventura_9ffca0a9.jpg!)
        buf.roundRect(7, 5 + bob, 14, 13, 3, look.skin)
        // Chin/left shadow
        buf.rect(7, 8 + bob, 2, 9, look.skinShadow)
        buf.hline(8, 19, 17 + bob, look.skinShadow)
        // Cheek highlight
        buf.rect(15, 11 + bob, 3, 2, look.skinHighlight)

        // Beard / stubble (John Wick, Viggo, Marcus, Winston, etc.)
        if (look.beard != null) {
            buf.hline(9, 19, 15 + bob, look.beard)
            buf.hline(10, 19, 16 + bob, look.beard)
            buf.hline(11, 18, 17 + bob, look.beard)
            buf.set(9, 14 + bob, look.beard)
            buf.set(19, 14 + bob, look.beard)
            // Mustache
            buf.hline(13, 17, 14 + bob, look.beard)
        }

        // Expressive chibi eyes (sharp dark blocks + vivid colored glint!)
        val eyeY = 12 + bob
        buf.rect(10, eyeY, 2, 2, argb(0xFF14101AL))
        buf.rect(16, eyeY, 2, 2, argb(0xFF14101AL))
        buf.set(11, eyeY, look.eyeColor)
        buf.set(17, eyeY, look.eyeColor)
        buf.set(10, eyeY - 1, argb(0xFF28202EL)) // brow
        buf.set(11, eyeY - 1, argb(0xFF28202EL))
        buf.set(16, eyeY - 1, argb(0xFF28202EL))
        buf.set(17, eyeY - 1, argb(0xFF28202EL))
        if (look.hasGlasses) {
            buf.hline(9, 13, eyeY, argb(0xFF9AC5DBL))
            buf.hline(15, 19, eyeY, argb(0xFF9AC5DBL))
            buf.set(14, eyeY, argb(0xFF3A3E4EL))
        }
        // Small nose/mouth tick
        buf.set(14, 15 + bob, argb(0xFF6B3E34L))
        buf.set(15, 15 + bob, argb(0xFF6B3E34L))

        // Hair / helmet top layer
        when {
            look.hairStyle == "heavy_helmet" -> {
                buf.roundRect(6, 3 + bob, 16, 7, 3, argb(0xFF252936L))
                buf.rect(8, 8 + bob, 12, 2, argb(0xFFFFA73BL)) // tactical visor strip
                buf.hline(8, 17, 4 + bob, argb(0xFF56607AL))
            }
            look.hasHatOrCap -> {
                buf.roundRect(6, 3 + bob, 16, 6, 2, argb(0xFF183059L))
                buf.rect(7, 8 + bob, 15, 2, argb(0xFF10203BL))
                buf.rect(13, 5 + bob, 2, 2, argb(0xFFE0B341L)) // badge
            }
            look.isBald -> {
                buf.roundRect(7, 4 + bob, 14, 5, 3, look.skin)
                buf.hline(11, 17, 5 + bob, look.skinHighlight)
                buf.rect(7, 7 + bob, 2, 3, look.skinShadow)
            }
            else -> {
                buf.roundRect(6, 3 + bob, 16, 6, 3, look.hair)
                buf.hline(8, 18, 4 + bob, look.hairHighlight)
                buf.hline(10, 16, 5 + bob, look.hairHighlight)
                // Side bangs framing the face
                buf.rect(6, 7 + bob, 2, 5, look.hairShadow)
                buf.rect(20, 7 + bob, 2, 4, look.hair)
                // Center/side part swoop
                buf.rect(11, 8 + bob, 2, 2, look.hair)
                buf.set(17, 8 + bob, look.hair)
                if (look.hairStyle == "wick") {
                    buf.rect(6, 8 + bob, 3, 6, look.hairShadow)
                    buf.rect(19, 8 + bob, 3, 6, look.hair)
                    buf.set(10, 9 + bob, look.hair)
                    buf.set(14, 8 + bob, look.hair)
                }
            }
        }

        // Ear pixel
        buf.rect(5, 11 + bob, 2, 3, look.skinShadow)

        // Apply crisp bold dark-plum outline mirroring reference `aventura_9ffca0a9.jpg`
        buf.applyOutline(CharacterLooks.outlineColor)
        return buf.toImageBitmap()
    }

    private fun buildDogSprite(look: CharacterLook, frame: Int): ImageBitmap {
        val buf = PixelBuffer(28, 36)
        val bob = if (frame == 1) -1 else 0
        // Body
        buf.roundRect(7, 22 + bob, 14, 8, 3, look.skin)
        buf.rect(9, 22 + bob, 9, 4, look.suit) // Beagle saddle or Pitbull coat
        // Tail
        buf.rect(5, 19 + bob - (if (frame % 2 == 0) 1 else 0), 2, 5, look.hair)
        // Legs
        buf.rect(9, 29 + bob, 3, 4, look.skin)
        buf.rect(16, 29 + bob, 3, 4, look.skin)
        // Head
        buf.roundRect(14, 14 + bob, 10, 9, 3, look.skin)
        buf.rect(15, 14 + bob, 7, 4, look.hair)
        // Floppy ear
        buf.rect(13, 16 + bob, 3, 6, look.hairShadow)
        // Eyes + nose + collar
        buf.set(20, 18 + bob, look.eyeColor)
        buf.set(23, 19 + bob, argb(0xFF14101AL))
        buf.hline(14, 21, 22 + bob, look.tie)
        buf.applyOutline(CharacterLooks.outlineColor)
        return buf.toImageBitmap()
    }

    // -----------------------------------------------------------------------------------------
    // DETAILED WAIST-UP CONVERSATION PORTRAITS (72 x 88)
    // Directly mirrors the pixel-art RPG portrait craft of `conversaci_n_ac77fb04.jpeg`!
    // -----------------------------------------------------------------------------------------
    private fun buildDetailedPortrait(id: CharacterId, mood: String): ImageBitmap {
        val look = CharacterLooks.of(id)
        if (look.isDog) {
            return buildDogPortrait(look)
        }

        val buf = PixelBuffer(72, 88)
        val ink = argb(0xFF22101AL)

        // Back hair volume behind shoulders/head
        when {
            look.hairStyle == "wick" -> {
                buf.roundRect(17, 18, 38, 36, 12, look.hairShadow)
                buf.polygon(listOf(16 to 34, 24 to 34, 21 to 55, 14 to 50), look.hair)
                buf.polygon(listOf(48 to 34, 56 to 34, 58 to 50, 51 to 55), look.hair)
            }
            look.hairStyle == "bob" -> {
                buf.ellipse(36f, 26f, 19f, 15f, look.hairShadow)
                buf.ellipse(21f, 34f, 7f, 9f, look.hair)
                buf.ellipse(51f, 34f, 7f, 9f, look.hair)
            }
            look.hairStyle == "ponytail" -> {
                buf.polygon(listOf(10 to 26, 22 to 20, 20 to 50, 8 to 44), look.hairShadow)
                buf.ellipse(36f, 25f, 16f, 13f, look.hair)
            }
            look.isBald -> {
                // no back hair
            }
            else -> {
                buf.ellipse(36f, 24f, 16f, 12f, look.hairShadow)
            }
        }

        // Waist-up shoulders, coat, shirt & lapels (matching the elegant fold shading of conversaci_n_ac77fb04.jpeg)
        val shoulderLeft = if (look.isHeavy) 8 else 12
        val shoulderRight = if (look.isHeavy) 64 else 60
        buf.polygon(
            listOf(
                shoulderLeft + 4 to 52,
                shoulderRight - 4 to 52,
                shoulderRight + 2 to 86,
                shoulderLeft - 2 to 86
            ),
            look.suit
        )
        // Left cool shadow half & subtle diagonal dither folds
        buf.polygon(
            listOf(
                shoulderLeft + 4 to 52,
                28 to 52,
                26 to 86,
                shoulderLeft - 2 to 86
            ),
            look.suitShadow
        )
        buf.rectDither(shoulderLeft + 1, 56, 12, 28, look.suit, phase = 0)
        // Right keylight edge highlight
        buf.polygon(
            listOf(
                shoulderRight - 10 to 52,
                shoulderRight - 4 to 52,
                shoulderRight + 2 to 86,
                shoulderRight - 5 to 86
            ),
            look.suitLight
        )
        buf.rectDither(shoulderRight - 12, 58, 9, 26, look.suit, phase = 1)

        // Inner shirt / turtleneck / vest
        buf.polygon(
            listOf(28 to 52, 44 to 52, 42 to 86, 30 to 86),
            look.shirt
        )
        // Tie / necklace / tactical zipper accent
        if (id == CharacterId.HELEN) {
            // Gold pendant necklace inspired by the reference portrait
            buf.line(31, 53, 36, 62, argb(0xFF4F3424L))
            buf.line(41, 53, 36, 62, argb(0xFF4F3424L))
            buf.rect(34, 62, 4, 5, argb(0xFFD63B52L))
            buf.set(35, 63, argb(0xFFFF8AA0L))
        } else if (look.hasVest) {
            buf.rect(24, 56, 24, 30, argb(0xFF1A1E28L))
            buf.hline(24, 47, 64, look.tie)
            buf.rect(28, 69, 16, 10, look.suitLight)
            buf.vline(36, 56, 86, ink)
        } else {
            buf.polygon(listOf(34 to 55, 38 to 55, 40 to 86, 32 to 86), look.tie)
            buf.line(35, 56, 35, 84, argb(0x40FFFFFFL))
        }

        // Sharp tailored jacket lapels + dark coat line accents
        buf.polygon(listOf(24 to 50, 31 to 52, 33 to 70, 22 to 64), look.suitLight)
        buf.polygon(listOf(48 to 50, 41 to 52, 39 to 70, 50 to 64), look.suitLight)
        buf.line(23, 62, 32, 70, ink)
        buf.line(49, 62, 40, 70, ink)
        buf.line(27, 50, 32, 68, ink)
        buf.line(45, 50, 40, 68, ink)
        // Coat buttons / pocket square
        buf.rect(21, 74, 3, 3, argb(0xFF100C14L))
        buf.rect(21, 82, 3, 3, argb(0xFF100C14L))
        if (id == CharacterId.VIGGO || id == CharacterId.WINSTON || id == CharacterId.CHARON) {
            // Crisp pocket square / Continental lapel pin
            buf.rect(45, 68, 6, 3, argb(0xFFF5EFE6L))
            buf.rect(26, 59, 3, 3, argb(0xFFE0B341L))
        }

        // Neck + soft under-chin shadow
        buf.rect(31, 44, 10, 11, look.skin)
        buf.rect(31, 44, 10, 4, look.skinShadow)
        buf.rect(31, 48, 3, 7, look.skinShadow)

        // Ears
        buf.ellipse(21f, 34f, 3f, 4.5f, look.skinShadow)
        buf.ellipse(51f, 34f, 3f, 4.5f, look.skin)

        // Head oval (expressive RPG portrait proportions matching reference!)
        buf.ellipse(36f, 32f, 14f, 15.5f, look.skin)
        // Left-side cheek/jaw shading + soft dithering
        buf.polygon(listOf(22 to 26, 28 to 26, 28 to 44, 24 to 42, 22 to 36), look.skinShadow)
        buf.rectDither(26, 30, 3, 12, look.skinShadow, phase = 0)
        // Subtle warm highlight on forehead & right cheekbone
        buf.ellipse(41f, 25f, 4f, 3f, look.skinHighlight)
        buf.ellipse(43f, 36f, 3.5f, 2f, look.skinHighlight)

        // Beard / stubble shading (matching John Wick 1's iconic closed beard!)
        if (look.beard != null) {
            buf.polygon(
                listOf(23 to 35, 27 to 39, 36 to 42, 45 to 39, 49 to 35, 48 to 43, 42 to 47, 30 to 47, 24 to 43),
                look.beard
            )
            // Mustache + goatee shaping
            buf.rect(31, 39, 10, 2, look.beard)
            buf.rect(33, 42, 6, 4, look.skinShadow)
            buf.rectDither(32, 42, 8, 5, look.beard, phase = 1)
            buf.rect(33, 45, 6, 2, look.beard)
        }

        // Expressive multi-pixel RPG eyes
        val browOffset = when (mood) {
            "angry" -> 2
            "sad" -> -1
            else -> 0
        }
        drawDetailedEye(buf, 27, 31, look.eyeColor, isLeft = true, ink = ink)
        drawDetailedEye(buf, 39, 31, look.eyeColor, isLeft = false, ink = ink)

        // Eyebrows
        buf.line(25, 28 - browOffset / 2, 32, 28 + browOffset, look.hairShadow)
        buf.line(25, 27 - browOffset / 2, 32, 27 + browOffset, look.hair)
        buf.line(40, 28 + browOffset, 47, 28 - browOffset / 2, look.hairShadow)
        buf.line(40, 27 + browOffset, 47, 27 - browOffset / 2, look.hair)

        // Glasses (Avi, Doctor)
        if (look.hasGlasses) {
            buf.rect(25, 29, 9, 6, argb(0x3888CCEEL))
            buf.rect(38, 29, 9, 6, argb(0x3888CCEEL))
            buf.hline(25, 33, 29, ink)
            buf.hline(25, 33, 35, ink)
            buf.vline(25, 29, 35, ink)
            buf.vline(34, 29, 35, ink)
            buf.hline(38, 46, 29, ink)
            buf.hline(38, 46, 35, ink)
            buf.vline(38, 29, 35, ink)
            buf.vline(47, 29, 35, ink)
            buf.hline(34, 38, 31, ink)
            buf.set(27, 30, argb(0xFFFFFFFFL))
            buf.set(40, 30, argb(0xFFFFFFFFL))
        }

        // Nose tick + subtle bridge shadow
        buf.hline(35, 37, 37, look.skinShadow)
        buf.set(36, 36, argb(0xFF8A5240L))

        // Mouth (changes subtly by mood)
        val mouthColor = if (look.isFemale) argb(0xFFD65E68L) else argb(0xFF7D4338L)
        when (mood) {
            "angry" -> {
                buf.hline(33, 39, 41, mouthColor)
                buf.set(32, 42, ink)
                buf.set(40, 42, ink)
            }
            "smirk" -> {
                buf.hline(33, 38, 41, mouthColor)
                buf.set(39, 40, mouthColor)
            }
            else -> buf.hline(33, 39, 41, mouthColor)
        }

        // Front hair / sculpted locks matching movie silhouettes
        when (look.hairStyle) {
            "wick" -> {
                // Iconic John Wick parted dark hair falling to shoulders
                buf.ellipse(36f, 18f, 16f, 8.5f, look.hair)
                buf.polygon(listOf(20 to 18, 34 to 14, 28 to 28, 20 to 36), look.hair)
                buf.polygon(listOf(52 to 18, 38 to 14, 44 to 28, 52 to 36), look.hair)
                buf.polygon(listOf(33 to 15, 38 to 15, 36 to 24), look.hair) // signature center lock
                buf.hline(25, 33, 15, look.hairHighlight)
                buf.hline(39, 47, 15, look.hairHighlight)
                buf.line(23, 22, 23, 34, look.hairHighlight)
            }
            "silver", "winston" -> {
                buf.ellipse(36f, 17f, 16f, 8f, look.hair)
                buf.polygon(listOf(20 to 16, 48 to 12, 51 to 24, 30 to 21, 21 to 26), look.hair)
                buf.hline(26, 44, 14, look.hairHighlight)
                buf.hline(29, 46, 16, look.hairHighlight)
                buf.rect(20, 22, 3, 10, look.hairShadow)
                buf.rect(49, 22, 3, 10, look.hair)
            }
            "bob" -> {
                buf.ellipse(36f, 18f, 17f, 10f, look.hair)
                buf.polygon(listOf(18 to 18, 32 to 14, 24 to 30, 17 to 32), look.hair)
                buf.polygon(listOf(54 to 18, 40 to 14, 48 to 30, 55 to 32), look.hair)
                buf.hline(27, 45, 13, look.hairHighlight)
                buf.hline(24, 40, 16, look.hairHighlight)
            }
            "ponytail" -> {
                buf.ellipse(36f, 18f, 15f, 8.5f, look.hair)
                buf.polygon(listOf(21 to 18, 34 to 15, 29 to 26, 20 to 28), look.hair)
                buf.polygon(listOf(42 to 16, 52 to 20, 51 to 29, 44 to 23), look.hair)
                buf.hline(28, 43, 14, look.hairHighlight)
            }
            "iosef" -> {
                buf.ellipse(36f, 18f, 16f, 8.5f, look.hair)
                buf.polygon(listOf(22 to 14, 49 to 16, 44 to 24, 25 to 22), look.hair)
                buf.hline(26, 42, 13, look.hairHighlight)
                buf.rect(20, 21, 3, 9, look.hairShadow)
                buf.rect(49, 21, 3, 9, look.hair)
            }
            "bald" -> {
                buf.ellipse(36f, 20f, 14f, 6f, look.skin)
                buf.ellipse(40f, 18f, 6f, 3f, look.skinHighlight)
                buf.rect(22, 22, 3, 8, look.skinShadow)
            }
            else -> {
                buf.ellipse(36f, 18f, 15f, 8f, look.hair)
                buf.hline(26, 44, 14, look.hairHighlight)
                buf.rect(20, 20, 3, 10, look.hairShadow)
                buf.rect(49, 20, 3, 10, look.hair)
            }
        }

        // Police cap for Jimmy
        if (look.hasHatOrCap) {
            buf.roundRect(19, 8, 34, 12, 3, argb(0xFF183059L))
            buf.rect(20, 18, 32, 3, argb(0xFF0E1C36L))
            buf.rect(34, 11, 4, 5, argb(0xFFE0B341L))
        }

        // Crisp dark maroon/plum pixel outline around entire portrait
        buf.applyOutline(ink)
        return buf.toImageBitmap()
    }

    private fun drawDetailedEye(buf: PixelBuffer, x: Int, y: Int, iris: Int, isLeft: Boolean, ink: Int) {
        // Upper lash
        buf.hline(x, x + 6, y, ink)
        buf.set(if (isLeft) x else x + 6, y + 1, ink)
        // Sclera
        buf.rect(x + 1, y + 1, 5, 3, argb(0xFFFDF8F5L))
        // Iris & pupil
        buf.rect(x + 2, y + 1, 3, 3, iris)
        buf.rect(x + 3, y + 2, 1, 2, argb(0xFF140D18L))
        // Crisp sparkle highlight dot
        buf.set(x + 2, y + 1, argb(0xFFFFFFFFL))
        // Lower lid shadow
        buf.hline(x + 1, x + 5, y + 4, argb(0xFF9E6E5BL))
    }

    private fun buildDogPortrait(look: CharacterLook): ImageBitmap {
        val buf = PixelBuffer(72, 88)
        val ink = argb(0xFF22101AL)
        // Chest & shoulders
        buf.ellipse(36f, 68f, 22f, 20f, look.skin)
        buf.ellipse(36f, 66f, 15f, 12f, look.suit)
        // Collar
        buf.roundRect(22, 54, 28, 7, 3, look.tie)
        buf.rect(33, 59, 6, 6, argb(0xFFE0B341L)) // Gold tag!
        // Floppy ears
        buf.ellipse(18f, 40f, 8f, 16f, look.hairShadow)
        buf.ellipse(54f, 40f, 8f, 16f, look.hair)
        // Head
        buf.ellipse(36f, 36f, 18f, 17f, look.hair)
        buf.ellipse(36f, 40f, 13f, 13f, look.skin)
        buf.rect(34, 21, 4, 14, look.skinHighlight)
        // Eyes
        buf.rect(26, 34, 5, 5, ink)
        buf.rect(41, 34, 5, 5, ink)
        buf.set(27, 35, argb(0xFFFFFFFFL))
        buf.set(42, 35, argb(0xFFFFFFFFL))
        // Nose & happy smile
        buf.ellipse(36f, 44f, 4.5f, 3f, ink)
        buf.set(35, 43, argb(0xFF5A5258L))
        buf.line(32, 48, 36, 50, ink)
        buf.line(40, 48, 36, 50, ink)
        buf.applyOutline(ink)
        return buf.toImageBitmap()
    }
}
