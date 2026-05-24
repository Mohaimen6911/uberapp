package com.example.rideapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RidePreviewApp() }
    }
}

private enum class Screen { Role, Customer, Driver, ActiveRide }

@Composable
fun RidePreviewApp() {
    var screen by remember { mutableStateOf(Screen.Role) }
    var rideRequested by remember { mutableStateOf(false) }
    var driverOnline by remember { mutableStateOf(false) }
    var rideStatus by remember { mutableStateOf("Waiting for driver") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF111827),
            secondary = Color(0xFF16A34A),
            background = Color(0xFFF3F4F6),
            surface = Color.White
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (screen) {
                Screen.Role -> RoleScreen(
                    onCustomer = { screen = Screen.Customer },
                    onDriver = { screen = Screen.Driver }
                )
                Screen.Customer -> CustomerPreviewScreen(
                    rideRequested = rideRequested,
                    rideStatus = rideStatus,
                    onRequestRide = {
                        rideRequested = true
                        rideStatus = "Finding nearby driver"
                    },
                    onCancel = {
                        rideRequested = false
                        rideStatus = "Cancelled"
                    },
                    onBack = { screen = Screen.Role }
                )
                Screen.Driver -> DriverPreviewScreen(
                    driverOnline = driverOnline,
                    onToggleOnline = { driverOnline = !driverOnline },
                    onAccept = {
                        rideRequested = true
                        rideStatus = "Accepted"
                        screen = Screen.ActiveRide
                    },
                    onBack = { screen = Screen.Role }
                )
                Screen.ActiveRide -> ActiveRideScreen(
                    rideStatus = rideStatus,
                    onArrived = { rideStatus = "Driver arrived" },
                    onStart = { rideStatus = "Trip started" },
                    onComplete = { rideStatus = "Completed" },
                    onBack = { screen = Screen.Driver }
                )
            }
        }
    }
}

@Composable
private fun RoleScreen(onCustomer: () -> Unit, onDriver: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(88.dp).clip(CircleShape).background(Color(0xFF111827)),
            contentAlignment = Alignment.Center
        ) {
            Text("GO", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
        Text("Ride Preview", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("No Firebase. No Google Maps. UI preview only.", color = Color.Gray)
        Spacer(Modifier.height(32.dp))
        Button(onClick = onCustomer, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("View Customer App") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onDriver, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("View Driver App") }
    }
}

@Composable
private fun CustomerPreviewScreen(
    rideRequested: Boolean,
    rideStatus: String,
    onRequestRide: () -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        FakeMap()
        TopBar(title = "Customer", onBack = onBack)
        Card(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Where to?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                LocationRow("Pickup", "Current location - Damascus")
                LocationRow("Destination", "City Center")
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    InfoPill("Classic", "8,500 SYP")
                    InfoPill("Comfort", "11,000 SYP")
                    InfoPill("VIP", "18,000 SYP")
                }
                Spacer(Modifier.height(14.dp))
                if (!rideRequested) {
                    Button(onClick = onRequestRide, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Request Ride") }
                } else {
                    Text("Status: $rideStatus", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel Ride") }
                }
            }
        }
    }
}

@Composable
private fun DriverPreviewScreen(driverOnline: Boolean, onToggleOnline: () -> Unit, onAccept: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBarStatic("Driver Dashboard", onBack)
        Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (driverOnline) "You are online" else "You are offline", fontWeight = FontWeight.Bold)
                        Text(if (driverOnline) "Ready to receive trips" else "Go online to receive trips", color = Color.Gray)
                    }
                    Switch(checked = driverOnline, onCheckedChange = { onToggleOnline() })
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Incoming requests", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            RideRequestCard("Current location", "City Center", "8,500 SYP", "2.4 km", onAccept)
            RideRequestCard("Midan", "Mazzeh", "14,000 SYP", "5.8 km", onAccept)
            RideRequestCard("Bab Touma", "Kafr Sousa", "12,500 SYP", "4.6 km", onAccept)
        }
    }
}

@Composable
private fun ActiveRideScreen(rideStatus: String, onArrived: () -> Unit, onStart: () -> Unit, onComplete: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBarStatic("Active Ride", onBack)
        FakeMap(Modifier.fillMaxWidth().height(280.dp))
        Column(Modifier.padding(18.dp)) {
            Text("Trip status", color = Color.Gray)
            Text(rideStatus, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            LocationRow("Pickup", "Current location - Damascus")
            LocationRow("Destination", "City Center")
            Spacer(Modifier.height(18.dp))
            Button(onClick = onArrived, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Mark Arrived") }
            Spacer(Modifier.height(10.dp))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Start Trip") }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onComplete, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Complete Trip") }
        }
    }
}

@Composable
private fun FakeMap(modifier: Modifier = Modifier.fillMaxSize()) {
    Box(modifier.background(Color(0xFFE5E7EB))) {
        Canvas(Modifier.fillMaxSize()) {
            val road = Color(0xFFCBD5E1)
            for (i in 0..8) {
                drawLine(road, Offset(0f, i * size.height / 8), Offset(size.width, i * size.height / 8), strokeWidth = 8f)
                drawLine(road, Offset(i * size.width / 8, 0f), Offset(i * size.width / 8, size.height), strokeWidth = 8f)
            }
            drawCircle(Color(0xFF111827), radius = 22f, center = Offset(size.width * .42f, size.height * .46f))
            drawCircle(Color(0xFF16A34A), radius = 22f, center = Offset(size.width * .62f, size.height * .31f))
            drawCircle(Color(0xFF2563EB), radius = 18f, center = Offset(size.width * .31f, size.height * .62f))
        }
        Text("Preview Map", Modifier.align(Alignment.Center), color = Color.DarkGray)
    }
}

@Composable
private fun TopBar(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = onBack) { Text("Back") }
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TopBarStatic(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("‹", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LocationRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(if (label == "Pickup") Color(0xFF16A34A) else Color(0xFFEF4444)))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, color = Color.Gray, style = MaterialTheme.typography.labelMedium)
            Text(value, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun InfoPill(title: String, price: String) {
    Column(
        Modifier.border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontWeight = FontWeight.Bold)
        Text(price, color = Color.Gray, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun RideRequestCard(from: String, to: String, price: String, distance: String, onAccept: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(price, fontWeight = FontWeight.Bold)
                Text(distance, color = Color.Gray)
            }
            Spacer(Modifier.height(8.dp))
            LocationRow("Pickup", from)
            LocationRow("Destination", to)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) { Text("Accept Ride") }
        }
    }
}
