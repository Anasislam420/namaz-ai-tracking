package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicKnowledgeItem
import com.example.data.model.KnowledgeCategory
import com.example.data.model.VerifiedIslamicLibrary
import com.example.i18n.AppStrings
import com.example.ui.components.EmptyState
import com.example.ui.components.PremiumCard
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val isBn = language == AppLanguage.BN
    val extended = SalahTheme.colors
    var selectedCategory by remember { mutableStateOf<KnowledgeCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val filteredItems = remember(selectedCategory, searchQuery) {
        VerifiedIslamicLibrary.items.filter { item ->
            val matchCat = selectedCategory == null || item.category == selectedCategory
            val q = searchQuery.trim()
            val matchText = q.isBlank() ||
                item.titleEn.contains(q, ignoreCase = true) ||
                item.titleBn.contains(q, ignoreCase = true) ||
                item.meaningEn.contains(q, ignoreCase = true) ||
                item.meaningBn.contains(q, ignoreCase = true) ||
                item.reference.contains(q, ignoreCase = true)
            matchCat && matchText
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                windowInsets = WindowInsets(0.dp),
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = extended.surfaceLevel1.copy(alpha = 0.94f)
                ),
                title = { Text(strings.islamicLibrary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("library_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.cancel)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.librarySearchHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = SalahRadius.pill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SalahSpacing.lg, vertical = SalahSpacing.sm)
                        .testTag("library_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = SalahSpacing.lg, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        shape = SalahRadius.pill,
                        label = { Text(strings.allLabel) }
                    )
                    KnowledgeCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            shape = SalahRadius.pill,
                            label = { Text(if (isBn) cat.titleBn else cat.titleEn) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = SalahSpacing.lg, vertical = SalahSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
                ) {
                    if (filteredItems.isEmpty()) {
                        item {
                            EmptyState(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                title = strings.emptyLibraryTitle,
                                subtitle = strings.emptyLibrarySubtitle
                            )
                        }
                    } else {
                        items(filteredItems, key = { it.id }) { item ->
                            IslamicKnowledgeCard(
                                item = item,
                                isBn = isBn,
                                strings = strings
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslamicKnowledgeCard(
    item: IslamicKnowledgeItem,
    isBn: Boolean,
    strings: AppStrings
) {
    val extended = SalahTheme.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val shareText = buildString {
        appendLine(if (isBn) item.titleBn else item.titleEn)
        appendLine()
        appendLine(item.arabicText)
        if (isBn && item.banglaPronunciation.isNotBlank()) {
            appendLine()
            appendLine(item.banglaPronunciation)
        }
        appendLine()
        appendLine(if (isBn) item.meaningBn else item.meaningEn)
        appendLine("— ${item.reference}")
    }

    PremiumCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isBn) item.titleBn else item.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(SalahSpacing.sm))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = SalahRadius.pill
            ) {
                Text(
                    text = if (isBn) item.category.titleBn else item.category.titleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(SalahSpacing.md))

        Surface(
            color = extended.paperCard,
            shape = SalahRadius.inner,
            border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = item.arabicText,
                fontFamily = AmiriArabicFamily,
                fontSize = 24.sp,
                lineHeight = 40.sp,
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SalahSpacing.lg)
            )
        }

        if (isBn && item.banglaPronunciation.isNotBlank()) {
            Spacer(Modifier.height(SalahSpacing.md))
            Text(
                text = item.banglaPronunciation,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(Modifier.height(SalahSpacing.sm))
        Text(
            text = if (isBn) item.meaningBn else item.meaningEn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(SalahSpacing.md))
        HorizontalDivider(color = extended.cardBorder)
        Spacer(Modifier.height(SalahSpacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = extended.surfaceLevel2,
                shape = SalahRadius.pill,
                border = BorderStroke(1.dp, extended.cardBorder),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = extended.goldHighlight,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = item.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(shareText))
                        Toast.makeText(context, strings.copiedToast, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = strings.copyAction,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, strings.shareAction))
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = strings.shareAction,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
