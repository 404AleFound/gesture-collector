package dev.gc

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 采集器 UI 观察接口。iosMain 会传入实际实现桥 GestureCollector 状态。
 */
interface CollectorState {
    val writtenCount: Long
    val filePath: String
    val currentPath: List<TouchPoint>
    var currentTag: HandTag?
    var currentDirection: Direction?
    var sampleStep: Float
    val lastPredictionLabel: String?
    val lastPredictionConfidence: Float
    val availableClassifiers: List<String>
    var activeClassifierName: String
    fun clearCurrent()
    fun clearAll()
    fun setUpdateListener(listener: () -> Unit)
}

@Composable
fun App(state: CollectorState) {
    var tick by remember { mutableStateOf(0) }
    var tag by remember { mutableStateOf(state.currentTag) }
    var direction by remember { mutableStateOf(state.currentDirection) }
    var sampleStep by remember { mutableStateOf(state.sampleStep) }
    var activeModel by remember { mutableStateOf(state.activeClassifierName) }
    remember(state) {
        state.setUpdateListener { tick++ }
        Unit
    }
    // 采集侧回调只会 tick++, 需要 App composable 显式读一次 tick, 才会订阅并触发重组;
    // 否则 currentPath / writtenCount 变化不会刷新 UI。
    @Suppress("UNUSED_EXPRESSION")
    tick
    // Compose root fills the window (iOSApp 用 .ignoresSafeArea()),
    // 所以 root 尺寸 = UIWindow 尺寸, 而 raw 触点归一化时用的就是 window pt.
    // 记录 root size + canvas 在 root 里的偏移/尺寸, 绘制时做逆变换。
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var canvasPos by remember { mutableStateOf(Offset.Zero) }

    MaterialTheme {
        // Surface 保持 fillMaxSize, 这样 rootSize 依旧等于 UIWindow pt,
        // 坐标逆变换才能对上; safe-area 只对内层 Column 做 padding, 让顶部避开灵动岛/状态栏。
        Surface(
            Modifier
                .fillMaxSize()
                .onGloballyPositioned { rootSize = it.size },
            color = Color(0xFFF2F3F7),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                CommandBar(
                    writtenCount = state.writtenCount,
                    filePath = state.filePath,
                    predictionLabel = state.lastPredictionLabel,
                    predictionConfidence = state.lastPredictionConfidence,
                    modelOptions = state.availableClassifiers,
                    activeModelName = activeModel,
                    onModelPick = { picked ->
                        activeModel = picked
                        state.activeClassifierName = picked
                    },
                    onClearCurrent = { state.clearCurrent() },
                    onClearAll = { state.clearAll() },
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TagPicker(
                        selected = tag,
                        onSelect = { picked ->
                            tag = picked
                            state.currentTag = picked
                        },
                        modifier = Modifier.weight(1f),
                    )
                    DirectionPicker(
                        selected = direction,
                        onSelect = { picked ->
                            direction = picked
                            state.currentDirection = picked
                        },
                        modifier = Modifier.weight(1f),
                    )
                    SampleStepPicker(
                        value = sampleStep,
                        onChange = { v ->
                            sampleStep = v
                            state.sampleStep = v
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                        .onGloballyPositioned { canvasPos = it.positionInRoot() },
                ) {
                    ScrollablePlayground()
                    val pts = state.currentPath
                    Canvas(Modifier.fillMaxSize().clipToBounds()) {
                        val rw = rootSize.width.toFloat()
                        val rh = rootSize.height.toFloat()
                        if (rw <= 0f || rh <= 0f) return@Canvas
                        val offX = canvasPos.x
                        val offY = canvasPos.y
                        fun mapX(nx: Float): Float = nx * rw - offX
                        fun mapY(ny: Float): Float = ny * rh - offY
                        if (pts.size >= 2) {
                            val path = Path()
                            val first = pts.first()
                            path.moveTo(mapX(first.x), mapY(first.y))
                            for (i in 1 until pts.size) {
                                val p = pts[i]
                                path.lineTo(mapX(p.x), mapY(p.y))
                            }
                            drawPath(
                                path = path,
                                color = Color(0xFF3B82F6),
                                style = Stroke(width = 4f),
                            )
                        }
                        pts.forEach { p ->
                            drawCircle(
                                color = Color(0xFF3B82F6),
                                radius = 4f,
                                center = Offset(mapX(p.x), mapY(p.y)),
                            )
                        }
                    }
                    if (pts.isEmpty() && (tag == null || direction == null)) {
                        val hint = when {
                            tag == null && direction == null -> "选一个手指标签和方向再开始"
                            tag == null -> "选一个手指标签再开始"
                            else -> "选一个方向再开始"
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xCCFFFFFF))
                                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(hint, color = Color(0xFF666666), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 顶部命令台: 显示 app 名字, 已存条数徽章, 以及输出文件名 (只截末段, 避免过长)。
 * safe-area padding 由外层 Column 统一处理, 所以这里不会顶到灵动岛/状态栏。
 */
@Composable
private fun CommandBar(
    writtenCount: Long,
    filePath: String,
    predictionLabel: String?,
    predictionConfidence: Float,
    modelOptions: List<String>,
    activeModelName: String,
    onModelPick: (String) -> Unit,
    onClearCurrent: () -> Unit,
    onClearAll: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE6E8EE), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        // 第一行: 蓝点 + 标题 + 文件名 (弹性挤在右侧, 溢出时省略)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3B82F6)),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Gesture Collector",
                color = Color(0xFF1F2430),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                filePath.substringAfterLast('/'),
                color = Color(0xFF9AA0AA),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(6.dp))
        // 第二行: 预测徽章 (可选) + 模型下拉 + 已存
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (predictionLabel != null) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEDF9EE))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        handTagLabel(predictionLabel),
                        color = Color(0xFF2E7D32),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${(predictionConfidence * 100).toInt()}%",
                        color = Color(0xFF2E7D32),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
            if (predictionLabel != null) Spacer(Modifier.width(6.dp))
            ModelPicker(
                options = modelOptions,
                selected = activeModelName,
                onSelect = onModelPick,
            )
            Spacer(Modifier.width(6.dp))
            WrittenChip(
                count = writtenCount,
                onClearCurrent = onClearCurrent,
                onClearAll = onClearAll,
            )
        }
    }
}

/** 长按弹出 [清理当前 / 清理全部] 菜单. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WrittenChip(count: Long, onClearCurrent: () -> Unit, onClearAll: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFE7F0FE))
                .combinedClickable(
                    onClick = {},
                    onLongClick = { expanded = true },
                )
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "已存",
                color = Color(0xFF3B82F6),
                fontSize = 10.sp,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                count.toString(),
                color = Color(0xFF3B82F6),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = {
                    Text("清理当前", color = Color(0xFFB4531F), fontSize = 12.sp)
                },
                onClick = { onClearCurrent(); expanded = false },
            )
            DropdownMenuItem(
                text = {
                    Text("清理全部", color = Color(0xFFC0392B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                },
                onClick = { onClearAll(); expanded = false },
            )
        }
    }
}

@Composable
private fun ModelPicker(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    PickerChip(
        value = selected,
        options = options.map { it to it },
        selectedKey = selected,
        onSelect = onSelect,
        monospace = true,
    )
}

/**
 * 通用下拉 chip: 显示当前值 + ▾, 点击弹菜单.
 * `options` 是 (标签, 值) 对, `selectedKey` 用来在菜单里高亮当前项.
 */
@Composable
private fun <T> PickerChip(
    value: String,
    options: List<Pair<String, T>>,
    selectedKey: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    monospace: Boolean = false,
    // fill=true: 内层 Row 撑满 modifier (tag/direction 行需要); 默认 wrap-content (CommandBar 里的模型下拉).
    fill: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        val rowModifier = Modifier
            .then(if (fill) Modifier.fillMaxWidth() else Modifier)
            .height(30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(15.dp))
            .clickable { expanded = true }
            .padding(horizontal = 10.dp)
        Row(
            rowModifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                value,
                color = Color(0xFF222222),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                modifier = if (fill) Modifier.weight(1f) else Modifier,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "▾",
                color = Color(0xFF6B7A85),
                fontSize = 11.sp,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (label, key) ->
                val isSelected = key == selectedKey
                DropdownMenuItem(
                    text = {
                        Text(
                            label,
                            color = if (isSelected) Color(0xFF3B82F6) else Color(0xFF222222),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                        )
                    },
                    onClick = {
                        onSelect(key)
                        expanded = false
                    },
                )
            }
        }
    }
}

