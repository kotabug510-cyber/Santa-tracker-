package com.custom.pixelboard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.pixelboard.R
import com.custom.pixelboard.data.Checkpoint
import com.custom.pixelboard.data.GeoMath
import com.custom.pixelboard.data.LatLon
import com.custom.pixelboard.data.WorldMapGeometry
import com.custom.pixelboard.ui.theme.DispatchColors
import com.custom.pixelboard.ui.theme.JetBrainsMono
import java.time.Instant
import kotlin.math.hypot

private const val MIN_LAT = -68.0
private const val MAX_LAT = 85.0

/**
 * Editorial civil-aviation world flight map rendered on native Compose Canvas, paired with a
 * dedicated 1px hairline-bordered legend strip directly beneath the map container so legend
 * items never blend into map geometry.
 */
@Composable
fun WorldFlightMap(
    route: List<Checkpoint>,
    activeIndex: Int,
    sleighPosition: LatLon,
    sleighBearingDegrees: Double,
    flightUtcInstant: Instant,
    focusTarget: LatLon?,
    focusNonce: Int,
    onCheckpointSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1.05f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    val precomputedLegs = remember(route) {
        if (route.size < 2) emptyList()
        else (0 until route.size - 1).map { i ->
            val a = LatLon(route[i].lat, route[i].lon)
            val b = LatLon(route[i + 1].lat, route[i + 1].lon)
            GeoMath.buildGreatCircleSegments(a, b, steps = 6)
        }
    }

    // Recompute live solar terminator smoothly every 30 simulated seconds
    val terminatorPoints = remember(flightUtcInstant.epochSecond / 30L) {
        GeoMath.terminatorCurve(flightUtcInstant, samples = 96)
    }

    fun clampPan(rawX: Float, rawY: Float, currentZoom: Float, size: IntSize): Pair<Float, Float> {
        if (size.width == 0 || size.height == 0) return 0f to 0f
        val maxX = ((size.width * currentZoom) - size.width).coerceAtLeast(0f) * 0.55f
        val maxY = ((size.height * currentZoom) - size.height).coerceAtLeast(0f) * 0.55f
        return rawX.coerceIn(-maxX, maxX) to rawY.coerceIn(-maxY, maxY)
    }

    fun centerOn(target: LatLon, desiredZoom: Float = zoom.coerceAtLeast(2.4f)) {
        if (viewportSize.width == 0 || viewportSize.height == 0) return
        val w = viewportSize.width.toFloat()
        val h = viewportSize.height.toFloat()
        val baseX = lonToBaseX(target.lon, w)
        val baseY = latToBaseY(target.lat, h)
        val newZoom = desiredZoom.coerceIn(1f, 8f)
        val rawPanX = (w / 2f - baseX) * newZoom
        val rawPanY = (h / 2f - baseY) * newZoom
        val (cx, cy) = clampPan(rawPanX, rawPanY, newZoom, viewportSize)
        zoom = newZoom
        panX = cx
        panY = cy
    }

    LaunchedEffect(focusNonce) {
        if (focusNonce > 0 && focusTarget != null) {
            centerOn(focusTarget, desiredZoom = zoom.coerceAtLeast(2.6f))
        }
    }

    Column(modifier = modifier.background(DispatchColors.Canvas)) {
        // Map Canvas Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(DispatchColors.Canvas)
                .clipToBounds()
                .onSizeChanged { viewportSize = it }
                .pointerInput(route, zoom, panX, panY, viewportSize) {
                    detectTapGestures { tapOffset ->
                        if (viewportSize.width == 0 || viewportSize.height == 0) return@detectTapGestures
                        val w = viewportSize.width.toFloat()
                        val h = viewportSize.height.toFloat()
                        var closestIdx = -1
                        var closestDist = 42f
                        route.forEachIndexed { idx, cp ->
                            val pt = projectPoint(cp.lat, cp.lon, w, h, zoom, panX, panY)
                            val d = hypot(pt.x - tapOffset.x, pt.y - tapOffset.y)
                            if (d < closestDist) {
                                closestDist = d
                                closestIdx = idx
                            }
                        }
                        if (closestIdx >= 0) {
                            onCheckpointSelected(closestIdx)
                        }
                    }
                }
                .pointerInput(viewportSize) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(1f, 8f)
                        val (cx, cy) = clampPan(panX + pan.x, panY + pan.y, nextZoom, viewportSize)
                        zoom = nextZoom
                        panX = cx
                        panY = cy
                    }
                }
                .testTag("world_flight_map")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas

                // 1. Cartographic Graticule
                drawGraticule(w, h, zoom, panX, panY)

                // 2. World Landmasses
                drawLandmasses(w, h, zoom, panX, panY)

                // 3. Live Solar Night-Line Terminator (rgba(24,24,27,0.08) + 1px dashed twilight edge)
                drawSolarTerminator(terminatorPoints, w, h, zoom, panX, panY)

                // 4. Remaining Route (faint dashed #D4D2CB)
                val remainingDash = PathEffect.dashPathEffect(floatArrayOf(8f, 7f), 0f)
                val remainingStroke = Stroke(
                    width = (1.35f * (1f + (zoom - 1f) * 0.12f)).dp.toPx().coerceAtMost(2.5.dp.toPx()),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = remainingDash
                )
                for (legIdx in activeIndex until precomputedLegs.size) {
                    drawRouteSegments(
                        segments = precomputedLegs[legIdx],
                        color = DispatchColors.RemainingRoute,
                        stroke = remainingStroke,
                        w = w,
                        h = h,
                        zoom = zoom,
                        panX = panX,
                        panY = panY
                    )
                }

                // 5. Completed Route (solid muted forest green #2D5A43)
                val completedStroke = Stroke(
                    width = (2.0f * (1f + (zoom - 1f) * 0.14f)).dp.toPx().coerceAtMost(3.5.dp.toPx()),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                for (legIdx in 0 until activeIndex.coerceAtMost(precomputedLegs.size)) {
                    drawRouteSegments(
                        segments = precomputedLegs[legIdx],
                        color = DispatchColors.ForestAccent,
                        stroke = completedStroke,
                        w = w,
                        h = h,
                        zoom = zoom,
                        panX = panX,
                        panY = panY
                    )
                }

                // Partial active leg from activeCheckpoint -> sleighPosition
                if (route.isNotEmpty()) {
                    val activeCp = route[activeIndex.coerceIn(route.indices)]
                    val activeSub = GeoMath.buildGreatCircleSegments(
                        LatLon(activeCp.lat, activeCp.lon),
                        sleighPosition,
                        steps = 5
                    )
                    drawRouteSegments(
                        segments = activeSub,
                        color = DispatchColors.ForestAccent,
                        stroke = completedStroke,
                        w = w,
                        h = h,
                        zoom = zoom,
                        panX = panX,
                        panY = panY
                    )
                }

                // 6. Checkpoint Nodes
                val dotRadius = (if (zoom > 2.4f) 2.8f else 2.0f).dp.toPx()
                route.forEachIndexed { idx, cp ->
                    val p = projectPoint(cp.lat, cp.lon, w, h, zoom, panX, panY)
                    if (p.x < -20f || p.x > w + 20f || p.y < -20f || p.y > h + 20f) return@forEachIndexed

                    when {
                        cp.isBookmarkedLocal -> {
                            val r = 5.5.dp.toPx()
                            val diamond = Path().apply {
                                moveTo(p.x, p.y - r)
                                lineTo(p.x + r, p.y)
                                lineTo(p.x, p.y + r)
                                lineTo(p.x - r, p.y)
                                close()
                            }
                            drawPath(diamond, color = DispatchColors.Canvas)
                            drawPath(diamond, color = DispatchColors.ForestAccent, style = Stroke(width = 1.8.dp.toPx()))
                            drawCircle(color = DispatchColors.ForestAccent, radius = 2.dp.toPx(), center = p)
                        }
                        idx <= activeIndex -> {
                            val r = if (cp.isMajorHub) dotRadius * 1.3f else dotRadius
                            drawCircle(color = DispatchColors.ForestAccent, radius = r, center = p)
                        }
                        cp.isMajorHub || zoom >= 2.0f -> {
                            val r = if (cp.isMajorHub) dotRadius * 1.15f else dotRadius * 0.85f
                            drawCircle(color = DispatchColors.Canvas, radius = r + 0.8.dp.toPx(), center = p)
                            drawCircle(color = DispatchColors.SecondaryInk.copy(alpha = 0.55f), radius = r, center = p)
                        }
                    }
                }

                // 7. Live Directional Sleigh Marker
                val sleighPt = projectPoint(sleighPosition.lat, sleighPosition.lon, w, h, zoom, panX, panY)
                drawSleighMarker(sleighPt, sleighBearingDegrees.toFloat())
            }

            // Compact Top-Left Radar Tag (NOEL-01 + UTC + Region)
            val activeCp = route.getOrNull(activeIndex)
            if (activeCp != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(DispatchColors.Canvas.copy(alpha = 0.94f), RoundedCornerShape(3.dp))
                        .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(3.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(DispatchColors.ForestAccent, RoundedCornerShape(99.dp))
                        )
                        Text(
                            text = "NOEL-01 · ${activeCp.region.order.toString().padStart(2, '0')} ${activeCp.region.shortLabel.uppercase()}",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DispatchColors.ForestAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${GeoMath.formatUtcClock(flightUtcInstant)} · HDG ${GeoMath.formatHeading(sleighBearingDegrees)}",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = DispatchColors.SecondaryInk,
                        maxLines = 1
                    )
                }
            }

            // Compact Horizontal Top-Right Map Control Cluster (tight 1px bordered strip)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(DispatchColors.Canvas.copy(alpha = 0.95f), RoundedCornerShape(3.dp))
                    .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(3.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactMapButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.action_zoom_in),
                    tint = DispatchColors.Ink,
                    testTag = "map_zoom_in_button",
                    onClick = {
                        val nextZoom = (zoom * 1.45f).coerceIn(1f, 8f)
                        val (cx, cy) = clampPan(panX * (nextZoom / zoom), panY * (nextZoom / zoom), nextZoom, viewportSize)
                        zoom = nextZoom
                        panX = cx
                        panY = cy
                    }
                )
                MapClusterDivider()
                CompactMapButton(
                    icon = Icons.Outlined.Remove,
                    contentDescription = stringResource(R.string.action_zoom_out),
                    tint = DispatchColors.Ink,
                    testTag = "map_zoom_out_button",
                    onClick = {
                        val nextZoom = (zoom / 1.45f).coerceIn(1f, 8f)
                        val (cx, cy) = clampPan(panX * (nextZoom / zoom), panY * (nextZoom / zoom), nextZoom, viewportSize)
                        zoom = nextZoom
                        panX = cx
                        panY = cy
                    }
                )
                MapClusterDivider()
                CompactMapButton(
                    icon = Icons.Outlined.CenterFocusStrong,
                    contentDescription = stringResource(R.string.action_focus_sleigh),
                    tint = DispatchColors.ForestAccent,
                    testTag = "map_focus_sleigh_button",
                    onClick = { centerOn(sleighPosition, desiredZoom = zoom.coerceAtLeast(2.6f)) }
                )
                MapClusterDivider()
                CompactMapButton(
                    icon = Icons.Outlined.Public,
                    contentDescription = stringResource(R.string.action_reset_map),
                    tint = DispatchColors.SecondaryInk,
                    testTag = "map_reset_view_button",
                    onClick = {
                        zoom = 1.05f
                        panX = 0f
                        panY = 0f
                    }
                )
            }
        }

        // Dedicated 1px hairline-bordered Map Legend Strip directly beneath the map container
        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DispatchColors.Canvas)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("map_legend_strip"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendSwatch(color = DispatchColors.ForestAccent, label = "Completed")
            LegendSwatch(color = DispatchColors.RemainingRoute, label = "Remaining", isDashed = true)
            LegendSwatch(color = DispatchColors.ForestAccent, label = "Kingston, NY", isDiamond = true)
            LegendSwatch(color = DispatchColors.Ink.copy(alpha = 0.25f), label = "Night Window", isNightBlock = true)
        }
    }
}

