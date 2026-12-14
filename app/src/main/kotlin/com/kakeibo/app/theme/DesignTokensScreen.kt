package com.kakeibo.app.theme

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kakeibo.core.Category
import com.kakeibo.core.Yen

@Composable
fun DesignTokensScreen() {
    val colors = LocalKakeiboColors.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Design Tokens",
                style = MaterialTheme.typography.displayLarge,
                color = colors.text
            )
            Spacer(modifier = Modifier.height(8.dp))
            semanticColorRow("background", colors.background, colors)
            semanticColorRow("surface", colors.surface, colors)
            semanticColorRow("text", colors.text, colors)
            semanticColorRow("secondaryText", colors.secondaryText, colors)
            semanticColorRow("accent", colors.accent, colors)
            semanticColorRow("destructive", colors.destructive, colors)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Category Badges",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.text
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Category.values()) { category ->
                    CategoryBadge(category = category, colors = colors)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Type Scale & Amounts",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.text
            )
            TypeScaleSamples(colors = colors)
        }
    }
}

@Composable
private fun semanticColorRow(name: String, color: Color, colors: KakeiboColors) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(32.dp).background(color)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = name, style = MaterialTheme.typography.labelLarge, color = colors.text)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = color.value.toString(16).padStart(8, '0'), style = MaterialTheme.typography.bodyLarge, color = colors.secondaryText)
    }
}

@Composable
private fun CategoryBadge(category: Category, colors: KakeiboColors) {
    val color = categoryColor(darkTheme = colors.background == Color(0xFF0F0F0F), category)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = color)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                text = CategoryIcons[category] ?: "?",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = category.en,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        }
    }
}

@Composable
private fun TypeScaleSamples(colors: KakeiboColors) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Display", style = MaterialTheme.typography.displayLarge, color = colors.text)
        Text(text = "Title", style = MaterialTheme.typography.titleLarge, color = colors.text)
        Text(text = "Headline", style = MaterialTheme.typography.headlineMedium, color = colors.text)
        Text(text = "Body", style = MaterialTheme.typography.bodyLarge, color = colors.text)
        Text(text = "Label", style = MaterialTheme.typography.labelLarge, color = colors.text)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Amounts (tabular digits)", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = Yen.format(0), style = KakeiboTextStyles.amount, color = colors.text)
            Text(text = Yen.format(1234), style = KakeiboTextStyles.amount, color = colors.text)
            Text(text = Yen.format(-500), style = KakeiboTextStyles.amount, color = colors.text)
            Text(text = Yen.format(12345), style = KakeiboTextStyles.amount, color = colors.text)
            Text(text = Yen.format(-1234), style = KakeiboTextStyles.amount, color = colors.text)
        }
    }
}

@Composable
fun PreviewDesignTokensScreen() {
    DesignTokensScreen()
}
