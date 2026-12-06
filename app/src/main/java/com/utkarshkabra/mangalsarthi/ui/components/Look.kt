@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.utkarshkabra.mangalsarthi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarshkabra.mangalsarthi.data.Person
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.i18n.Fmt
import com.utkarshkabra.mangalsarthi.i18n.S
import com.utkarshkabra.mangalsarthi.i18n.Strings
import com.utkarshkabra.mangalsarthi.i18n.skinName
import com.utkarshkabra.mangalsarthi.ui.theme.Skin
import java.text.BreakIterator
import java.time.LocalTime

// ---------------- Avatars ----------------

private val avatarColors = listOf(
    0xFFC2185B, 0xFF1565C0, 0xFF2E7D32, 0xFFEF6C00, 0xFF6A1B9A, 0xFF00838F, 0xFF5D4037, 0xFFAD1457, 0xFF283593,
).map { Color(it) }

/** First letter of a name, keeping Devanagari vowel signs with it ("रा" for राजेश). */
fun initialOf(name: String): String {
    val t = name.trim()
    if (t.isEmpty()) return "?"
    val it = BreakIterator.getCharacterInstance()
    it.setText(t)
    val end = it.next()
    return t.substring(0, if (end == BreakIterator.DONE || end <= 0) 1 else end).uppercase()
}

/** The same person always gets the same colour. */
fun avatarColor(key: String): Color = avatarColors[(key.hashCode() and 0x7fffffff) % avatarColors.size]

@Composable
fun Avatar(name: String, key: String, size: Dp = 36.dp, ring: Boolean = false, muted: Boolean = false) {
    val bg = if (muted) MaterialTheme.colorScheme.outlineVariant else avatarColor(key)
    val fg = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
    Box(
        Modifier
            .size(size)
            .then(if (ring) Modifier.border(2.dp, MaterialTheme.colorScheme.surface, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initialOf(name),
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            style = LocalTextStyle.current.copy(
                fontSize = (size.value * 0.42f).sp,
                lineHeight = (size.value * 0.5f).sp,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
            ),
        )
    }
}

/** Overlapping circles for the people on a duty, with "+3" when there are more. */
@Composable
fun AvatarStack(people: List<Person>, max: Int = 3, size: Dp = 30.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy((-9).dp), verticalAlignment = Alignment.CenterVertically) {
        people.take(max).forEach { Avatar(it.name, it.id, size, ring = true) }
        val more = people.size - max
        if (more > 0) {
            Box(
                Modifier.size(size).border(2.dp, MaterialTheme.colorScheme.surface, CircleShape).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "+$more",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    style = LocalTextStyle.current.copy(
                        fontSize = (size.value * 0.36f).sp,
                        lineHeight = (size.value * 0.45f).sp,
                        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
                    ),
                )
            }
        }
    }
}

// ---------------- Small pieces ----------------

/** A rounded label, optionally with an icon: "2 ड्यूटी", "अभी कोई नहीं", an event name. */
@Composable
fun Pill(
    text: String,
    color: Color = MaterialTheme.colorScheme.secondaryContainer,
    textColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        color = color,
        shape = RoundedCornerShape(50),
        modifier = if (onClick != null) Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick) else Modifier,
    ) {
        Row(
            Modifier.padding(start = if (icon != null) 8.dp else 10.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text,
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun WarnPill(text: String, icon: ImageVector? = null, onClick: (() -> Unit)? = null) =
    Pill(text, MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, icon, onClick)

@Composable
fun OkPill(text: String) = Pill(text, Color(0xFFE2F2E3), Color(0xFF2E7D32), Icons.Default.Check)

/** A coloured rounded square with a white icon, used for events and vendors. */
@Composable
fun IconBadge(icon: ImageVector, color: Color, size: Dp = 40.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(color),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.55f))
    }
}

