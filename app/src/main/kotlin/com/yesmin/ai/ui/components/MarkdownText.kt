package com.yesmin.ai.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Block(val text: String, val isCode: Boolean, val lang: String = "")

private fun splitBlocks(src: String): List<Block> {
    val out = ArrayList<Block>()
    val buf = StringBuilder()
    var inCode = false
    var lang = ""
    for (line in src.lines()) {
        if (line.trimStart().startsWith("```")) {
            if (inCode) { out.add(Block(buf.toString().trimEnd('\n'), true, lang)); inCode = false }
            else {
                if (buf.isNotBlank()) out.add(Block(buf.toString().trimEnd('\n'), false))
                lang = line.trim().removePrefix("```").trim()
                inCode = true
            }
            buf.clear()
        } else {
            buf.append(line).append('\n')
        }
    }
    if (buf.isNotBlank()) out.add(Block(buf.toString().trimEnd('\n'), inCode, lang)) // unclosed fence while streaming
    return out
}

private fun AnnotatedString.Builder.appendInline(line: String) {
    var i = 0
    while (i < line.length) {
        if (line.startsWith("**", i)) {
            val e = line.indexOf("**", i + 2)
            if (e > 0) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(line.substring(i + 2, e)) }
                i = e + 2
                continue
            }
        }
        if (line[i] == '`') {
            val e = line.indexOf('`', i + 1)
            if (e > 0) {
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0x33FFFFFF))) {
                    append(line.substring(i + 1, e))
                }
                i = e + 1
                continue
            }
        }
        append(line[i])
        i++
    }
}

private fun inline(src: String): AnnotatedString = buildAnnotatedString {
    src.lines().forEachIndexed { idx, raw ->
        if (idx > 0) append("\n")
        var line = raw
        var heading = false
        val h = Regex("^#{1,6}\\s+").find(line)
        if (h != null) { line = line.removeRange(h.range); heading = true }
        else if (line.startsWith("- ") || line.startsWith("* ")) line = "• " + line.drop(2)
        if (heading) withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp)) { appendInline(line) }
        else appendInline(line)
    }
}

/** Lightweight Markdown: headings, bullets, **bold**, `code` and fenced code blocks with copy button. */
@Composable
fun MarkdownText(text: String, color: Color) {
    val blocks = remember(text) { splitBlocks(text) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEach { b ->
            if (b.isCode) CodeBlock(b.text, b.lang)
            else Text(inline(b.text), color = color, fontSize = 15.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
private fun CodeBlock(code: String, lang: String) {
    val clipboard = LocalClipboardManager.current
    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF0D0F1E)) {
        Box {
            Column(Modifier.padding(10.dp)) {
                if (lang.isNotEmpty()) Text(lang, color = Color(0xFF22D3EE), fontSize = 11.sp)
                Text(
                    code,
                    color = Color(0xFFE8EAF6),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(end = 28.dp)
                )
            }
            IconButton(
                onClick = { clipboard.setText(AnnotatedString(code)) },
                modifier = Modifier.align(Alignment.TopEnd)
            ) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = Color(0xFF9AA0C0)) }
        }
    }
}