@Composable
private fun CompactMapButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun MapClusterDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(20.dp)
            .background(DispatchColors.Hairline)
    )
}

@Composable
private fun LegendSwatch(
    color: Color,
    label: String,
    isDiamond: Boolean = false,
    isDashed: Boolean = false,
    isNightBlock: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        when {
            isDiamond -> {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .border(1.5.dp, color, RoundedCornerShape(1.dp))
                )
            }
            isNightBlock -> {
                Box(
                    modifier = Modifier
                        .size(width = 10.dp, height = 8.dp)
                        .background(DispatchColors.Ink.copy(alpha = 0.08f))
                        .border(1.dp, DispatchColors.SecondaryInk.copy(alpha = 0.4f))
                )
            }
            isDashed -> {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(modifier = Modifier.size(width = 5.dp, height = 2.dp).background(color))
                    Box(modifier = Modifier.size(width = 5.dp, height = 2.dp).background(color))
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .size(width = 12.dp, height = 2.dp)
                        .background(color)
                )
            }
        }
        Text(
            text = label,
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            color = DispatchColors.SecondaryInk,
            maxLines = 1
        )
    }
}

private fun lonToBaseX(lon: Double, width: Float): Float =
    ((lon + 180.0) / 360.0).toFloat() * width

private fun latToBaseY(lat: Double, height: Float): Float {
    val clamped = lat.coerceIn(MIN_LAT, MAX_LAT)
    val frac = (MAX_LAT - clamped) / (MAX_LAT - MIN_LAT)
    return frac.toFloat() * height
}

