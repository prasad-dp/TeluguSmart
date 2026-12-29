package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MockCanvas = Color(0xFF0D1322)
private val MockStrip = Color(0xFF131C2E)
private val MockKey = Color(0xFF1E293B)
private val MockKeySpecial = Color(0xFF162032)
private val MockKeyBorder = Color(0x3D10B981)
private val MockEmerald = Color(0xFF059669)
private val MockMint = Color(0xFF34D399)
private val MockText = Color(0xFFF8FAFC)
private val MockMuted = Color(0xFF94A3B8)

/**
 * Pixel-perfect Mini Key for Keyboard Mockup Cards.
 * Disables Android font padding so tall Telugu glyphs sit dead-center without clipped tips.
 */
@Composable
fun MiniMockupKey(
    text: String,
    subscript: String? = null,
    modifier: Modifier = Modifier,
    isDarkKey: Boolean = false,
    isAccentKey: Boolean = false,
    textColor: Color = when {
        isAccentKey -> Color.White
        isDarkKey -> MockMint
        else -> MockText
    },
    fontSize: Float = 6.2f
) {
    val keyBg = when {
        isAccentKey -> MockEmerald
        isDarkKey -> MockKeySpecial
        else -> MockKey
    }
    Box(
        modifier = modifier
            .height(14.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(keyBg)
            .border(0.4.dp, MockKeyBorder, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (subscript != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = subscript,
                    fontSize = 3.6.sp,
                    color = MockMuted,
                    style = TextStyle(
                        lineHeight = 4.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 1.5.dp, top = 0.8.dp)
                )
                Text(
                    text = text,
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    style = TextStyle(
                        lineHeight = (fontSize + 1.5f).sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        } else {
            Text(
                text = text,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    lineHeight = (fontSize + 1.8f).sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }
    }
}

/**
 * 1. Transliteration (Tenglish -> తెలుగు) Mockup
 */
@Composable
fun TranslitMockup(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MockCanvas)
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TeluguSmart Pill Suggestion Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(MockStrip, RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MockMint, modifier = Modifier.size(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(MockEmerald, RoundedCornerShape(999.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        "అలాగే",
                        fontSize = 5.8.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                    )
                }
                Text(
                    "ఆలాగే",
                    fontSize = 5.5.sp,
                    color = MockMuted,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )
                Text(
                    "అలగే",
                    fontSize = 5.5.sp,
                    color = MockMuted,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )
            }
            Icon(Icons.Default.Mic, contentDescription = null, tint = MockMint, modifier = Modifier.size(7.5.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                listOf(
                    "Q" to "1", "W" to "2", "E" to "3", "R" to "4", "T" to "5",
                    "Y" to "6", "U" to "7", "I" to "8", "O" to "9", "P" to "0"
                ).forEach { (k, sub) ->
                    MiniMockupKey(text = k, subscript = sub, modifier = Modifier.weight(1f))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(1.2.dp)
            ) {
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { k ->
                    MiniMockupKey(text = k, modifier = Modifier.weight(1f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                MiniMockupKey(text = "⇧", modifier = Modifier.weight(1.3f), isDarkKey = true, fontSize = 6.5f)
                listOf("Z", "X", "C", "V", "B", "N", "M").forEach { k ->
                    MiniMockupKey(text = k, modifier = Modifier.weight(1f))
                }
                MiniMockupKey(text = "⌫", modifier = Modifier.weight(1.3f), isDarkKey = true, fontSize = 6.5f)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                MiniMockupKey(text = "?123", modifier = Modifier.weight(1.2f), isDarkKey = true, fontSize = 4.8f)
                MiniMockupKey(text = ",", modifier = Modifier.weight(0.8f), isDarkKey = true)
                MiniMockupKey(text = "తె", modifier = Modifier.weight(1f), isDarkKey = true, fontSize = 5.8f)
                Box(
                    modifier = Modifier
                        .weight(3.5f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MockKey)
                        .border(0.4.dp, MockKeyBorder, RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "TeluguSmart",
                        fontSize = 4.5.sp,
                        color = MockMint,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                    )
                }
                MiniMockupKey(text = ".", modifier = Modifier.weight(0.8f), isDarkKey = true)
                MiniMockupKey(text = "↵", modifier = Modifier.weight(1.2f), isAccentKey = true, fontSize = 6.5f)
            }
        }
    }
}

/**
 * 2. English Keyboard Mockup
 */
@Composable
fun EnglishMockup(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MockCanvas)
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(MockStrip, RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MockMint, modifier = Modifier.size(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Smart", fontSize = 5.8.sp, color = MockMint, fontWeight = FontWeight.Bold, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
                Text("Quick", fontSize = 5.5.sp, color = MockMuted, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
                Text("Clean", fontSize = 5.5.sp, color = MockMuted, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
            }
            Icon(Icons.Default.Mic, contentDescription = null, tint = MockMint, modifier = Modifier.size(7.5.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                listOf(
                    "Q" to "1", "W" to "2", "E" to "3", "R" to "4", "T" to "5",
                    "Y" to "6", "U" to "7", "I" to "8", "O" to "9", "P" to "0"
                ).forEach { (k, sub) ->
                    MiniMockupKey(text = k, subscript = sub, modifier = Modifier.weight(1f))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(1.2.dp)
            ) {
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { k ->
                    MiniMockupKey(text = k, modifier = Modifier.weight(1f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                MiniMockupKey(text = "⇧", modifier = Modifier.weight(1.3f), isDarkKey = true, fontSize = 6.5f)
                listOf("Z", "X", "C", "V", "B", "N", "M").forEach { k ->
                    MiniMockupKey(text = k, modifier = Modifier.weight(1f))
                }
                MiniMockupKey(text = "⌫", modifier = Modifier.weight(1.3f), isDarkKey = true, fontSize = 6.5f)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                MiniMockupKey(text = "?123", modifier = Modifier.weight(1.2f), isDarkKey = true, fontSize = 4.8f)
                MiniMockupKey(text = ",", modifier = Modifier.weight(0.8f), isDarkKey = true)
                MiniMockupKey(text = "తె", modifier = Modifier.weight(1f), isDarkKey = true, fontSize = 5.8f)
                Box(
                    modifier = Modifier
                        .weight(3.5f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MockKey)
                        .border(0.4.dp, MockKeyBorder, RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "English (US)",
                        fontSize = 4.5.sp,
                        color = MockMuted,
                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                    )
                }
                MiniMockupKey(text = ".", modifier = Modifier.weight(0.8f), isDarkKey = true)
                MiniMockupKey(text = "↵", modifier = Modifier.weight(1.2f), isAccentKey = true, fontSize = 6.5f)
            }
        }
    }
}

/**
 * 3. Handwriting Canvas Mockup
 */
@Composable
fun HandwritingMockup(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MockCanvas)
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(MockStrip, RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MockMint, modifier = Modifier.size(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("అలాగే", fontSize = 5.8.sp, color = MockMint, fontWeight = FontWeight.Bold, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
                Text("అమ్మ", fontSize = 5.5.sp, color = MockMuted, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
            }
            Icon(Icons.Default.Mic, contentDescription = null, tint = MockMint, modifier = Modifier.size(7.5.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 2.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MockStrip)
                .border(0.5.dp, MockKeyBorder, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "అ",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MockMint,
                        style = TextStyle(
                            lineHeight = 24.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(MockEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(3.5.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Draw Telugu letters here",
                    fontSize = 6.sp,
                    color = MockMuted,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )
            }

            MiniMockupKey(
                text = "⌫",
                isDarkKey = true,
                fontSize = 6.5f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 4.dp, bottom = 4.dp)
                    .size(width = 16.dp, height = 14.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(1.2.dp)
        ) {
            MiniMockupKey(text = "?123", modifier = Modifier.weight(1.2f), isDarkKey = true, fontSize = 4.8f)
            MiniMockupKey(text = ",", modifier = Modifier.weight(0.8f), isDarkKey = true)
            MiniMockupKey(text = "EN", modifier = Modifier.weight(1.1f), isDarkKey = true, fontSize = 5f)
            Box(
                modifier = Modifier
                    .weight(3.2f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MockKey)
                    .border(0.4.dp, MockKeyBorder, RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "TeluguSmart",
                    fontSize = 4.5.sp,
                    color = MockMint,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )
            }
            MiniMockupKey(text = ".", modifier = Modifier.weight(0.8f), isDarkKey = true)
            MiniMockupKey(text = "↵", modifier = Modifier.weight(1.2f), isAccentKey = true, fontSize = 6.5f)
        }
    }
}

/**
 * 4. Varnamala (Native Telugu Matrix) Mockup — crisp centering without clipped glyphs
 */
@Composable
fun VarnamalaMockup(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MockCanvas)
            .padding(horizontal = 3.dp, vertical = 2.5.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(13.dp)
                .background(MockStrip, RoundedCornerShape(4.dp))
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MockMint, modifier = Modifier.size(6.5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("అలాగే", fontSize = 5.4.sp, color = MockMint, fontWeight = FontWeight.Bold, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
                Text("ఆలాగే", fontSize = 5.2.sp, color = MockMuted, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
                Text("అలగే", fontSize = 5.2.sp, color = MockMuted, style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)))
            }
            Icon(Icons.Default.Mic, contentDescription = null, tint = MockMint, modifier = Modifier.size(7.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(1.2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.8.dp)) {
                listOf("అ", "ఆ", "ఇ", "ఈ", "ఉ", "ఊ", "ఋ", "ఎ", "ఏ", "ఐ").forEach { k ->
                    MiniMockupKey(text = k, isDarkKey = true, fontSize = 5.3f, modifier = Modifier.weight(1f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.8.dp)) {
                listOf(
                    "ఒ" to true, "ఓ" to true, "ఔ" to true, "ం" to true, "ః" to true,
                    "క" to false, "ఖ" to false, "గ" to false, "ఘ" to false, "చ" to false
                ).forEach { (k, isDark) ->
                    MiniMockupKey(text = k, isDarkKey = isDark, fontSize = 5.3f, modifier = Modifier.weight(1f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.8.dp)) {
                listOf("ఛ", "జ", "ఝ", "ట", "ఠ", "డ", "ఢ", "ణ", "త", "థ").forEach { k ->
                    MiniMockupKey(text = k, isDarkKey = false, fontSize = 5.3f, modifier = Modifier.weight(1f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.8.dp)) {
                listOf("ద", "ధ", "న", "ప", "ఫ", "బ", "భ", "మ", "య", "ర").forEach { k ->
                    MiniMockupKey(text = k, isDarkKey = false, fontSize = 5.3f, modifier = Modifier.weight(1f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.8.dp)) {
                listOf("ల", "వ", "ళ", "శ", "ష", "స", "హ", "్", "ా").forEach { k ->
                    MiniMockupKey(text = k, isDarkKey = false, fontSize = 5.3f, modifier = Modifier.weight(1f))
                }
                MiniMockupKey(text = "⌫", isDarkKey = true, fontSize = 5.5f, modifier = Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.8.dp)) {
                MiniMockupKey(text = "?123", modifier = Modifier.weight(1.1f), isDarkKey = true, fontSize = 4.3f)
                MiniMockupKey(text = "EN", modifier = Modifier.weight(1.1f), isDarkKey = true, fontSize = 4.5f)
                Box(
                    modifier = Modifier
                        .weight(3.8f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MockKey)
                        .border(0.4.dp, MockKeyBorder, RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "తెలుగు",
                        fontSize = 4.8.sp,
                        color = MockMint,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                    )
                }
                MiniMockupKey(text = ".", modifier = Modifier.weight(0.7f), isDarkKey = true)
                MiniMockupKey(text = "↵", modifier = Modifier.weight(1.1f), isAccentKey = true, fontSize = 6f)
            }
        }
    }
}

/**
 * 5. Voice Typing Mockup
 */
@Composable
fun VoiceMockup(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MockCanvas)
            .padding(horizontal = 4.dp, vertical = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(15.dp)
                    .background(MockStrip, RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = MockMuted,
                    modifier = Modifier.size(8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MockEmerald)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            "తెలుగు",
                            fontSize = 4.8.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                        )
                    }
                    Text(
                        "English",
                        fontSize = 4.8.sp,
                        color = MockMuted,
                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                    )
                }

                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = MockMint,
                    modifier = Modifier.size(8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                    listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P").forEach { k ->
                        MiniMockupKey(text = k, textColor = Color(0xFF475569), modifier = Modifier.weight(1f))
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.2.dp)
                ) {
                    listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { k ->
                        MiniMockupKey(text = k, textColor = Color(0xFF475569), modifier = Modifier.weight(1f))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.2.dp)) {
                    listOf("Z", "X", "C", "V", "B", "N", "M").forEach { k ->
                        MiniMockupKey(text = k, textColor = Color(0xFF475569), modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(38.dp)
                .clip(CircleShape)
                .background(MockEmerald)
                .border(1.5.dp, MockMint, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Microphone",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
