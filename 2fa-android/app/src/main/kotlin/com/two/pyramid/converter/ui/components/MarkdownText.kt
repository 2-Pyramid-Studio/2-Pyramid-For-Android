package com.two.pyramid.converter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.PaperColors
import com.two.pyramid.converter.ui.theme.TwoFAShapes

// ◈ 零依赖 Markdown → Compose 渲染器（2.5.0 法律阅读器使用）
//
// 覆盖法律文档实际语法：#/##/### 标题、段落（软换行智能拼接，中文不插空格）、**粗体**、
// *斜体*、行内 `code`、[text](url) 链接、无序/有序列表（含缩进嵌套与续行）、> 引用、
// | 表格 |（表头 + 分隔行，单元格内支持链接/代码/粗体，横向滚动）、``` 代码块、--- 分隔线。
// 未知结构降级为普通段落纯文本；解析与渲染都不抛异常。
//
// 样式只用 Paper.colors / AppText / TwoFAShapes：暖纸墨、发丝线、无投影、无蓝色；
// 字重上限 600（粗体 = SemiBold），链接 = accent 可点。不引入任何第三方 Markdown 库。

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    onLinkClick: (String) -> Unit = {},
) {
    val c = Paper.colors
    val blocks = remember(markdown) {
        runCatching { parseMarkdown(markdown) }
            .getOrElse { listOf(MdBlock.Paragraph(markdown)) }
    }
    val linkClick by rememberUpdatedState(onLinkClick)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        blocks.forEachIndexed { index, block ->
            key(index) {
                MarkdownBlockView(block, c) { url -> linkClick(url) }
            }
        }
    }
}

// ── 数据模型（纯数据；解析逻辑与 Compose 无关，方便静态/单测校验）──────────

internal sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class CodeBlock(val code: String) : MdBlock
    data class Quote(val text: String) : MdBlock
    data class ListBlock(val items: List<MdListItem>) : MdBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MdBlock
    data object Rule : MdBlock
}

internal data class MdListItem(val level: Int, val marker: String, val text: String)

internal data class InlineNode(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val code: Boolean = false,
    val link: String? = null,
)

// ── 块级解析 ────────────────────────────────────────────────────────────

private val HEADING_RE = Regex("""^(#{1,6})\s+(.*)$""")
private val RULE_RE = Regex("""^\s{0,3}([-*_])(\s*\1){2,}\s*$""")
private val QUOTE_RE = Regex("""^\s*>\s?(.*)$""")
private val LIST_RE = Regex("""^(\s*)([-*+]|\d+[.)])\s+(.*)$""")
private val TABLE_SEP_CELL_RE = Regex("""^:?-{2,}:?$""")
private val FENCE_RE = Regex("""^\s*```.*$""")