private fun projectPoint(
    lat: Double,
    lon: Double,
    w: Float,
    h: Float,
    zoom: Float,
    panX: Float,
    panY: Float
): Offset {
    val bx = lonToBaseX(lon, w)
    val by = latToBaseY(lat, h)
    val x = (bx - w / 2f) * zoom + w / 2f + panX
    val y = (by - h / 2f) * zoom + h / 2f + panY
    return Offset(x, y)
}

private fun DrawScope.drawGraticule(w: Float, h: Float, zoom: Float, panX: Float, panY: Float) {
    val graticuleStroke = 0.8.dp.toPx()
    val dateLineDash = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)

    for (lon in -180..180 step 30) {
        val top = projectPoint(MAX_LAT, lon.toDouble(), w, h, zoom, panX, panY)
        val bot = projectPoint(MIN_LAT, lon.toDouble(), w, h, zoom, panX, panY)
        val isDateLine = lon == 180 || lon == -180
        drawLine(
            color = if (isDateLine) DispatchColors.SecondaryInk.copy(alpha = 0.35f) else DispatchColors.MapGraticule,
            start = top,
            end = bot,
            strokeWidth = if (isDateLine) 1.dp.toPx() else graticuleStroke,
            pathEffect = if (isDateLine) dateLineDash else null
        )
    }

    for (lat in listOf(-60.0, -30.0, 0.0, 30.0, 60.0, 66.56)) {
        val left = projectPoint(lat, -180.0, w, h, zoom, panX, panY)
        val right = projectPoint(lat, 180.0, w, h, zoom, panX, panY)
        val isArctic = lat > 65.0
        val isEquator = lat == 0.0
        drawLine(
            color = when {
                isArctic -> DispatchColors.ForestAccent.copy(alpha = 0.22f)
                isEquator -> DispatchColors.Hairline
                else -> DispatchColors.MapGraticule
            },
            start = left,
            end = right,
            strokeWidth = if (isEquator) 1.dp.toPx() else graticuleStroke,
            pathEffect = if (isArctic) dateLineDash else null
        )
    }
}

