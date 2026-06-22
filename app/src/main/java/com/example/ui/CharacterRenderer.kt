package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

enum class CharacterMood {
    HAPPY,
    FREEZING,
    SWEATY,
    COOL,
    RICH
}

@Composable
fun WeahtyCharacter(
    equippedHat: String,
    equippedFace: String,
    equippedTorso: String,
    equippedHandheld: String,
    mood: CharacterMood,
    modifier: Modifier = Modifier,
    animationProgress: Float = 0f // Can be used for idle breathing/bobbing!
) {
    Canvas(modifier = modifier.size(180.dp)) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        
        // Idle breathing effect - subtle vertical bobbing
        val bobValue = sin(animationProgress * Math.PI.toFloat() * 2f) * 4.dp.toPx()
        val centerY = (height / 2f) + bobValue
        
        val baseRadius = width * 0.28f
        
        // Let's decide background color / body color based on mood
        val bodyColor = when (mood) {
            CharacterMood.HAPPY -> Color(0xFFCEE5FF)  // Peaceful pastel blue
            CharacterMood.FREEZING -> Color(0xFFA0D8EF) // Icy cyan-blue
            CharacterMood.SWEATY -> Color(0xFFFFAE93)   // Sweaty pastel orange-red
            CharacterMood.COOL -> Color(0xFFE2D6FF)     // Chill lavender purple
            CharacterMood.RICH -> Color(0xFFFFF2D1)     // Golden shiny cream
        }
        
        val outlineColor = Color(0xFF2C3E50)
        val strokeWidth = 5.dp.toPx()
        
        // 1. SHADOW (ambient occlusion under the feet)
        drawOval(
            color = Color(0x3B2C3E50),
            topLeft = Offset(centerX - baseRadius * 1.1f, (height / 2f) + baseRadius * 0.85f),
            size = Size(baseRadius * 2.2f, baseRadius * 0.35f)
        )
        
        // 2. MAIN BODY (Cute marshmallow / squishy blob body)
        // Body shape is a rounded rect that looks squishy
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(centerX - baseRadius, centerY - baseRadius),
            size = Size(baseRadius * 2f, baseRadius * 2f),
            cornerRadius = CornerRadius(baseRadius * 0.75f, baseRadius * 0.75f)
        )
        // Outer outline of body
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(centerX - baseRadius, centerY - baseRadius),
            size = Size(baseRadius * 2f, baseRadius * 2f),
            cornerRadius = CornerRadius(baseRadius * 0.75f, baseRadius * 0.75f),
            style = Stroke(width = strokeWidth)
        )
        
        // 3. TORSO CLOTHES (Hawaii shirt, raincoat, bowtie, gold chain, scarf)
        when (equippedTorso) {
            "cloth_raincoat" -> {
                // Shiny yellow slicker covering bottom half of body
                val coatTopY = centerY + baseRadius * 0.1f
                val path = Path().apply {
                    moveTo(centerX - baseRadius, coatTopY)
                    lineTo(centerX + baseRadius, coatTopY)
                    lineTo(centerX + baseRadius - 2.dp.toPx(), centerY + baseRadius)
                    lineTo(centerX - baseRadius + 2.dp.toPx(), centerY + baseRadius)
                    close()
                }
                drawPath(path, Color(0xFFF1C40F)) // Bright yellow raincoat
                drawPath(path, outlineColor, style = Stroke(width = strokeWidth))
                
                // Draw raincoat center seam and cute tiny black buttons
                drawLine(
                    color = outlineColor,
                    start = Offset(centerX, coatTopY),
                    end = Offset(centerX, centerY + baseRadius),
                    strokeWidth = strokeWidth * 0.7f
                )
                drawCircle(outlineColor, radius = 5.dp.toPx(), center = Offset(centerX, coatTopY + baseRadius * 0.3f))
                drawCircle(outlineColor, radius = 5.dp.toPx(), center = Offset(centerX, coatTopY + baseRadius * 0.6f))
            }
            "cloth_hawaii" -> {
                // Blue beachy shirt
                val shirtTopY = centerY + baseRadius * 0.15f
                val path = Path().apply {
                    moveTo(centerX - baseRadius, shirtTopY)
                    lineTo(centerX + baseRadius, shirtTopY)
                    lineTo(centerX + baseRadius - 2.dp.toPx(), centerY + baseRadius)
                    lineTo(centerX - baseRadius + 2.dp.toPx(), centerY + baseRadius)
                    close()
                }
                drawPath(path, Color(0xFF3498DB)) // Hawaiian Blue
                drawPath(path, outlineColor, style = Stroke(width = strokeWidth))
                
                // Small hibiscus printed patterns (white/pink dots)
                drawCircle(Color(0xFFFF8A80), radius = 6.dp.toPx(), center = Offset(centerX - baseRadius * 0.5f, shirtTopY + baseRadius * 0.4f))
                drawCircle(Color.White, radius = 4.dp.toPx(), center = Offset(centerX - baseRadius * 0.5f, shirtTopY + baseRadius * 0.4f))
                
                drawCircle(Color(0xFFFFE082), radius = 6.dp.toPx(), center = Offset(centerX + baseRadius * 0.4f, shirtTopY + baseRadius * 0.3f))
                drawCircle(Color.White, radius = 4.dp.toPx(), center = Offset(centerX + baseRadius * 0.4f, shirtTopY + baseRadius * 0.3f))
                
                // V-neck lines
                val collarPath = Path().apply {
                    moveTo(centerX - baseRadius * 0.4f, shirtTopY)
                    lineTo(centerX, shirtTopY + baseRadius * 0.3f)
                    lineTo(centerX + baseRadius * 0.4f, shirtTopY)
                }
                drawPath(collarPath, outlineColor, style = Stroke(width = strokeWidth * 0.8f))
            }
            "cloth_bowtie" -> {
                // Cute bright red dandy bowtie
                val knotCenter = Offset(centerX, centerY + baseRadius * 0.35f)
                val bowtiePath = Path().apply {
                    // Left bow
                    moveTo(knotCenter.x, knotCenter.y)
                    lineTo(knotCenter.x - baseRadius * 0.4f, knotCenter.y - baseRadius * 0.2f)
                    lineTo(knotCenter.x - baseRadius * 0.4f, knotCenter.y + baseRadius * 0.2f)
                    close()
                    // Right bow
                    moveTo(knotCenter.x, knotCenter.y)
                    lineTo(knotCenter.x + baseRadius * 0.4f, knotCenter.y - baseRadius * 0.2f)
                    lineTo(knotCenter.x + baseRadius * 0.4f, knotCenter.y + baseRadius * 0.2f)
                    close()
                }
                drawPath(bowtiePath, Color(0xFFE74C3C)) // Red Bow
                drawPath(bowtiePath, outlineColor, style = Stroke(width = strokeWidth * 0.8f))
                drawCircle(Color(0xFFC0392B), radius = 8.dp.toPx(), center = knotCenter)
                drawCircle(outlineColor, radius = 8.dp.toPx(), center = knotCenter, style = Stroke(width = strokeWidth * 0.8f))
            }
            "cloth_goldchain" -> {
                // Shiny luxury golden double loop chain
                val chainCenter = Offset(centerX, centerY + baseRadius * 0.3f)
                drawArc(
                    color = Color(0xFFF1C40F),
                    startAngle = 10f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(centerX - baseRadius * 0.6f, centerY + baseRadius * 0.05f),
                    size = Size(baseRadius * 1.2f, baseRadius * 0.45f),
                    style = Stroke(width = strokeWidth * 0.9f)
                )
                // Outstanding dollar pendant
                val pY = centerY + baseRadius * 0.5f
                drawCircle(Color(0xFFF39C12), radius = 10.dp.toPx(), center = Offset(centerX, pY))
                drawCircle(outlineColor, radius = 10.dp.toPx(), center = Offset(centerX, pY), style = Stroke(width = strokeWidth * 0.7f))
                // Tiny $ symbol details
                drawLine(outlineColor, Offset(centerX, pY - 6.dp.toPx()), Offset(centerX, pY + 6.dp.toPx()), strokeWidth * 0.4f)
            }
            "cloth_scarf" -> {
                // Winter striped cozy scarf (red and white stripes wrapping around neck)
                val scarfY = centerY + baseRadius * 0.25f
                val scarfHeight = baseRadius * 0.35f
                // Main wrap
                drawRoundRect(
                    color = Color(0xFFE74C3C),
                    topLeft = Offset(centerX - baseRadius * 0.95f, scarfY),
                    size = Size(baseRadius * 1.9f, scarfHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(centerX - baseRadius * 0.95f, scarfY),
                    size = Size(baseRadius * 1.9f, scarfHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(width = strokeWidth)
                )
                // White stripes
                for (i in 0..5) {
                    val stepOffset = baseRadius * 1.9f * (i / 6f) - baseRadius * 0.95f + 8.dp.toPx()
                    if (i % 2 == 1 && stepOffset < baseRadius * 0.8f) {
                        drawRect(
                            color = Color.White,
                            topLeft = Offset(centerX + stepOffset, scarfY),
                            size = Size(10.dp.toPx(), scarfHeight)
                        )
                    }
                }
                // Falling scarf tail
                val tailPath = Path().apply {
                    moveTo(centerX + baseRadius * 0.4f, scarfY + scarfHeight)
                    lineTo(centerX + baseRadius * 0.4f, scarfY + scarfHeight + baseRadius * 0.6f)
                    lineTo(centerX + baseRadius * 0.75f, scarfY + scarfHeight + baseRadius * 0.6f)
                    lineTo(centerX + baseRadius * 0.8f, scarfY + scarfHeight)
                }
                drawPath(tailPath, Color(0xFFE74C3C))
                drawPath(tailPath, outlineColor, style = Stroke(width = strokeWidth))
            }
        }
        
        // 4. ANIMATED FACE (Eyes & Mouth depends on mood!)
        val eyeLeftX = centerX - baseRadius * 0.32f
        val eyeRightX = centerX + baseRadius * 0.32f
        val eyeY = centerY - baseRadius * 0.18f
        val eyeRadius = 6.dp.toPx()
        
        // Eyes and mouth styling based on equipped face & mood
        val rendersFaceAccessoriesLast = equippedFace == "face_shades" || equippedFace == "face_goggles"
        
        if (!rendersFaceAccessoriesLast) {
            // Draw regular facial expressions if not fully covered by huge glasses (shades/goggles have their own graphic covers)
            when (mood) {
                CharacterMood.HAPPY -> {
                    // Winking / excited curved eyes
                    drawArc(outlineColor, 180f, 180f, false, Offset(eyeLeftX - eyeRadius, eyeY - eyeRadius), Size(eyeRadius*2, eyeRadius*2), style = Stroke(strokeWidth * 0.8f, cap = StrokeCap.Round))
                    drawArc(outlineColor, 180f, 180f, false, Offset(eyeRightX - eyeRadius, eyeY - eyeRadius), Size(eyeRadius*2, eyeRadius*2), style = Stroke(strokeWidth * 0.8f, cap = StrokeCap.Round))
                    
                    // Cute crescent smile
                    drawArc(outlineColor, 0f, 180f, false, Offset(centerX - 16.dp.toPx(), centerY), Size(32.dp.toPx(), 24.dp.toPx()), style = Stroke(strokeWidth * 0.9f, cap = StrokeCap.Round))
                }
                CharacterMood.FREEZING -> {
                    // Sad shivering squiggly slits
                    drawLine(outlineColor, Offset(eyeLeftX - 7.dp.toPx(), eyeY), Offset(eyeLeftX + 5.dp.toPx(), eyeY), strokeWidth * 0.8f)
                    drawLine(outlineColor, Offset(eyeRightX - 5.dp.toPx(), eyeY), Offset(eyeRightX + 7.dp.toPx(), eyeY), strokeWidth * 0.8f)
                    
                    // Squiggly shivering mouth
                    val mouthPath = Path().apply {
                        val startX = centerX - 14.dp.toPx()
                        val mY = centerY + 10.dp.toPx()
                        moveTo(startX, mY)
                        for (i in 0..4) {
                            val nextX = startX + (i + 1) * 6.dp.toPx()
                            val amplitude = if (i % 2 == 0) -4.dp.toPx() else 4.dp.toPx()
                            lineTo(nextX - 3.dp.toPx(), mY + amplitude)
                            lineTo(nextX, mY)
                        }
                    }
                    drawPath(mouthPath, outlineColor, style = Stroke(strokeWidth * 0.8f, cap = StrokeCap.Round))
                    
                    // Ice tears or sweat drop
                    drawCircle(Color(0xFF2980B9), radius = 4.dp.toPx(), center = Offset(eyeLeftX - 10.dp.toPx(), eyeY + 14.dp.toPx()))
                }
                CharacterMood.SWEATY -> {
                    // Exhausted downwards slanting eyes
                    drawLine(outlineColor, Offset(eyeLeftX - 6.dp.toPx(), eyeY - 2.dp.toPx()), Offset(eyeLeftX + 6.dp.toPx(), eyeY + 3.dp.toPx()), strokeWidth * 0.8f)
                    drawLine(outlineColor, Offset(eyeRightX - 6.dp.toPx(), eyeY + 3.dp.toPx()), Offset(eyeRightX + 6.dp.toPx(), eyeY - 2.dp.toPx()), strokeWidth * 0.8f)
                    
                    // Exhausted gasping oval mouth
                    drawOval(
                        color = Color(0xFFC0392B),
                        topLeft = Offset(centerX - 8.dp.toPx(), centerY + 5.dp.toPx()),
                        size = Size(16.dp.toPx(), 18.dp.toPx())
                    )
                    drawOval(
                        color = outlineColor,
                        topLeft = Offset(centerX - 8.dp.toPx(), centerY + 5.dp.toPx()),
                        size = Size(16.dp.toPx(), 18.dp.toPx()),
                        style = Stroke(strokeWidth * 0.7f)
                    )
                    
                    // Animated sliding sweat droplet on side
                    drawCircle(Color(0xFF74B9FF), radius = 5.dp.toPx(), center = Offset(centerX + baseRadius * 0.75f, centerY - baseRadius * 0.5f))
                }
                CharacterMood.COOL, CharacterMood.RICH -> {
                    // Confident smug dots
                    drawCircle(outlineColor, radius = eyeRadius, center = Offset(eyeLeftX, eyeY))
                    drawCircle(outlineColor, radius = eyeRadius, center = Offset(eyeRightX, eyeY))
                    
                    // Smug smirk mouth
                    drawArc(outlineColor, 10f, 150f, false, Offset(centerX - 10.dp.toPx(), centerY + 2.dp.toPx()), Size(24.dp.toPx(), 14.dp.toPx()), style = Stroke(strokeWidth * 0.8f, cap = StrokeCap.Round))
                }
            }
            
            // Soft blushing cheeks (always active, super cute!)
            drawCircle(Color(0xB3FF8A80), radius = 7.dp.toPx(), center = Offset(eyeLeftX - 12.dp.toPx(), eyeY + 12.dp.toPx()))
            drawCircle(Color(0xB3FF8A80), radius = 7.dp.toPx(), center = Offset(eyeRightX + 12.dp.toPx(), eyeY + 12.dp.toPx()))
        }
        
        // 5. FACE ACCESSORIES (Glasses, Shades, Goggles)
        // If glasses are equipped and not covered
        when (equippedFace) {
            "face_geek" -> {
                // Two round circular glasses with a plastic frame
                val frameRadius = 14.dp.toPx()
                // Left lens outline
                drawCircle(outlineColor, radius = frameRadius, center = Offset(eyeLeftX, eyeY), style = Stroke(strokeWidth * 0.8f))
                drawCircle(Color(0x3BFFFFFF), radius = frameRadius - 2.dp.toPx(), center = Offset(eyeLeftX, eyeY))
                // Right lens outline
                drawCircle(outlineColor, radius = frameRadius, center = Offset(eyeRightX, eyeY), style = Stroke(strokeWidth * 0.8f))
                drawCircle(Color(0x3BFFFFFF), radius = frameRadius - 2.dp.toPx(), center = Offset(eyeRightX, eyeY))
                // Connecting bridge
                drawLine(outlineColor, Offset(eyeLeftX + frameRadius, eyeY), Offset(eyeRightX - frameRadius, eyeY), strokeWidth * 0.8f)
            }
            "face_monocle" -> {
                // Golden single lens monocle on right eye, loop chain
                val frameRadius = 14.dp.toPx()
                drawCircle(Color(0xFFF1C40F), radius = frameRadius, center = Offset(eyeRightX, eyeY), style = Stroke(strokeWidth * 0.8f))
                drawCircle(Color(0x27FFFFFF), radius = frameRadius - 2.dp.toPx(), center = Offset(eyeRightX, eyeY))
                // Monocle gold thread chain hanging down
                val chainPath = Path().apply {
                    moveTo(eyeRightX + frameRadius, eyeY)
                    quadraticTo(
                        eyeRightX + frameRadius + 15.dp.toPx(), eyeY + 25.dp.toPx(),
                        centerX + baseRadius * 0.8f, centerY + baseRadius * 0.4f
                    )
                }
                drawPath(chainPath, Color(0xFFF1C40F), style = Stroke(strokeWidth * 0.5f))
                
                // Keep regular left eye visible!
                drawCircle(outlineColor, radius = eyeRadius, center = Offset(eyeLeftX, eyeY))
                drawArc(outlineColor, 0f, 180f, false, Offset(centerX - 12.dp.toPx(), centerY), Size(24.dp.toPx(), 18.dp.toPx()), style = Stroke(strokeWidth * 0.8f))
            }
            "face_shades" -> {
                // Sleek, fully black-tint futuristic rectangle sunglasses with glossy lines
                val glassW = baseRadius * 0.65f
                val glassH = baseRadius * 0.32f
                
                // Left shade
                drawRoundRect(
                    color = Color(0xFF2C3E50),
                    topLeft = Offset(eyeLeftX - glassW * 0.55f, eyeY - glassH * 0.5f),
                    size = Size(glassW, glassH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                // Left shade outline
                drawRoundRect(
                    color = Color.Black,
                    topLeft = Offset(eyeLeftX - glassW * 0.55f, eyeY - glassH * 0.5f),
                    size = Size(glassW, glassH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(strokeWidth * 0.7f)
                )
                // Right shade
                drawRoundRect(
                    color = Color(0xFF2C3E50),
                    topLeft = Offset(eyeRightX - glassW * 0.45f, eyeY - glassH * 0.5f),
                    size = Size(glassW, glassH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                // Right shade outline
                drawRoundRect(
                    color = Color.Black,
                    topLeft = Offset(eyeRightX - glassW * 0.45f, eyeY - glassH * 0.5f),
                    size = Size(glassW, glassH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(strokeWidth * 0.7f)
                )
                
                // Bridge
                drawLine(Color.Black, Offset(eyeLeftX + glassW * 0.45f, eyeY), Offset(eyeRightX - glassW * 0.45f, eyeY), strokeWidth * 0.9f)
                
                // White sheen reflection lines
                drawLine(Color.White, Offset(eyeLeftX - 10.dp.toPx(), eyeY - 4.dp.toPx()), Offset(eyeLeftX - 2.dp.toPx(), eyeY + 4.dp.toPx()), strokeWidth * 0.4f)
                drawLine(Color.White, Offset(eyeRightX - 2.dp.toPx(), eyeY - 4.dp.toPx()), Offset(eyeRightX + 6.dp.toPx(), eyeY + 4.dp.toPx()), strokeWidth * 0.4f)
                
                // Small smirk mouth underneath
                drawArc(outlineColor, 10f, 150f, false, Offset(centerX - 8.dp.toPx(), centerY + 5.dp.toPx()), Size(18.dp.toPx(), 10.dp.toPx()), style = Stroke(strokeWidth * 0.8f, cap = StrokeCap.Round))
            }
            "face_goggles" -> {
                // Giant ski goggles wrapper
                val gogW = baseRadius * 1.6f
                val gogH = baseRadius * 0.45f
                
                // Frame background
                drawRoundRect(
                    color = Color(0xFFE67E22), // Bright orange ski goggles frame
                    topLeft = Offset(centerX - gogW / 2f, eyeY - gogH / 2f),
                    size = Size(gogW, gogH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                // Lens inside
                drawRoundRect(
                    color = Color(0xCC1ABC9C), // Mirror cyan lens
                    topLeft = Offset(centerX - gogW / 2f + 4.dp.toPx(), eyeY - gogH / 2f + 4.dp.toPx()),
                    size = Size(gogW - 8.dp.toPx(), gogH - 8.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                // Outline
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(centerX - gogW / 2f, eyeY - gogH / 2f),
                    size = Size(gogW, gogH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(strokeWidth)
                )
                // Gloss reflection
                drawLine(Color.White, Offset(centerX - gogW * 0.25f, eyeY - gogH * 0.25f), Offset(centerX, eyeY + gogH * 0.25f), strokeWidth * 0.5f)
                
                // Frown mouth showing underneath
                drawArc(outlineColor, 180f, 180f, false, Offset(centerX - 10.dp.toPx(), centerY + 6.dp.toPx()), Size(20.dp.toPx(), 10.dp.toPx()), style = Stroke(strokeWidth * 0.8f, cap = StrokeCap.Round))
            }
        }
        
        // 6. HATS (Beanie, Fedora, Propeller, Crown, Sombrero)
        // Positioned at the very top of the head: centerY - baseRadius
        when (equippedHat) {
            "hat_beanie" -> {
                // Red knitted warm winter beanie
                val hatH = baseRadius * 0.65f
                val hY = centerY - baseRadius - hatH * 0.21f
                
                val beanPath = Path().apply {
                    moveTo(centerX - baseRadius * 0.95f, centerY - baseRadius * 0.65f)
                    quadraticTo(centerX - baseRadius * 0.8f, hY, centerX, hY)
                    quadraticTo(centerX + baseRadius * 0.8f, hY, centerX + baseRadius * 0.95f, centerY - baseRadius * 0.65f)
                    close()
                }
                drawPath(beanPath, Color(0xFFC0392B)) // Warm Red
                drawPath(beanPath, outlineColor, style = Stroke(width = strokeWidth))
                
                // Beanie folded rim
                drawRoundRect(
                    color = Color(0xFFE74C3C),
                    topLeft = Offset(centerX - baseRadius * 1.02f, centerY - baseRadius * 1.02f),
                    size = Size(baseRadius * 2.04f, baseRadius * 0.28f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(centerX - baseRadius * 1.02f, centerY - baseRadius * 1.02f),
                    size = Size(baseRadius * 2.04f, baseRadius * 0.28f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(strokeWidth)
                )
                
                // Pom-pom on top
                drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(centerX, hY - 3.dp.toPx()))
                drawCircle(outlineColor, radius = 9.dp.toPx(), center = Offset(centerX, hY - 3.dp.toPx()), style = Stroke(strokeWidth * 0.8f))
            }
            "hat_fedora" -> {
                // Classic dark brown retro fedora
                val hatY = centerY - baseRadius * 1.01f
                val brimW = baseRadius * 2.5f
                val brimH = baseRadius * 0.22f
                
                // Crown of fedora
                val path = Path().apply {
                    moveTo(centerX - baseRadius * 0.72f, hatY)
                    quadraticTo(centerX - baseRadius * 0.4f, hatY - baseRadius * 0.65f, centerX, hatY - baseRadius * 0.62f)
                    quadraticTo(centerX + baseRadius * 0.4f, hatY - baseRadius * 0.65f, centerX + baseRadius * 0.72f, hatY)
                    close()
                }
                drawPath(path, Color(0xFF5D4037)) // Dark Brown Fedora body
                drawPath(path, outlineColor, style = Stroke(width = strokeWidth))
                
                // Black ribbon wrapping fedora
                drawRect(
                    color = Color(0xFF1E1E1E),
                    topLeft = Offset(centerX - baseRadius * 0.75f, hatY - baseRadius * 0.16f),
                    size = Size(baseRadius * 1.5f, baseRadius * 0.16f)
                )
                
                // Wide brim of fedora
                drawRoundRect(
                    color = Color(0xFF795548), // Brim color
                    topLeft = Offset(centerX - brimW / 2f, hatY - 4.dp.toPx()),
                    size = Size(brimW, brimH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(centerX - brimW / 2f, hatY - 4.dp.toPx()),
                    size = Size(brimW, brimH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(strokeWidth)
                )
            }
            "hat_propeller" -> {
                // Playful propeller cap
                val hatY = centerY - baseRadius * 0.95f
                val capW = baseRadius * 1.9f
                val capH = baseRadius * 0.5f
                
                // Base cap dome
                val path = Path().apply {
                    moveTo(centerX - capW / 2f, hatY)
                    quadraticTo(centerX, hatY - capH * 2.1f, centerX + capW / 2f, hatY)
                    close()
                }
                drawPath(path, Color(0xFF9B59B6)) // Violet cap dome
                drawPath(path, outlineColor, style = Stroke(width = strokeWidth))
                
                // Small metallic shaft
                val pinTopY = hatY - capH * 0.9f
                drawLine(outlineColor, Offset(centerX, hatY - capH * 0.4f), Offset(centerX, pinTopY), strokeWidth)
                
                // Propeller blades rotating dynamically or simple static offset
                drawRoundRect(
                    color = Color(0xFFE67E22), // Orange propeller blades
                    topLeft = Offset(centerX - baseRadius * 0.65f, pinTopY - 4.dp.toPx()),
                    size = Size(baseRadius * 1.3f, 7.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(centerX - baseRadius * 0.65f, pinTopY - 4.dp.toPx()),
                    size = Size(baseRadius * 1.3f, 7.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    style = Stroke(strokeWidth * 0.6f)
                )
                drawCircle(Color.Yellow, radius = 5.dp.toPx(), center = Offset(centerX, pinTopY))
            }
            "hat_crown" -> {
                // Shiny golden royal crown with jewels
                val crownY = centerY - baseRadius * 1.02f
                val crownW = baseRadius * 1.6f
                val crownH = baseRadius * 0.6f
                
                val path = Path().apply {
                    moveTo(centerX - crownW / 2f, crownY)
                    lineTo(centerX - crownW / 2f, crownY - crownH * 0.6f) // Left tip
                    lineTo(centerX - crownW * 0.25f, crownY - crownH * 0.2f)
                    lineTo(centerX, crownY - crownH * 0.95f) // Tall center tip
                    lineTo(centerX + crownW * 0.25f, crownY - crownH * 0.2f)
                    lineTo(centerX + crownW / 2f, crownY - crownH * 0.6f) // Right tip
                    lineTo(centerX + crownW / 2f, crownY)
                    close()
                }
                drawPath(path, Color(0xFFF1C40F)) // Gold crown
                drawPath(path, outlineColor, style = Stroke(strokeWidth))
                
                // Red glowing gems at tip centers
                drawCircle(Color(0xFFE74C3C), radius = 5.dp.toPx(), center = Offset(centerX - crownW / 2f, crownY - crownH * 0.6f))
                drawCircle(Color(0xFFE74C3C), radius = 6.dp.toPx(), center = Offset(centerX, crownY - crownH * 0.95f))
                drawCircle(Color(0xFFE74C3C), radius = 5.dp.toPx(), center = Offset(centerX + crownW / 2f, crownY - crownH * 0.6f))
                
                // Purple velvet cushion inside base
                drawLine(Color(0xFF8E44AD), Offset(centerX - crownW / 2f + 5.dp.toPx(), crownY - 3.dp.toPx()), Offset(centerX + crownW / 2f - 5.dp.toPx(), crownY - 3.dp.toPx()), strokeWidth * 1.5f)
            }
            "hat_sombrero" -> {
                // Wide golden mexican sombrero hat
                val hatY = centerY - baseRadius * 0.96f
                val brimW = baseRadius * 2.8f
                val brimH = baseRadius * 0.3f
                
                // Cone top
                val topPath = Path().apply {
                    moveTo(centerX - baseRadius * 0.45f, hatY)
                    quadraticTo(centerX, hatY - baseRadius * 1.1f, centerX, hatY - baseRadius * 1.1f)
                    quadraticTo(centerX, hatY - baseRadius * 1.1f, centerX + baseRadius * 0.45f, hatY)
                    close()
                }
                drawPath(topPath, Color(0xFFE5A93C)) // Sombrero yellow top
                drawPath(topPath, outlineColor, style = Stroke(strokeWidth))
                
                // Red decorative stripe around the top base
                val stripePath = Path().apply {
                    moveTo(centerX - baseRadius * 0.4f, hatY - 8.dp.toPx())
                    lineTo(centerX + baseRadius * 0.4f, hatY - 8.dp.toPx())
                    lineTo(centerX + baseRadius * 0.43f, hatY)
                    lineTo(centerX - baseRadius * 0.43f, hatY)
                    close()
                }
                drawPath(stripePath, Color(0xFFE74C3C))
                
                // Huge curved brim
                val brimPath = Path().apply {
                    moveTo(centerX - brimW / 2f, hatY - 5.dp.toPx())
                    quadraticTo(centerX, hatY + brimH * 0.5f, centerX + brimW / 2f, hatY - 5.dp.toPx())
                    lineTo(centerX + brimW / 2f, hatY + brimH * 0.3f)
                    quadraticTo(centerX, hatY + brimH * 1.3f, centerX - brimW / 2f, hatY + brimH * 0.3f)
                    close()
                }
                drawPath(brimPath, Color(0xFFF39C12)) // Darker orange-yellow
                drawPath(brimPath, outlineColor, style = Stroke(strokeWidth))
            }
        }
        
        // 7. HANDHELD (Umbrella, Ice Cream, Hot Coffee, Wizard Wand)
        // Draw hands and the item they hold on the right/left side
        val handX = centerX + baseRadius * 0.92f
        val handY = centerY + baseRadius * 0.25f
        
        if (equippedHandheld != "none") {
            // Draw a cute circular small hand matching bodyColor
            drawCircle(bodyColor, radius = 9.dp.toPx(), center = Offset(handX, handY))
            drawCircle(outlineColor, radius = 9.dp.toPx(), center = Offset(handX, handY), style = Stroke(strokeWidth * 0.8f))
            
            when (equippedHandheld) {
                "hand_umbrella" -> {
                    // Rain Umbrella drawn diagonally
                    val stickPath = Path().apply {
                        moveTo(handX - 5.dp.toPx(), handY + 12.dp.toPx())
                        lineTo(handX + 10.dp.toPx(), handY - 14.dp.toPx())
                    }
                    drawLine(outlineColor, Offset(handX, handY), Offset(handX + 22.dp.toPx(), handY - 32.dp.toPx()), strokeWidth * 0.7f)
                    // Draw J-hook handle at bottom
                    drawArc(outlineColor, 0f, 180f, false, Offset(handX - 10.dp.toPx(), handY + 5.dp.toPx()), Size(10.dp.toPx(), 10.dp.toPx()), style = Stroke(strokeWidth * 0.7f))
                    
                    // Huge Red and White Striped umbrella dome on top
                    val domeCenterX = handX + 22.dp.toPx()
                    val domeCenterY = handY - 32.dp.toPx()
                    val domeRadius = baseRadius * 0.85f
                    
                    val domePath = Path().apply {
                        moveTo(domeCenterX - domeRadius, domeCenterY)
                        quadraticTo(domeCenterX, domeCenterY - domeRadius * 0.9f, domeCenterX + domeRadius, domeCenterY)
                        close()
                    }
                    drawPath(domePath, Color(0xFFE74C3C)) // Main red backing
                    drawPath(domePath, outlineColor, style = Stroke(strokeWidth))
                    
                    // White vertical stripes inside umbrella
                    val stripesPath = Path().apply {
                        moveTo(domeCenterX - domeRadius * 0.3f, domeCenterY)
                        quadraticTo(domeCenterX, domeCenterY - domeRadius * 0.9f, domeCenterX + domeRadius * 0.3f, domeCenterY)
                        close()
                    }
                    drawPath(stripesPath, Color.White)
                    drawPath(stripesPath, outlineColor, style = Stroke(strokeWidth * 0.8f))
                }
                "hand_ice_cream" -> {
                    // Yummy double-scoop ice cream cone
                    val cupCenterX = handX + 11.dp.toPx()
                    val cupCenterY = handY - 11.dp.toPx()
                    
                    // Crisp brown waffle cone triangle
                    val conePath = Path().apply {
                        moveTo(cupCenterX - 6.dp.toPx(), cupCenterY)
                        lineTo(cupCenterX + 6.dp.toPx(), cupCenterY)
                        lineTo(cupCenterX, cupCenterY + 18.dp.toPx())
                        close()
                    }
                    drawPath(conePath, Color(0xFFD35400)) // Waffle Brown
                    drawPath(conePath, outlineColor, style = Stroke(strokeWidth * 0.6f))
                    
                    // Double cream scoops (Pink Strawberry + Swirl)
                    drawCircle(Color(0xFFFF8A80), radius = 8.dp.toPx(), center = Offset(cupCenterX, cupCenterY - 4.dp.toPx()))
                    drawCircle(outlineColor, radius = 8.dp.toPx(), center = Offset(cupCenterX, cupCenterY - 4.dp.toPx()), style = Stroke(strokeWidth * 0.6f))
                    
                    drawCircle(Color(0xFFE8F5E9), radius = 6.dp.toPx(), center = Offset(cupCenterX, cupCenterY - 12.dp.toPx()))
                    drawCircle(outlineColor, radius = 6.dp.toPx(), center = Offset(cupCenterX, cupCenterY - 12.dp.toPx()), style = Stroke(strokeWidth * 0.6f))
                }
                "hand_coffee" -> {
                    // Hot Cup of steaming coffee (red/white cup)
                    val coffeeW = 15.dp.toPx()
                    val coffeeH = 20.dp.toPx()
                    val cupX = handX + 5.dp.toPx()
                    val cupY = handY - 15.dp.toPx()
                    
                    // Red paper cup
                    drawRoundRect(
                        color = Color(0xFFE74C3C),
                        topLeft = Offset(cupX, cupY),
                        size = Size(coffeeW, coffeeH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        color = outlineColor,
                        topLeft = Offset(cupX, cupY),
                        size = Size(coffeeW, coffeeH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                        style = Stroke(strokeWidth * 0.6f)
                    )
                    // White cardboard band
                    drawRect(
                        color = Color(245, 230, 210),
                        topLeft = Offset(cupX, cupY + coffeeH * 0.25f),
                        size = Size(coffeeW, coffeeH * 0.45f)
                    )
                    // Steam arcs
                    drawArc(outlineColor, 120f, 120f, false, Offset(cupX + 2.dp.toPx(), cupY - 10.dp.toPx()), Size(6.dp.toPx(), 8.dp.toPx()), style = Stroke(strokeWidth * 0.5f))
                    drawArc(outlineColor, 120f, 120f, false, Offset(cupX + 8.dp.toPx(), cupY - 10.dp.toPx()), Size(6.dp.toPx(), 8.dp.toPx()), style = Stroke(strokeWidth * 0.5f))
                }
                "hand_wand" -> {
                    // Magic wizard wand with sparkling yellow star at tip
                    val wandEndX = handX + 18.dp.toPx()
                    val wandEndY = handY - 22.dp.toPx()
                    
                    // Wand shaft
                    drawLine(Color(0xFF8E44AD), Offset(handX, handY), Offset(wandEndX, wandEndY), strokeWidth * 0.7f)
                    
                    // Sparkling golden star on top of wand (simply draw intersecting sharp lines)
                    val starCenter = Offset(wandEndX, wandEndY)
                    drawLine(Color(0xFFF1C40F), Offset(starCenter.x - 7.dp.toPx(), starCenter.y), Offset(starCenter.x + 7.dp.toPx(), starCenter.y), strokeWidth * 0.8f)
                    drawLine(Color(0xFFF1C40F), Offset(starCenter.x, starCenter.y - 7.dp.toPx()), Offset(starCenter.x, starCenter.y + 7.dp.toPx()), strokeWidth * 0.8f)
                    drawCircle(Color.White, radius = 2.dp.toPx(), center = starCenter)
                }
            }
        }
    }
}