/** 把分类器原始 label 转成 UI 显示的中文标签。 */
private fun handTagLabel(raw: String): String = when (raw) {
    "LEFT_HAND" -> "左手"
    "RIGHT_HAND" -> "右手"
    else -> HandTag.entries.firstOrNull { it.name == raw }?.label ?: raw
}


/**
 * 用 HorizontalPager 做"无限循环左右切页", 每页内部再纵向滚动 + 横向色块条,
 * 这样四个方向都能不停地滑, 参与者不需要主动重置。
 * 页数用 Int.MAX_VALUE, 初始锚在中间, 视觉上双向都能无限翻。
 */
@Composable
private fun ScrollablePlayground() {
    // 用一个大但有限的虚拟页数, 初始锚中间, 双向都够翻 500 页 ≈ 视觉上"无限循环";
    // 不用 Int.MAX_VALUE 是因为 Compose 1.7.3 PagerState 内部乘法在极大索引下会溢出, 造成 NPE。
    val virtualPageCount = 1000
    val startPage = virtualPageCount / 2
    val pagerState = rememberPagerState(initialPage = startPage) { virtualPageCount }
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
    ) { index ->
        // 每页换个 variant, 让 4 种不同"版式"循环出现, 增加真实感;
        // % 后可能为负 (Kotlin 保留符号), 再加 4 % 4 保证非负。
        val variant = ((index % 4) + 4) % 4
        PlaygroundPage(variant = variant, pageIndex = index)
    }
}