private fun DrawScope.drawLandmasses(w: Float, h: Float, zoom: Float, panX: Float, panY: Float) {
    val borderStroke = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round)
    WorldMapGeometry.landmasses.forEach { polygon ->
        if (polygon.size < 3) return@forEach
        val path = Path()
        polygon.forEachIndexed { idx, (lon, lat) ->
            val pt = projectPoint(lat, lon, w, h, zoom, panX, panY)
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        path.close()
        drawPath(path = path, color = DispatchColors.MapLand)
        drawPath(path = path, color = DispatchColors.MapCoastline, style = borderStroke)
    }
}

private fun DrawScope.drawSolarTerminator(
    points: List<LatLon>,
    w: Float,
    h: Float,
    zoom: Float,
    panX: Float,
    panY: Float
) {
    if (points.size < 2) return
    val nightPath = Path()
    val first = projectPoint(points.first().lat, points.first().lon, w, h, zoom, panX, panY)
    val topLeft = projectPoint(MAX_LAT, -180.0, w, h, zoom, panX, panY)
    val topRight = projectPoint(MAX_LAT, 180.0, w, h, zoom, panX, panY)
    nightPath.moveTo(topLeft.x, topLeft.y)
    nightPath.lineTo(first.x, first.y)
    for (i in 1 until points.size) {
        val pt = projectPoint(points[i].lat, points[i].lon, w, h, zoom, panX, panY)
        nightPath.lineTo(pt.x, pt.y)
    }
    nightPath.lineTo(topRight.x, topRight.y)
    nightPath.close()

    // Exact rgba(24, 24, 27, 0.08) semi-transparent night-side fill
    drawPath(path = nightPath, color = DispatchColors.Ink.copy(alpha = 0.08f))

    // Crisp 1px dashed twilight edge synced to active UTC/simulated time
    val linePath = Path()
    points.forEachIndexed { idx, ll ->
        val pt = projectPoint(ll.lat, ll.lon, w, h, zoom, panX, panY)
        if (idx == 0) linePath.moveTo(pt.x, pt.y) else linePath.lineTo(pt.x, pt.y)
    }
    drawPath(
        path = linePath,
        color = DispatchColors.Ink.copy(alpha = 0.34f),
        style = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
        )
    )
}