internal fun parseMarkdown(markdown: String): List<MdBlock> {
    val lines = markdown.replace("\r\n", "\n").replace('\r', '\n').split('\n')
    val blocks = ArrayList<MdBlock>()
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            i++
            continue
        }
        // 代码块（``` 围栏；未闭合时收集到文件末尾，不抛异常）
        if (FENCE_RE.matches(line)) {
            val code = StringBuilder()
            i++
            while (i < lines.size && !FENCE_RE.matches(lines[i])) {
                if (code.isNotEmpty()) code.append('\n')
                code.append(lines[i])
                i++
            }
            if (i < lines.size) i++
            blocks.add(MdBlock.CodeBlock(code.toString()))
            continue
        }
        // 标题
        val heading = HEADING_RE.matchEntire(trimmed)
        if (heading != null) {
            val level = heading.groupValues[1].length
            val text = heading.groupValues[2].trim().trimEnd('#').trim()
            blocks.add(MdBlock.Heading(level, text))
            i++
            continue
        }
        // 分隔线
        if (RULE_RE.matches(line)) {
            blocks.add(MdBlock.Rule)
            i++
            continue
        }
        // 引用（连续 > 行）
        if (QUOTE_RE.matches(line)) {
            val parts = ArrayList<String>()
            while (i < lines.size) {
                val q = QUOTE_RE.matchEntire(lines[i]) ?: break
                parts.add(q.groupValues[1].trim())
                i++
            }
            blocks.add(MdBlock.Quote(softJoin(parts)))
            continue
        }
        // 表格（连续 | 行；表头 + |---| 分隔行 + 数据行）
        if (isTableLine(line)) {
            val tableLines = ArrayList<String>()
            while (i < lines.size && isTableLine(lines[i])) {
                tableLines.add(lines[i].trim())
                i++
            }
            val table = parseTable(tableLines)
            if (table != null) {
                blocks.add(table)
            } else {
                blocks.add(MdBlock.Paragraph(tableLines.joinToString(" ")))
            }
            continue
        }
        // 列表（无序/有序、缩进嵌套、续行）
        val firstList = LIST_RE.matchEntire(line)
        if (firstList != null) {
            val items = ArrayList<MdListItem>()
            while (i < lines.size) {
                val raw = lines[i]
                if (raw.trim().isEmpty()) break
                val m = LIST_RE.matchEntire(raw)
                if (m != null) {
                    val indent = m.groupValues[1].length
                    val rawMarker = m.groupValues[2]
                    val level = (indent / 2).coerceIn(0, 4)
                    val marker = if (rawMarker == "-" || rawMarker == "*" || rawMarker == "+") "•" else rawMarker
                    items.add(MdListItem(level, marker, m.groupValues[3].trim()))
                    i++
                } else if (items.isNotEmpty() && !isBlockStart(raw)) {
                    // 续行：并入上一项（中文软换行不插空格）
                    val last = items.removeAt(items.lastIndex)
                    items.add(last.copy(text = softJoin(listOf(last.text, raw.trim()))))
                    i++
                } else {
                    break
                }
            }
            blocks.add(MdBlock.ListBlock(items))
            if (i < lines.size && lines[i].trim().isEmpty()) i++
            continue
        }
        // 段落
        val parts = ArrayList<String>()
        while (i < lines.size) {
            val raw = lines[i]
            if (raw.trim().isEmpty() || isBlockStart(raw)) break
            parts.add(raw.trim())
            i++
        }
        if (parts.isNotEmpty()) {
            blocks.add(MdBlock.Paragraph(softJoin(parts)))
        } else {
            // 兜底：理论上不会走到；保证循环推进、绝不卡死
            blocks.add(MdBlock.Paragraph(trimmed))
            i++
        }
    }
    return blocks
}

private fun isTableLine(line: String): Boolean = line.trim().startsWith("|")

private fun isBlockStart(raw: String): Boolean {
    val t = raw.trimStart()
    if (t.isEmpty()) return true
    if (FENCE_RE.matches(raw)) return true
    if (HEADING_RE.matches(t)) return true
    if (RULE_RE.matches(raw)) return true
    if (t.startsWith(">")) return true
    if (isTableLine(raw)) return true
    if (LIST_RE.matches(raw)) return true
    return false
}

private fun splitTableRow(line: String): List<String> {
    var t = line.trim()
    if (t.startsWith("|")) t = t.substring(1)
    if (t.endsWith("|")) t = t.substring(0, t.length - 1)
    return t.split('|').map { it.trim() }
}

private fun parseTable(lines: List<String>): MdBlock.Table? {
    if (lines.size < 2) return null
    val header = splitTableRow(lines[0])
    if (header.isEmpty() || header.all { it.isEmpty() }) return null
    val sep = splitTableRow(lines[1])
    if (sep.isEmpty() || !sep.all { TABLE_SEP_CELL_RE.matches(it) }) return null
    val rows = ArrayList<List<String>>()
    for (idx in 2 until lines.size) {
        val cells = splitTableRow(lines[idx])
        if (cells.isEmpty()) continue
        val normalized = ArrayList<String>(header.size)
        for (c in header.indices) normalized.add(cells.getOrElse(c) { "" })
        rows.add(normalized)
    }
    return MdBlock.Table(header, rows)
}

