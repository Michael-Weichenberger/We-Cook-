package com.example.wecook.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.wecook.ui.theme.Brand

/** Der Grund der App: fast schwarz, mit dem Glühen von Glut, Kupfer und etwas Kräutergrün. */
@Composable
fun Atmosphere(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .background(Brand.Night)
            .drawBehind {
                fun light(color: Color, x: Float, y: Float, radius: Float) {
                    val center = Offset(size.width * x, size.height * y)
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(color, Color.Transparent),
                            center = center,
                            radius = size.width * radius,
                        ),
                    )
                }
                light(Brand.Ember.copy(alpha = 0.50f), 0.95f, 0.02f, 1.05f)
                light(Brand.CopperBottom.copy(alpha = 0.26f), -0.05f, 0.34f, 0.95f)
                light(Brand.Herb.copy(alpha = 0.30f), 1.05f, 0.80f, 0.95f)
            },
    )
}

private val GlassRim = Brush.linearGradient(listOf(Color(0x55FFFFFF), Color(0x12FFFFFF)))

/** Eine Fläche aus rauchigem Glas: oben etwas heller, mit feinem Lichtrand. */
fun Modifier.glass(shape: Shape, strength: Float = 1f): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.12f * strength), Color.White.copy(alpha = 0.045f * strength)),
        ),
    )
    .border(1.dp, GlassRim, shape)

/** Ein feiner Lichtrand um ein Foto oder eine Karte. */
fun Modifier.rim(shape: Shape): Modifier = border(1.dp, GlassRim, shape)

/** Der Knopf für die Hauptaktion: Pille im Kupferverlauf mit warmem Schein. */
@Composable
fun CopperButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .shadow(18.dp, CircleShape, ambientColor = Brand.CopperBottom, spotColor = Brand.CopperBottom)
            .clip(CircleShape)
            .background(Brand.CopperBrush)
            .border(1.dp, Color.White.copy(alpha = 0.40f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 54.dp)
            .padding(horizontal = 26.dp, vertical = 14.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = Brand.OnCopper)
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = Brand.OnCopper)
    }
}

/** Der zweite Knopf: Pille aus Glas. */
@Composable
fun GlassButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .glass(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 54.dp)
            .padding(horizontal = 26.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = Brand.Text)
    }
}

/** Eine Überschrift, deren betontes Ende im Kupferverlauf steht. */
@Composable
fun AccentTitle(
    lead: String,
    accent: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.displaySmall,
) {
    Text(
        text = buildAnnotatedString {
            append(lead)
            withStyle(SpanStyle(brush = Brand.CopperBrush)) { append(accent) }
        },
        modifier = modifier,
        style = style,
        color = Brand.Text,
    )
}

/** Ein kleines Schild aus Glas, zum Beispiel für eine Anzahl. */
@Composable
fun Chip(text: String, modifier: Modifier = Modifier, color: Color = Brand.Copper) {
    Text(
        text = text,
        modifier = modifier
            .glass(CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium,
        color = color,
    )
}