private fun DrawScope.drawRouteSegments(
    segments: List<List<LatLon>>,
    color: Color,
    stroke: Stroke,
    w: Float,
    h: Float,
    zoom: Float,
    panX: Float,
    panY: Float
) {
    segments.forEach { seg ->
        if (seg.size < 2) return@forEach
        val path = Path()
        seg.forEachIndexed { idx, ll ->
            val pt = projectPoint(ll.lat, ll.lon, w, h, zoom, panX, panY)
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(path = path, color = color, style = stroke)
    }
}

private fun DrawScope.drawSleighMarker(center: Offset, bearingDegrees: Float) {
    val outerRing = 11.dp.toPx()
    val innerCircle = 6.5.dp.toPx()

    drawCircle(
        color = DispatchColors.ForestAccent.copy(alpha = 0.14f),
        radius = outerRing,
        center = center
    )
    drawCircle(
        color = DispatchColors.ForestAccent,
        radius = outerRing,
        center = center,
        style = Stroke(width = 1.2.dp.toPx())
    )
    drawCircle(
        color = DispatchColors.ForestAccent,
        radius = innerCircle,
        center = center
    )
    rotate(degrees = bearingDegrees, pivot = center) {
        val chevron = Path().apply {
            val h = 4.2.dp.toPx()
            val w = 3.2.dp.toPx()
            moveTo(center.x, center.y - h)
            lineTo(center.x + w, center.y + h * 0.7f)
            lineTo(center.x, center.y + h * 0.25f)
            lineTo(center.x - w, center.y + h * 0.7f)
            close()
        }
        drawPath(path = chevron, color = DispatchColors.OnForestAccent)
    }
}