@Composable
private fun PlaygroundPage(variant: Int, pageIndex: Int) {
    // 纵向也做成"无限循环":
    // - 内层 VerticalPager 每页是一屏内容, 双向都能翻很多页, 视觉上等同"无限下拉/上拉"
    // - snap 到整页, 相邻页之间是一个自然的方向性 SCROLL 会话
    val vPageCount = 1000
    val vStart = vPageCount / 2
    val vPagerState = rememberPagerState(initialPage = vStart) { vPageCount }
    VerticalPager(
        state = vPagerState,
        modifier = Modifier.fillMaxSize(),
    ) { row ->
        // 用 pageIndex + row 一起决定内容, 让水平 + 竖直翻页都能看出变化
        val s = pageIndex + row
        Column(
            Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
        ) {
            when (variant) {
                0 -> {
                    SectionTitle("为你推荐 · P${pageIndex}·${row}")
                    HorizontalTiles(seed = s, count = 12, hues = tileHuesA)
                    Spacer(Modifier.height(12.dp))
                    SectionTitle("每日精选")
                    HorizontalTiles(seed = s + 1, count = 12, hues = tileHuesB)
                }
                1 -> {
                    SectionTitle("视频 · P${pageIndex}·${row}")
                    HorizontalTiles(seed = s, count = 12, hues = tileHuesA, tall = true)
                }
                2 -> {
                    SectionTitle("发现更多 · P${pageIndex}·${row}")
                    HorizontalTiles(seed = s, count = 12, hues = tileHuesC)
                    Spacer(Modifier.height(12.dp))
                    SectionTitle("话题")
                    FeedCards(seed = s + 1, count = 3)
                }
                else -> {
                    SectionTitle("动态 · P${pageIndex}·${row}")
                    FeedCards(seed = s, count = 4)
                    Spacer(Modifier.height(12.dp))
                    HorizontalTiles(seed = s + 1, count = 12, hues = tileHuesC)
                }
            }
        }
    }
}