// 软换行拼接：两侧任一是 CJK（或空白）时直接相接，否则补一个空格。
internal fun softJoin(parts: List<String>): String {
    val sb = StringBuilder()
    for (raw in parts) {
        val part = raw.trim()
        if (part.isEmpty()) continue
        if (sb.isEmpty()) {
            sb.append(part)
            continue
        }
        val prev = sb[sb.length - 1]
        val next = part[0]
        if (prev.isWhitespace() || next.isWhitespace() || isCjk(prev) || isCjk(next)) {
            sb.append(part)
        } else {
            sb.append(' ').append(part)
        }
    }
    return sb.toString()
}

private fun isCjk(c: Char): Boolean =
    c in '\u2E80'..'\u9FFF' || c in '\uF900'..'\uFAFF' || c in '\uFF00'..'\uFFEF'

// ── 行内解析 ────────────────────────────────────────────────────────────

internal fun parseInline(text: String): List<InlineNode> {
    val nodes = ArrayList<InlineNode>()
    val plain = StringBuilder()
    var bold = false
    var italic = false
    var i = 0

    fun flush() {
        if (plain.isNotEmpty()) {
            nodes.add(InlineNode(plain.toString(), bold, italic, code = false, link = null))
            plain.setLength(0)
        }
    }

    while (i < text.length) {
        val ch = text[i]
        when {
            ch == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end > i + 1) {
                    flush()
                    nodes.add(InlineNode(text.substring(i + 1, end), bold, italic, code = true, link = null))
                    i = end + 1
                } else {
                    plain.append(ch)
                    i++
                }
            }
            ch == '*' && i + 1 < text.length && text[i + 1] == '*' -> {
                flush()
                bold = !bold
                i += 2
            }
            ch == '*' -> {
                val end = findItalicClose(text, i + 1)
                if (end > i + 1) {
                    flush()
                    for (node in parseInline(text.substring(i + 1, end))) {
                        nodes.add(
                            node.copy(
                                bold = node.bold || bold,
                                italic = !node.italic,
                                link = node.link,
                            )
                        )
                    }
                    i = end + 1
                } else {
                    plain.append(ch)
                    i++
                }
            }
            ch == '[' -> {
                val closeText = text.indexOf("](", i + 1)
                if (closeText > i) {
                    val closeUrl = text.indexOf(')', closeText + 2)
                    if (closeUrl > closeText + 2) {
                        val linkText = text.substring(i + 1, closeText)
                        val url = text.substring(closeText + 2, closeUrl).trim()
                        flush()
                        val inner = parseInline(linkText)
                        if (inner.isEmpty()) {
                            nodes.add(InlineNode(linkText, bold, italic, code = false, link = url))
                        } else {
                            for (node in inner) {
                                nodes.add(
                                    node.copy(
                                        bold = node.bold || bold,
                                        italic = node.italic || italic,
                                        link = url,
                                    )
                                )
                            }
                        }
                        i = closeUrl + 1
                    } else {
                        plain.append(ch)
                        i++
                    }
                } else {
                    plain.append(ch)
                    i++
                }
            }
            else -> {
                plain.append(ch)
                i++
            }
        }
    }
    flush()
    return mergeInline(nodes)
}

private fun findItalicClose(text: String, from: Int): Int {
    var j = from
    while (j < text.length) {
        if (text[j] == '*') {
            if (j + 1 < text.length && text[j + 1] == '*') {
                j += 2
                continue
            }
            if (j > from) return j
        }
        j++
    }
    return -1
}

private fun mergeInline(nodes: List<InlineNode>): List<InlineNode> {
    val out = ArrayList<InlineNode>(nodes.size)
    for (n in nodes) {
        if (n.text.isEmpty()) continue
        val last = out.lastOrNull()
        if (last != null && last.bold == n.bold && last.italic == n.italic &&
            last.code == n.code && last.link == n.link
        ) {
            out[out.size - 1] = last.copy(text = last.text + n.text)
        } else {
            out.add(n)
        }
    }
    return out
}

