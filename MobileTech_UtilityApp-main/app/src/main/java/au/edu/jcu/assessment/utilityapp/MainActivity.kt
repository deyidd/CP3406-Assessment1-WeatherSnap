package au.edu.jcu.assessment.utilityapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.assessment.utilityapp.ui.theme.MobileTech_UtilityAppTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileTech_UtilityAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UtilityApp()
                }
            }
        }
    }
}

// ==========================================
// Previews
// ==========================================

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WeatherScreenPreview() {
    MobileTech_UtilityAppTheme {
        // Provides dummy (fake) status for direct preview of the main interface
        UtilityScreen(
            uiState = WeatherUiState(
                city = "Singapore",
                weatherData = WeatherData(
                    temperature = "28°C",
                    condition = "Partly Cloudy ⛅",
                    windSpeed = "12 km/h",
                    humidity = "75%"
                )
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    MobileTech_UtilityAppTheme {
        // Provides a dummy (fake) state for directly previewing the settings page
        SettingsScreen(
            uiState = WeatherUiState(city = "Cairns", isCelsius = true),
            onCityChange = {},
            onUnitToggle = {}
        )
    }
}

// ==========================================
// App UI
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilityApp(viewModel: WeatherViewModel = koinViewModel()) {
    var selectedTab by remember { mutableStateOf("Utility") }

    // Listen for state changes in the ViewModel
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WeatherSnap", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Weather") },
                    label = { Text("Weather") },
                    selected = selectedTab == "Utility",
                    onClick = { selectedTab = "Utility" }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = selectedTab == "Settings",
                    onClick = { selectedTab = "Settings" }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                "Utility" -> UtilityScreen(uiState = uiState)
                "Settings" -> SettingsScreen(
                    uiState = uiState,
                    onCityChange = { viewModel.updateCity(it) },
                    onUnitToggle = { viewModel.toggleUnit(it) }
                )
            }
        }
    }
}

@Composable
fun UtilityScreen(uiState: WeatherUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = uiState.city,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Current Weather", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = uiState.weatherData.temperature, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Text(text = uiState.weatherData.condition, fontSize = 20.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ElevatedCard(modifier = Modifier.weight(1f).padding(8.dp)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Wind Speed", fontSize = 14.sp)
                    Text(uiState.weatherData.windSpeed, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            ElevatedCard(modifier = Modifier.weight(1f).padding(8.dp)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Humidity", fontSize = 14.sp)
                    Text(uiState.weatherData.humidity, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    uiState: WeatherUiState,
    onCityChange: (String) -> Unit,
    onUnitToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(text = "Preferences", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Temperature Unit (°C)", fontSize = 18.sp)
            Switch(
                checked = uiState.isCelsius,
                onCheckedChange = { onUnitToggle(it) }
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text("Select Default City", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))

        val cities = listOf("Singapore", "Cairns", "Sydney", "Tokyo", "London")
        cities.forEach { city ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (city == uiState.city),
                    onClick = { onCityChange(city) }
                )
                Text(text = city, fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}