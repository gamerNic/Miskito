package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DictionaryEntryEntity
import com.example.data.local.MiskitoSeedData
import com.example.data.local.ValidationStatus
import com.example.ui.components.copyTextToClipboard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.TurquoisePrimary

@Composable
fun AddWordDialog(
    onDismiss: () -> Unit,
    onSave: (
        miskito: String,
        spanish: String,
        category: String,
        partOfSpeech: String,
        pronunciation: String,
        exampleMiq: String,
        exampleEs: String,
        dialect: String,
        status: String,
        validator: String,
        note: String
    ) -> Unit
) {
    var miskito by remember { mutableStateOf("") }
    var spanish by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Vida diaria") }
    var partOfSpeech by remember { mutableStateOf("Sustantivo") }
    var pronunciation by remember { mutableStateOf("") }
    var exampleMiq by remember { mutableStateOf("") }
    var exampleEs by remember { mutableStateOf("") }
    var dialect by remember { mutableStateOf("RACCN / Wangki") }
    var status by remember { mutableStateOf(ValidationStatus.PENDIENTE_REVISION) }
    var validator by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Agregar palabra Miskita",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = miskito,
                    onValueChange = { miskito = it },
                    label = { Text("Palabra o frase en Miskito *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_word_miskito_input")
                )
                OutlinedTextField(
                    value = spanish,
                    onValueChange = { spanish = it },
                    label = { Text("Significado en español *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_word_spanish_input")
                )
                OutlinedTextField(
                    value = pronunciation,
                    onValueChange = { pronunciation = it },
                    label = { Text("Pronunciación aprox. (ej. NAK-sa)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiskitoSeedData.categories.filter { it != "Todos" }.take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiskitoSeedData.categories.filter { it != "Todos" }.drop(3).take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = partOfSpeech,
                    onValueChange = { partOfSpeech = it },
                    label = { Text("Categoría gramatical (Sustantivo, Verbo…)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dialect,
                    onValueChange = { dialect = it },
                    label = { Text("Región / Variante (ej. Bilwi, Wangki)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exampleMiq,
                    onValueChange = { exampleMiq = it },
                    label = { Text("Ejemplo en Miskito (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exampleEs,
                    onValueChange = { exampleEs = it },
                    label = { Text("Traducción del ejemplo (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Estado de validación",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = status == ValidationStatus.PENDIENTE_REVISION,
                        onClick = { status = ValidationStatus.PENDIENTE_REVISION },
                        label = { Text("Pendiente", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = status == ValidationStatus.VERIFICADO_NATIVO,
                        onClick = { status = ValidationStatus.VERIFICADO_NATIVO },
                        label = { Text("Validado nativo", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }

                if (status == ValidationStatus.VERIFICADO_NATIVO) {
                    OutlinedTextField(
                        value = validator,
                        onValueChange = { validator = it },
                        label = { Text("Nombre de la persona hablante nativa") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Fuente o nota cultural (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        miskito, spanish, category, partOfSpeech, pronunciation,
                        exampleMiq, exampleEs, dialect, status, validator, note
                    )
                },
                enabled = miskito.isNotBlank() && spanish.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TurquoisePrimary,
                    contentColor = CrispWhite
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_word_confirm_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun ValidateWordDialog(
    entry: DictionaryEntryEntity,
    onDismiss: () -> Unit,
    onConfirm: (status: String, validator: String, note: String) -> Unit
) {
    var status by remember(entry.id) { mutableStateOf(entry.validationStatus) }
    var validator by remember(entry.id) { mutableStateOf(entry.validatedBy) }
    var note by remember(entry.id) { mutableStateOf(entry.sourceNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Validar «${entry.miskitoWord}»",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = entry.spanishTranslation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Selecciona el nivel de verificación lingüística:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilterChip(
                    selected = status == ValidationStatus.VERIFICADO_NATIVO,
                    onClick = { status = ValidationStatus.VERIFICADO_NATIVO },
                    label = { Text("Validado por hablante nativo") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = status == ValidationStatus.REFERENCIA_DOCUMENTAL,
                    onClick = { status = ValidationStatus.REFERENCIA_DOCUMENTAL },
                    label = { Text("Referencia documental") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = status == ValidationStatus.PENDIENTE_REVISION,
                    onClick = { status = ValidationStatus.PENDIENTE_REVISION },
                    label = { Text("Pendiente de revisión") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                )

                OutlinedTextField(
                    value = validator,
                    onValueChange = { validator = it },
                    label = { Text("Persona revisora / comunidad (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota de uso o fuente") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(status, validator, note) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TurquoisePrimary,
                    contentColor = CrispWhite
                ),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Actualizar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DictionaryJsonDialog(
    exportedJson: String?,
    onRequestExport: () -> Unit,
    onImport: (String) -> Unit,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var modeImport by remember { mutableStateOf(false) }
    var importInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Diccionario validado (JSON)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Esta app está preparada para incorporar diccionarios validados por hablantes nativos de Nicaragua en formato JSON.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !modeImport,
                        onClick = {
                            modeImport = false
                            if (exportedJson == null) onRequestExport()
                        },
                        label = { Text("Exportar") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = modeImport,
                        onClick = { modeImport = true },
                        label = { Text("Importar") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }

                if (modeImport) {
                    OutlinedTextField(
                        value = importInput,
                        onValueChange = { importInput = it },
                        label = { Text("Pega aquí el JSON validado") },
                        placeholder = {
                            Text(
                                """{"entries":[{"miskitoWord":"...","spanishTranslation":"...","validationStatus":"VERIFICADO_NATIVO","validatedBy":"..."}]}""",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        minLines = 5,
                        maxLines = 9,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    if (exportedJson != null) {
                        OutlinedTextField(
                            value = exportedJson,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Respaldo JSON actual") },
                            minLines = 5,
                            maxLines = 8,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = {
                                copyTextToClipboard(context, "Diccionario MISKITO AI", exportedJson)
                                onNotify("JSON del diccionario copiado al portapapeles.")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Copiar JSON completo")
                        }
                    } else {
                        Button(
                            onClick = onRequestExport,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Generar JSON del diccionario")
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (modeImport) {
                Button(
                    onClick = {
                        onImport(importInput)
                        onDismiss()
                    },
                    enabled = importInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TurquoisePrimary,
                        contentColor = CrispWhite
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Importar")
                }
            } else {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cerrar")
                }
            }
        },
        dismissButton = {
            if (modeImport) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar")
                }
            }
        }
    )
}