// ── 渲染 ────────────────────────────────────────────────────────────────

private const val LINK_TAG = "md-link"

@Composable
private fun InlineMarkdown(
    text: String,
    style: TextStyle,
    color: Color,
    c: PaperColors,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val annotated = remember(text, style, color, c) { buildAnnotated(text, color, c) }
    ClickableText(
        text = annotated,
        modifier = modifier,
        style = style.copy(color = color),
        onClick = { offset ->
            annotated.getStringAnnotations(LINK_TAG, offset, offset).firstOrNull()?.let { onLinkClick(it.item) }
        },
    )
}

private fun buildAnnotated(text: String, baseColor: Color, c: PaperColors): AnnotatedString {
    val nodes = parseInline(text)
    return buildAnnotatedString {
        for (node in nodes) {
            val link = node.link
            if (link != null) pushStringAnnotation(LINK_TAG, link)
            val weight: FontWeight? = when {
                node.bold -> FontWeight.SemiBold
                link != null -> FontWeight.Medium
                else -> null
            }
            val nodeColor = when {
                link != null -> c.accent
                node.bold -> c.ink
                else -> Color.Unspecified
            }
            val decoration = if (link != null) TextDecoration.Underline else null
            val background = if (node.code) c.surface3 else Color.Unspecified
            val span = SpanStyle(
                color = nodeColor,
                fontWeight = weight,
                fontStyle = if (node.italic) FontStyle.Italic else null,
                fontFamily = if (node.code) FontFamily.Monospace else null,
                fontSize = if (node.code) 0.92.em else TextUnit.Unspecified,
                textDecoration = decoration,
                background = background,
            )
            val start = length
            append(node.text)
            addStyle(span, start, length)
            if (link != null) pop()        }
    }
}

@Composable
private fun MarkdownBlockView(block: MdBlock, c: PaperColors, onLinkClick: (String) -> Unit) {
    when (block) {
        is MdBlock.Heading -> {
            when (block.level) {
                // H1：24sp / 600（文档大标题由 Markdown 渲染；阅读页 meta 带不重复大标题）+ 下方发丝线
                1 -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                ) {
                    InlineMarkdown(
                        text = block.text,
                        style = AppText.pageTitle.copy(fontSize = 24.sp, lineHeight = 30.sp),
                        color = c.ink,
                        c = c,
                        onLinkClick = onLinkClick,
                    )
                    Spacer(Modifier.height(10.dp))
                    HairlineDivider()
                }
                // H2：16sp / 600；上方 14dp、下方 2dp（与容器 10dp 间距叠出章节呼吸）
                2 -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 2.dp),
                ) {
                    InlineMarkdown(block.text, AppText.subheading, c.ink, c, onLinkClick)
                }
                // H3：14sp / 600；上方 6dp
                else -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                ) {
                    InlineMarkdown(block.text, AppText.itemTitle, c.ink, c, onLinkClick)
                }
            }
        }
        is MdBlock.Paragraph -> InlineMarkdown(
            text = block.text,
            style = AppText.reading,
            color = c.ink2,
            c = c,
            onLinkClick = onLinkClick,
            modifier = Modifier.fillMaxWidth(),
        )
        is MdBlock.CodeBlock -> CodeBlockView(block.code, c)
        is MdBlock.Quote -> QuoteView(block.text, c, onLinkClick)
        is MdBlock.ListBlock -> MarkdownListView(block.items, c, onLinkClick)
        is MdBlock.Table -> MarkdownTableView(block, c, onLinkClick)
        // 分隔线：用轻标尺代替单条发丝线（桌面标尺语言的克制用法）
        MdBlock.Rule -> RulerLine(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            ticks = 24,
        )
    }
}

