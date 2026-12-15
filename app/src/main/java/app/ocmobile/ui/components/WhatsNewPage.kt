package app.ocmobile.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ocmobile.ui.theme.Ic
import app.ocmobile.ui.theme.Mo
import app.ocmobile.ui.theme.Oc
import app.ocmobile.ui.theme.rememberMotionEnabled
import kotlinx.coroutines.launch

/** One thing a version brought: an icon, a short name and a line saying what it does for you. */
class Feature(val icon: ImageVector, val title: String, val text: String)

/** The features of each version for [WhatsNewPage]; older versions only have plain lines in WhatsNew.notes. */
object WhatsNewFeatures {
    val byVersion: Map<String, List<Feature>> by lazy {
        mapOf(
            "0.0.3 beta-7" to listOf(
                Feature(Ic.Drive, "Storage", "See what takes space and clear it in one tap. cl0udly tells you when it grows past 3 GB"),
                Feature(Ic.Back, "Back follows your finger", "Swipe back and the screen moves with you, the previous one shows underneath"),
                Feature(Ic.Menu, "A new side menu", "Bigger sections, chats below, a new chat, search and settings under the thumb"),
                Feature(Ic.Folder, "Files and Terminal", "Look through everything in Ubuntu and run commands yourself, in OpenCode settings"),
                Feature(Ic.Clock, "Questions don't stall a task", "No answer in 10 minutes and the agent picks the best option itself"),
                Feature(Ic.Sparkle, "Save to memory", "From a chat's menu, whenever you want, not only when the agent decides"),
                Feature(Ic.Check, "Fixes", "Photo crop, big files, archivers in the file picker, files when editing a message, buttons on previewed sites"),
            ),
        )
    }
}

/** "What's new" opened by hand from About: shows the newest version's page again. */
object WhatsNewUi { var open by androidx.compose.runtime.mutableStateOf(false) }

/**
 * What's new after an update, as a page of its own like in the big apps: a large title, the features rising in
 * one after another, each with its icon on a tile, and one button at the bottom. Replaces the old small card.
 */
@Composable
fun WhatsNewPage(version: String, features: List<Feature>, onDone: () -> Unit) {
    val c = Oc.c
    val scope = rememberCoroutineScope()
    val motion = rememberMotionEnabled()
    val enter = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(Mo.SCREEN, easing = Mo.Out)) }
    fun close() = scope.launch { if (motion) enter.animateTo(0f, tween(Mo.SMALL, easing = Mo.Out)); onDone() }
    BackHandler { close() }
    Box(
        Modifier.fillMaxSize().graphicsLayer { alpha = enter.value }.background(c.bg)
            .clickable(remember { MutableInteractionSource() }, null) {},
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 56.dp, bottom = 140.dp)
                .graphicsLayer { translationY = (1f - enter.value) * 24.dp.toPx() },
        ) {
            Txt("cl0udly $version", Modifier.riseIn(0), size = 15.sp, color = c.textDim, raw = true)
            Spacer(Modifier.height(6.dp))
            Txt("What's new", Modifier.riseIn(0), size = 36.sp, weight = FontWeight.SemiBold)
            Spacer(Modifier.height(30.dp))
            features.forEachIndexed { i, f ->
                Row(Modifier.fillMaxWidth().padding(bottom = 22.dp).riseIn(i + 1, 14.dp)) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(c.surface), contentAlignment = Alignment.Center) {
                        Ico(f.icon, tint = c.text, size = 24.dp)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f).padding(top = 2.dp)) {
                        Txt(f.title, size = 17.sp, weight = FontWeight.SemiBold, lineHeight = 22.sp)
                        Spacer(Modifier.height(3.dp))
                        Txt(f.text, size = 15.sp, color = c.textDim, lineHeight = 21.sp)
                    }
                }
            }
        }
        // the button stays at the thumb, the list fades out under it on the page's own color
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(0f to c.bg.copy(alpha = 0f), 0.35f to c.bg, 1f to c.bg))
                .navigationBarsPadding().padding(start = 24.dp, end = 24.dp, top = 36.dp, bottom = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Pill("Continue", { close() }, Modifier.widthIn(max = 512.dp).fillMaxWidth().riseIn(features.size + 1))
        }
    }
}
