package com.example.textdisplayer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.textdisplayer.ui.theme.TextDisplayerTheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TextDisplayerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

private val ColorSaver = Saver<Color, Long>(
    save = { it.value.toLong() },
    restore = { Color(it.toULong()) }
)

private val NullableColorSaver = Saver<Color?, Long>(
    save = { it?.value?.toLong() ?: -1L },
    restore = { if (it == -1L) null else Color(it.toULong()) }
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    var text by rememberSaveable { mutableStateOf("") }
    var speed by rememberSaveable { mutableFloatStateOf(0f) }
    val isDarkTheme = isSystemInDarkTheme()
    var selectedColor by rememberSaveable(stateSaver = ColorSaver) { mutableStateOf(if (isDarkTheme) Color.White else Color.Black) }
    var customColor by rememberSaveable(stateSaver = NullableColorSaver) { mutableStateOf<Color?>(null) }
    val context = LocalContext.current
    val backgroundColor = if (isDarkTheme) Color.Black else Color.White
    var configs by remember { mutableStateOf(emptyList<MarqueeConfig>()) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showInputs by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        configs = getConfigs(context)
    }

    val colors = mapOf(
        "Red" to Color.Red,
        "Blue" to Color.Blue,
        "Yellow" to Color.Yellow,
        "Green" to Color.Green,
        "Purple" to Color.Magenta
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (configs.isNotEmpty()) {
            Text("Saved Configurations", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.weight(1f, fill = !showInputs)) {
                items(configs) { config ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                text = config.text
                                speed = config.speed
                                selectedColor = Color(config.fontColor)
                                showInputs = true
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(config.text, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            removeConfig(context, config)
                            configs = getConfigs(context)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete configuration")
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        if (!showInputs) {
            if (configs.isEmpty()) {
                Spacer(modifier = Modifier.weight(1f))
            }
            Button(
                onClick = {
                    text = ""
                    speed = 0f
                    selectedColor = if (isDarkTheme) Color.White else Color.Black
                    customColor = null
                    showInputs = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("New Configuration")
            }
            if (configs.isNotEmpty()) {
                Spacer(modifier = Modifier.weight(1f))
            }
        } else {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Configuration Inputs", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Enter text") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5
                )
                Spacer(modifier = Modifier.height(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Speed")
                    Slider(
                        value = speed,
                        onValueChange = { speed = it },
                        valueRange = 0f..3f,
                        steps = 2
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                FlowRow(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colors.forEach { (name, color) ->
                        val isSelected = selectedColor == color
                        Button(
                            onClick = { selectedColor = color },
                            shape = ButtonDefaults.shape,
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            modifier = Modifier.border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) color else Color.Transparent,
                                shape = ButtonDefaults.shape
                            )
                        ) {
                            Text(text = name)
                        }
                    }
                    val isCustomColorSelected = customColor != null && selectedColor == customColor
                    Button(
                        onClick = { showColorPicker = true },
                        shape = ButtonDefaults.shape,
                        colors = ButtonDefaults.buttonColors(containerColor = customColor ?: Color.Gray),
                        modifier = Modifier.border(
                            width = if (isCustomColorSelected) 2.dp else 0.dp,
                            color = if (isCustomColorSelected) customColor!! else Color.Transparent,
                            shape = ButtonDefaults.shape
                        )
                    ) {
                        Text("Custom")
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = {
                        val config = MarqueeConfig(text, speed, selectedColor.value, backgroundColor.value)
                        saveConfig(context, config)
                        configs = getConfigs(context)

                        val intent = Intent(context, DisplayActivity::class.java).apply {
                            putExtra("displayText", text)
                            putExtra("speed", speed)
                            putExtra("fontColor", selectedColor.value.toLong())
                            putExtra("backgroundColor", backgroundColor.value.toLong())
                        }
                        context.startActivity(intent)
                    }) {
                        Text("Launch")
                    }
                    Button(onClick = { showInputs = false }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            onDismiss = { showColorPicker = false },
            onColorSelected = {
                selectedColor = it
                customColor = it
                showColorPicker = false
            }
        )
    }
}

@Composable
fun ColorPickerDialog(
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit
) {
    var red by remember { mutableFloatStateOf(0f) }
    var green by remember { mutableFloatStateOf(0f) }
    var blue by remember { mutableFloatStateOf(0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Color") },
        text = {
            Column {
                Text("Red")
                Slider(value = red, onValueChange = { red = it })
                Text("Green")
                Slider(value = green, onValueChange = { green = it })
                Text("Blue")
                Slider(value = blue, onValueChange = { blue = it })
                Spacer(modifier = Modifier.height(16.dp))
                Box(modifier = Modifier.size(50.dp).background(Color(red, green, blue)))
            }
        },
        confirmButton = {
            Button(onClick = {
                onColorSelected(Color(red, green, blue))
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

data class MarqueeConfig(val text: String, val speed: Float, val fontColor: ULong, val backgroundColor: ULong)

private fun saveConfig(context: Context, config: MarqueeConfig) {
    val sharedPreferences = context.getSharedPreferences("marquee_configs", Context.MODE_PRIVATE)
    val gson = Gson()
    val configs = getConfigs(context).toMutableList().filter { it.text != config.text }
    val updatedConfigs = (configs + config).take(10) // Keep the 10 most recent
    val json = gson.toJson(updatedConfigs)
    sharedPreferences.edit {
        putString("configs", json)
    }
}

private fun removeConfig(context: Context, configToRemove: MarqueeConfig) {
    val sharedPreferences = context.getSharedPreferences("marquee_configs", Context.MODE_PRIVATE)
    val gson = Gson()
    val configs = getConfigs(context).toMutableList()
    configs.removeAll { it.text == configToRemove.text }
    val json = gson.toJson(configs)
    sharedPreferences.edit {
        putString("configs", json)
    }
}

private fun getConfigs(context: Context): List<MarqueeConfig> {
    val sharedPreferences = context.getSharedPreferences("marquee_configs", Context.MODE_PRIVATE)
    val gson = Gson()
    val json = sharedPreferences.getString("configs", null)
    val type = object : TypeToken<List<MarqueeConfig>>() {}.type
    return gson.fromJson(json, type) ?: emptyList()
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    TextDisplayerTheme {
        MainScreen()
    }
}