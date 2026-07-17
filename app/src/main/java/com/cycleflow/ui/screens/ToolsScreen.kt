package com.cycleflow.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cycleflow.data.HealthTool
import com.cycleflow.data.ToolCategory
import com.cycleflow.data.ToolsData
import com.cycleflow.ui.components.AdLabel
import com.cycleflow.ui.components.BannerAdView
import com.cycleflow.ui.components.CycleFlowTopBar
import com.cycleflow.ui.components.NativeAdCard
import com.cycleflow.ui.theme.*
import com.cycleflow.viewmodel.CycleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(viewModel: CycleViewModel? = null) {
    var selectedTool by remember { mutableStateOf<HealthTool?>(null) }
    var expandedCategories by remember { mutableStateOf(ToolCategory.entries.associateWith { true }) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTools = if (searchQuery.isBlank()) ToolsData.allTools
    else ToolsData.allTools.filter { it.name.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            CycleFlowTopBar(title = "Health Tools")
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search 42 tools...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
        }

        item {
            Text(
                "${filteredTools.size} tools available",
                style = MaterialTheme.typography.bodySmall,
                color = Gray500,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        if (searchQuery.isNotBlank()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }
            items(filteredTools.chunked(2)) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { tool ->
                        ToolCard(
                            tool = tool,
                            onClick = { selectedTool = tool },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size < 2) Spacer(modifier = Modifier.weight(1f))
                }
            }
        } else {
            ToolCategory.entries.forEach { category ->
                val tools = ToolsData.getToolsByCategory(category)
                if (tools.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        CategoryHeader(
                            category = category,
                            isExpanded = expandedCategories[category] ?: true,
                            onToggle = { expandedCategories = expandedCategories.toMutableMap().also { it[category] = !(it[category] ?: true) } }
                        )
                    }
                    if (expandedCategories[category] == true) {
                        items(tools.chunked(2)) { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { tool ->
                                    ToolCard(
                                        tool = tool,
                                        onClick = { selectedTool = tool },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (row.size < 2) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Native Ad
        item {
            NativeAdCard(modifier = Modifier.padding(horizontal = 12.dp))
        }

        // Banner Ad
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                AdLabel()
                BannerAdView()
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (selectedTool != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedTool = null },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ToolDetailContent(tool = selectedTool!!, onClose = { selectedTool = null })
        }
    }
}

@Composable
private fun CategoryHeader(
    category: ToolCategory,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = ToolsData.categoryIcons[category] ?: Icons.Filled.Category,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${ToolsData.getToolsByCategory(category).size}",
                style = MaterialTheme.typography.labelMedium,
                color = Gray500
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ToolCard(
    tool: HealthTool,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tool.color.copy(alpha = 0.12f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = null,
                        tint = tool.color,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = tool.name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
                maxLines = 2
            )
        }
    }
}
