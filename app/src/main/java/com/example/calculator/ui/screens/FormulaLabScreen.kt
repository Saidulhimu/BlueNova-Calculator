package com.example.calculator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.formula.FormulaDoc
import com.example.calculator.formula.FormulaEngine
import com.example.calculator.formula.FormulaResult
import com.example.calculator.i18n.AppStrings
import com.example.calculator.ui.components.GlassCard
import com.example.calculator.ui.viewmodel.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaLabScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val formulaInput by viewModel.formulaInput.collectAsState()
    val formulaResult by viewModel.formulaResult.collectAsState()
    val worksheetData by viewModel.worksheetData.collectAsState()
    val savedFormulas by viewModel.calculationRepository.allSavedFormulas.collectAsState(initial = emptyList())
    val userPrefs by viewModel.userPreferences.collectAsState()
    val lang = userPrefs.language

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showWorksheet by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var formulaSaveName by remember { mutableStateOf("") }

    val categories = listOf("All", "Math", "Financial", "Statistical", "Logical")
    val filteredDocs = remember(searchQuery, selectedCategory) {
        FormulaEngine.DOCUMENTED_FORMULAS.filter { doc ->
            val matchesCategory = selectedCategory == "All" || doc.category.equals(selectedCategory, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() || doc.name.contains(searchQuery, ignoreCase = true) || doc.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // TOP FORMULA INPUT & EVALUATION CARD
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueCard.copy(alpha = 0.8f),
            borderColor = ElectricBlue.copy(alpha = 0.6f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Formula Engine (Spreadsheet)",
                        color = IceBlue,
                        fontSize = 13.sp,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row {
                        IconButton(
                            onClick = {
                                val resText = when (val r = formulaResult) {
                                    is FormulaResult.NumberResult -> viewModel.formatNumber(r.value)
                                    is FormulaResult.BooleanResult -> r.value.toString().uppercase()
                                    is FormulaResult.TextResult -> r.value
                                    is FormulaResult.ErrorResult -> r.message
                                }
                                viewModel.copyToClipboard(resText, "Formula Result")
                            }
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy result", tint = IceBlue)
                        }
                        IconButton(
                            onClick = { showSaveDialog = true }
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = "Save formula", tint = CyanAccent)
                        }
                    }
                }

                OutlinedTextField(
                    value = formulaInput,
                    onValueChange = { viewModel.setFormulaInput(it) },
                    placeholder = { Text(AppStrings.get("formula_input_hint", lang), color = TextMuted, fontSize = 13.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = DarkBlueBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = DarkNavy.copy(alpha = 0.8f),
                        unfocusedContainerColor = DarkNavy.copy(alpha = 0.6f)
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 15.sp
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_formula")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Evaluation Result Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = DarkBlueSurface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Result:", color = IceBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        val (resultText, resultColor) = when (val r = formulaResult) {
                            is FormulaResult.NumberResult -> viewModel.formatNumber(r.value) to NeonCyan
                            is FormulaResult.BooleanResult -> r.value.toString().uppercase() to OperatorOrange
                            is FormulaResult.TextResult -> r.value to TextWhite
                            is FormulaResult.ErrorResult -> r.message to DangerRed
                        }
                        Text(
                            text = resultText,
                            color = resultColor,
                            fontSize = 20.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("formula_result_text")
                        )
                    }
                }
            }
        }

        // MINI WORKSHEET ACCORDION (A1..C5 interactive cells)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = DarkBlueSurface.copy(alpha = 0.6f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWorksheet = !showWorksheet },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TableChart, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.get("worksheet_grid", lang),
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(
                        imageVector = if (showWorksheet) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = IceBlue
                    )
                }

                AnimatedVisibility(visible = showWorksheet) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        Text(
                            text = "Reference cells in your formulas e.g. =SUM(A1:A3) or =A1*B1",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Grid Table Header
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Cell", modifier = Modifier.width(36.dp), color = TextMuted, fontSize = 11.sp)
                            listOf("A", "B", "C").forEach { col ->
                                Text(
                                    text = col,
                                    modifier = Modifier.weight(1f),
                                    color = NeonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }

                        // Rows 1 to 4
                        for (r in 1..4) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$r", modifier = Modifier.width(36.dp), color = TextMuted, fontSize = 11.sp)
                                listOf("A", "B", "C").forEach { col ->
                                    val cellId = "$col$r"
                                    val cellVal = worksheetData[cellId] ?: ""
                                    OutlinedTextField(
                                        value = cellVal,
                                        onValueChange = { viewModel.updateWorksheetCell(cellId, it) },
                                        singleLine = true,
                                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = TextWhite),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ElectricBlue,
                                            unfocusedBorderColor = DarkBlueBorder.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .padding(horizontal = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SAVED FORMULAS SECTION
        if (savedFormulas.isNotEmpty()) {
            Text(text = AppStrings.get("custom_formulas", lang), color = IceBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            savedFormulas.forEach { saved ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.setFormulaInput(saved.formulaText) },
                    color = DarkBlueCard.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = saved.name, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = saved.formulaText, color = NeonCyan, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily)
                        }
                        IconButton(onClick = { viewModel.deleteSavedFormula(saved) }) {
                            Icon(Icons.Default.Close, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // FORMULA LIBRARY & REFERENCE BROWSER
        Text(text = AppStrings.get("syntax_help", lang), color = IceBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)

        // Search & Category Chips
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search functions (e.g. SUM, PMT, IF)...", color = TextMuted, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IceBlue, modifier = Modifier.size(18.dp)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = DarkBlueBorder,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 11.sp) }
                )
            }
        }

        // Formula Cards List
        filteredDocs.forEach { doc ->
            FormulaDocCard(
                doc = doc,
                onTryFormula = {
                    viewModel.setFormulaInput(doc.example)
                }
            )
        }
    }

    // Save Formula Modal Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = DarkNavy,
            title = { Text("Save Formula", color = TextWhite) },
            text = {
                Column {
                    Text("Give this formula a memorable name:", color = IceBlue, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = formulaSaveName,
                        onValueChange = { formulaSaveName = it },
                        placeholder = { Text("e.g. Monthly Budget Sum") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formulaSaveName.isNotBlank()) {
                            viewModel.saveCurrentFormula(formulaSaveName)
                            showSaveDialog = false
                            formulaSaveName = ""
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun FormulaDocCard(
    doc: FormulaDoc,
    onTryFormula: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = DarkBlueCard.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBlueBorder.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = doc.name,
                        color = NeonCyan,
                        fontSize = 15.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = DarkBlueSurface,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = doc.category,
                            color = IceBlue,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Button(
                    onClick = onTryFormula,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlueDark),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Try", fontSize = 11.sp, color = TextWhite)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = doc.description, color = TextWhite.copy(alpha = 0.85f), fontSize = 12.sp)

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = DarkNavy,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = doc.syntax,
                    color = IceBlue,
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