private val tileHuesA = listOf(
    Color(0xFFF87171), Color(0xFFFB923C), Color(0xFFFBBF24), Color(0xFF34D399),
    Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFFF472B6),
)
private val tileHuesB = listOf(
    Color(0xFF93C5FD), Color(0xFF6EE7B7), Color(0xFFFCD34D), Color(0xFFFDBA74),
    Color(0xFFC4B5FD), Color(0xFFFCA5A5),
)
private val tileHuesC = listOf(
    Color(0xFF64748B), Color(0xFF0EA5E9), Color(0xFF14B8A6), Color(0xFFF59E0B),
    Color(0xFFEC4899), Color(0xFF8B5CF6),
)

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = Color(0xFF333333),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun HorizontalTiles(seed: Int, count: Int, hues: List<Color>, tall: Boolean = false) {
    val hScroll = rememberScrollState()
    Row(
        Modifier
            .horizontalScroll(hScroll)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(count) { i ->
            val color = hues[(seed * 7 + i * 3) % hues.size]
            Box(
                Modifier
                    .size(width = if (tall) 120.dp else 140.dp, height = if (tall) 180.dp else 100.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color),
                contentAlignment = Alignment.BottomStart,
            ) {
                Text(
                    "#${seed + 1}-${i + 1}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedCards(seed: Int, count: Int) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(count) { i ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF6F7FB))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val tone = tileHuesB[(seed * 5 + i) % tileHuesB.size]
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(tone),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "话题标题 ${seed + 1}-${i + 1}",
                        color = Color(0xFF222222),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "这里是一段占位描述, 用于模拟真实内容的密度和滚动体验。",
                        color = Color(0xFF888888),
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun TagPicker(selected: HandTag?, onSelect: (HandTag?) -> Unit, modifier: Modifier = Modifier) {
    val options = listOf<Pair<String, HandTag?>>("未选择" to null) +
        HandTag.entries.map { it.label to it }
    PickerChip(
        value = selected?.label ?: "选手指",
        options = options,
        selectedKey = selected,
        onSelect = onSelect,
        modifier = modifier,
        fill = true,
    )
}

// 覆盖旧 Slider 的 [0.2%, 6%] 区间, 档位视觉区分足够大.
private val SAMPLE_STEP_PRESETS: List<Float> =
    listOf(0.002f, 0.005f, 0.01f, 0.015f, 0.02f, 0.03f, 0.04f, 0.06f)

private fun formatStepPct(value: Float): String {
    val p = (value * 1000f).toInt() / 10f
    return if (p == p.toInt().toFloat()) "${p.toInt()}%" else "$p%"
}

@Composable
private fun SampleStepPicker(value: Float, onChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    // 把当前 value 吸附到最近的档位, 避免下拉里没有高亮项.
    val nearest = SAMPLE_STEP_PRESETS.minByOrNull { kotlin.math.abs(it - value) } ?: value
    PickerChip(
        value = "间距 ${formatStepPct(nearest)}",
        options = SAMPLE_STEP_PRESETS.map { formatStepPct(it) to it },
        selectedKey = nearest,
        onSelect = onChange,
        monospace = true,
        modifier = modifier,
        fill = true,
    )
}

@Composable
private fun DirectionPicker(selected: Direction?, onSelect: (Direction?) -> Unit, modifier: Modifier = Modifier) {
    val options = listOf<Pair<String, Direction?>>("未选择" to null) +
        Direction.entries.map { it.label to it }
    PickerChip(
        value = selected?.label ?: "选方向",
        options = options,
        selectedKey = selected,
        onSelect = onSelect,
        modifier = modifier,
        fill = true,
    )
}