/** A round tinted button, for call and WhatsApp next to a person or vendor. */
@Composable
fun RoundAction(icon: ImageVector, description: String, tint: Color, size: Dp = 40.dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(CircleShape).background(tint.copy(alpha = 0.13f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

/** "7:00" large and "शाम" / "PM" small, for the time column of a card. */
fun timeParts(t: LocalTime, s: Strings): Pair<String, String> {
    val parts = Fmt.time(t, s).split(" ").filter { it.isNotBlank() }
    val big = parts.firstOrNull { ':' in it } ?: return Fmt.time(t, s) to ""
    return big to parts.filter { it != big }.joinToString(" ")
}

// ---------------- Colours and icons by kind ----------------

data class Look(val color: Color, val icon: ImageVector)

private fun String.hasAny(vararg words: String): Boolean {
    val l = lowercase()
    return words.any { l.contains(it) }
}

/** A colour and icon for an event from its name: मायरा pink, संगीत purple, भोजन orange… */
fun eventLook(name: String, fallback: Color): Look = when {
    name.hasAny("मायरा", "माहेरा", "mayra", "mahera", "भात") -> Look(Color(0xFFC2185B), Icons.Default.Redeem)
    name.hasAny("हल्दी", "हळद", "हलदी", "haldi") -> Look(Color(0xFFD99A00), Icons.Default.WbSunny)
    name.hasAny("मेहंदी", "मेंहदी", "मेहेंदी", "मेंदी", "mehndi", "mehendi") -> Look(Color(0xFF3E8E41), Icons.Default.Spa)
    name.hasAny("संगीत", "sangeet", "sangit", "गीत", "गरबा", "dance") -> Look(Color(0xFF6A1B9A), Icons.Default.MusicNote)
    name.hasAny("भोजन", "हलवाई", "जेवण", "खाना", "नाश्ता", "bhojan", "food", "lunch", "dinner", "breakfast") ->
        Look(Color(0xFFE65100), Icons.Default.Restaurant)
    name.hasAny("ठहर", "कमर", "निवास", "guest", "room", "stay") -> Look(Color(0xFF00838F), Icons.Default.Hotel)
    name.hasAny("घोड़ी", "घोडी", "बिंदोरी", "बिनौरी", "बन्ना", "निकासी", "बारात", "बरात", "वरात", "ghodi", "baraat", "barat") ->
        Look(Color(0xFF8D5524), Icons.Default.Celebration)
    name.hasAny("स्वागत", "रिसेप्शन", "reception", "welcome") -> Look(Color(0xFF1565C0), Icons.Default.Groups)
    name.hasAny("विदाई", "पाठवणी", "vidai", "bidai") -> Look(Color(0xFF5D4037), Icons.Default.DirectionsCar)
    name.hasAny("फेरे", "विवाह", "लग्न", "शादी", "पाणिग्रहण", "phere", "fere", "wedding", "marriage") ->
        Look(fallback, Icons.Default.Favorite)
    name.hasAny(
        "पूजा", "पूजन", "गणेश", "विनायक", "सत्यनारायण", "हवन", "मूंग", "कुंकुम", "घृत", "चाक", "बत्तीसी",
        "तिलक", "कलश", "puja", "pooja", "havan", "tilak",
    ) -> Look(Color(0xFFB7791F), Icons.Default.LocalFireDepartment)
    else -> Look(fallback, Icons.Default.Event)
}

/** A colour and icon for a vendor from its category. */
fun vendorLook(category: String, fallback: Color): Look = when {
    category.hasAny("एंकर", "anchor") -> Look(Color(0xFF6A1B9A), Icons.Default.Mic)
    category.hasAny("पंडित", "महाराज", "पुरोहित", "गुरुजी", "pandit", "priest") -> Look(Color(0xFFB7791F), Icons.Default.LocalFireDepartment)
    category.hasAny("फोटो", "वीडियो", "विडियो", "फ़ोटो", "photo", "video", "camera") -> Look(Color(0xFF1565C0), Icons.Default.PhotoCamera)
    category.hasAny("ढोल", "बैंड", "बाजे", "बाजा", "डीजे", "dj", "band", "dhol", "music", "शहनाई") -> Look(Color(0xFF2E7D32), Icons.Default.MusicNote)
    category.hasAny("हलवाई", "केटर", "खाना", "भोजन", "cater", "cook", "food") -> Look(Color(0xFFE65100), Icons.Default.Restaurant)
    category.hasAny("घोड़ी", "घोडी", "ghodi", "horse") -> Look(Color(0xFF8D5524), Icons.Default.Celebration)
    category.hasAny("फूल", "माला", "फुल", "flower", "florist") -> Look(Color(0xFFC2185B), Icons.Default.LocalFlorist)
    category.hasAny("फेटे", "साफा", "फेटा", "कपड़े", "safa", "cloth", "tailor") -> Look(Color(0xFF00838F), Icons.Default.Checkroom)
    category.hasAny("लाइट", "बिजली", "light", "electric") -> Look(Color(0xFFD99A00), Icons.Default.Lightbulb)
    category.hasAny("गाड़ी", "गाडी", "बस", "car", "bus", "taxi", "transport") -> Look(Color(0xFF5D4037), Icons.Default.DirectionsCar)
    category.hasAny("टेंट", "मंडप", "डेकोर", "सजावट", "tent", "decor", "mandap") -> Look(Color(0xFF283593), Icons.Default.Celebration)
    else -> Look(fallback, Icons.Default.Storefront)
}

// ---------------- Colour skin picker ----------------

/** Three colour choices; used on the first screen and in Settings. */
@Composable
fun SkinPicker() {
    val s = S
    val profile by Prefs.profile.collectAsState()
    val current = Skin.of(profile.skin)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Skin.entries.forEach { k ->
            val selected = k == current
            Column(
                Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        if (selected) 2.5.dp else 1.dp,
                        if (selected) k.primary else MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(18.dp),
                    )
                    .background(k.tint)
                    .clickable { Prefs.save(profile.copy(skin = k.code)) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(k.primary), contentAlignment = Alignment.Center) {
                    if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    else Box(Modifier.size(14.dp).clip(CircleShape).background(k.accent))
                }
                Text(
                    s.skinName(k),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = k.deep,
                )
            }
        }
    }
}
