package com.newoether.agora.ui.chat.message

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.compose.LocalMarkdownColors
import com.mikepenz.markdown.compose.LocalMarkdownDimens
import com.mikepenz.markdown.compose.components.MarkdownComponentModel
import com.mikepenz.markdown.compose.elements.LocalTableRowIndex
import com.mikepenz.markdown.compose.elements.MarkdownTable
import com.mikepenz.markdown.compose.elements.MarkdownTableHeader
import com.mikepenz.markdown.compose.elements.MarkdownTableRow
import com.mikepenz.markdown.model.MarkdownColors
import com.mikepenz.markdown.model.MarkdownDimens
import com.mikepenz.markdown.model.MarkdownTypography
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMTokenTypes.CELL

/**
 * MarkdownTable draws the GFM delimiter row as a MarkdownDivider using dividerColor. A 0dp
 * thickness would still render as a hairline, so the divider is made transparent instead.
 * Table cells only hold inline content, so no other divider lives inside this scope.
 * Both table paths retain their existing layout and share the code shell's 24 dp corners.
 */
@Composable
internal fun WithoutTableHeaderDivider(content: @Composable () -> Unit) {
    val base = LocalMarkdownColors.current
    val colors = remember(base) {
        object : MarkdownColors by base {
            override val dividerColor: Color = Color.Transparent
        }
    }
    val baseDimens = LocalMarkdownDimens.current
    val dimens = remember(baseDimens) {
        object : MarkdownDimens by baseDimens {
            override val tableCornerSize = 24.dp
        }
    }
    CompositionLocalProvider(
        LocalMarkdownColors provides colors,
        LocalMarkdownDimens provides dimens,
        content = content,
    )
}

@Composable
private fun OverflowFriendlyMarkdownTable(model: MarkdownComponentModel) = WithoutTableHeaderDivider {
    MarkdownTable(
        content = model.content,
        node = model.node,
        style = model.typography.table,
        headerBlock = { content, header, tableWidth, style ->
            MarkdownTableHeader(
                content = content,
                header = header,
                tableWidth = tableWidth,
                style = style,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Clip,
            )
        },
        rowBlock = { content, row, tableWidth, style ->
            MarkdownTableRow(
                content = content,
                header = row,
                tableWidth = tableWidth,
                style = style,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Clip,
            )
        },
    )
}

@Composable
internal fun SearchHighlightedMarkdownTable(
    model: MarkdownComponentModel,
    spec: SearchHighlightSpec? = null,
    highlightColor: Color = SearchHighlightBackground,
    activeHighlightColor: Color = ActiveSearchHighlightBackground,
) = WithoutTableHeaderDivider {
    MarkdownTable(
        content = model.content,
        node = model.node,
        style = model.typography.table,
        headerBlock = { content, header, tableWidth, style ->
            SearchHighlightedMarkdownTableRow(
                content = content,
                row = header,
                tableWidth = tableWidth,
                style = style,
                typography = model.typography,
                isHeader = true,
                spec = spec,
                highlightColor = highlightColor,
                activeHighlightColor = activeHighlightColor,
            )
        },
        rowBlock = { content, row, tableWidth, style ->
            SearchHighlightedMarkdownTableRow(
                content = content,
                row = row,
                tableWidth = tableWidth,
                style = style,
                typography = model.typography,
                isHeader = false,
                spec = spec,
                highlightColor = highlightColor,
                activeHighlightColor = activeHighlightColor,
            )
        },
    )
}

@Composable
private fun SearchHighlightedMarkdownTableRow(
    content: String,
    row: ASTNode,
    tableWidth: androidx.compose.ui.unit.Dp,
    style: TextStyle,
    typography: MarkdownTypography,
    isHeader: Boolean,
    spec: SearchHighlightSpec?,
    highlightColor: Color,
    activeHighlightColor: Color,
) {
    val rowIndex = if (isHeader) 0 else LocalTableRowIndex.current
    val rowModifier = if (isHeader) {
        Modifier.widthIn(tableWidth).height(IntrinsicSize.Max)
    } else {
        Modifier.widthIn(tableWidth)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = rowModifier,
    ) {
        row.children.filter { it.type == CELL }.forEachIndexed { columnIndex, cell ->
            Column(
                modifier = Modifier
                    .padding(LocalMarkdownDimens.current.tableCellPadding)
                    .weight(1f)
                    .semantics {
                        if (isHeader) heading()
                        collectionItemInfo = CollectionItemInfo(
                            rowIndex = rowIndex,
                            rowSpan = 1,
                            columnIndex = columnIndex,
                            columnSpan = 1,
                        )
                    },
            ) {
                SearchHighlightedMarkdownText(
                    model = MarkdownComponentModel(
                        content = content,
                        node = cell,
                        typography = typography,
                    ),
                    style = if (isHeader) style.copy(fontWeight = FontWeight.Bold, textDirection = TextDirection.Ltr) else style.copy(textDirection = TextDirection.Ltr),
                    spec = spec,
                    highlightColor = highlightColor,
                    activeHighlightColor = activeHighlightColor,
                )
            }
        }
    }
}