@Composable
private fun CodeBlockView(code: String, c: PaperColors) {
    val scroll = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TwoFAShapes.control)
            .background(c.surface3)
            .border(1.dp, c.hairline, TwoFAShapes.control)
            .horizontalScroll(scroll)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = code.trimEnd(),
            style = AppText.tagline.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            ),
            color = c.ink2,
        )
    }
}

@Composable
private fun QuoteView(text: String, c: PaperColors, onLinkClick: (String) -> Unit) {
    // 引用：左侧 2dp accent 竖线 + surface2 底（drawBehind 画线，避免 IntrinsicSize 与多行文本的坑）
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TwoFAShapes.control)
            .background(c.surface2)
            .drawBehind {
                drawRect(color = c.accent, size = Size(2.dp.toPx(), size.height))
            }
            .padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
    ) {
        InlineMarkdown(text, AppText.reading, c.ink2, c, onLinkClick, Modifier.fillMaxWidth())
    }
}

@Composable
private fun MarkdownListView(items: List<MdListItem>, c: PaperColors, onLinkClick: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = (item.level.coerceIn(0, 4) * 18).dp),
            ) {
                Text(
                    text = item.marker,
                    style = AppText.reading,
                    color = c.accent,
                    modifier = Modifier.width(24.dp),
                )
                InlineMarkdown(item.text, AppText.reading, c.ink2, c, onLinkClick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MarkdownTableView(table: MdBlock.Table, c: PaperColors, onLinkClick: (String) -> Unit) {
    val columnCount = maxOf(table.headers.size, table.rows.maxOfOrNull { it.size } ?: 0)
    if (columnCount == 0) return
    val widths = remember(table) {
        val measured = IntArray(columnCount) { 0 }
        fun measureRow(cells: List<String>) {
            for (i in 0 until columnCount) {
                val plain = parseInline(cells.getOrElse(i) { "" }).joinToString("") { it.text }
                val w = displayWidth(plain)
                if (w > measured[i]) measured[i] = w
            }
        }
        measureRow(table.headers)
        table.rows.forEach { measureRow(it) }
        measured.map { w -> (w * 6.9f + 24f).coerceIn(88f, 232f).dp }
    }
    val totalWidth = widths.fold(0.dp) { acc, w -> acc + w }
    val hScroll = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TwoFAShapes.control)
            .border(1.dp, c.hairlineStrong, TwoFAShapes.control)
            .horizontalScroll(hScroll),
    ) {
        Column(modifier = Modifier.width(totalWidth)) {
            MarkdownTableRow(table.headers, widths, columnCount, header = true, c = c, onLinkClick = onLinkClick)
            table.rows.forEach { row ->
                HairlineDivider(color = c.hairline)
                MarkdownTableRow(row, widths, columnCount, header = false, c = c, onLinkClick = onLinkClick)
            }
        }
    }
}

@Composable
private fun MarkdownTableRow(
    cells: List<String>,
    widths: List<Dp>,
    columnCount: Int,
    header: Boolean,
    c: PaperColors,
    onLinkClick: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (header) c.surface3 else Color.Transparent),
    ) {
        for (i in 0 until columnCount) {
            val style = if (header) {
                AppText.tagline.copy(fontWeight = FontWeight.SemiBold, lineHeight = 17.sp)
            } else {
                AppText.tagline.copy(lineHeight = 17.sp)
            }
            Box(
                modifier = Modifier
                    .width(widths[i])
                    .padding(horizontal = 8.dp, vertical = 7.dp),
            ) {
                InlineMarkdown(
                    text = cells.getOrElse(i) { "" },
                    style = style,
                    color = if (header) c.ink else c.ink2,
                    c = c,
                    onLinkClick = onLinkClick,
                )
            }
        }
    }
}

private fun displayWidth(text: String): Int {
    var w = 0
    for (ch in text) {
        w += if (isCjk(ch) || ch.code > 0x2E80) 2 else 1
    }
    return w
}
