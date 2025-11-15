package com.example.remindrx.ui.bp

import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.model.BPReading
import com.example.remindrx.data.repository.BPRepository
import com.example.remindrx.ui.components.CardWithShadow
import com.example.remindrx.viewmodel.BPViewModel
import com.example.remindrx.viewmodel.BPViewModelFactory
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BPTrendChartScreen(
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: BPViewModel = viewModel(
        factory = BPViewModelFactory(
            BPRepository(
                AppDatabase.getDatabase(context).bpReadingDao()
            )
        )
    )

    var selectedDays by remember { mutableStateOf(7) }
    val bpReadings by viewModel.bpReadings.collectAsState()
    val chartReadings = remember(selectedDays, bpReadings) {
        viewModel.getBPReadingsForChart(selectedDays)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.trend_chart)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.cancel)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time Period Selection
            CardWithShadow {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7, 30, 90).forEach { days ->
                        FilterChip(
                            selected = selectedDays == days,
                            onClick = { selectedDays = days },
                            label = {
                                Text(
                                    when (days) {
                                        7 -> stringResource(R.string.days_7)
                                        30 -> stringResource(R.string.days_30)
                                        else -> stringResource(R.string.days_90)
                                    }
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Chart Card
            CardWithShadow {
                if (chartReadings.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No data available for the selected period",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        BPChart(
                            readings = chartReadings,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Statistics
            CardWithShadow {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Statistics",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (chartReadings.isNotEmpty()) {
                        val avgSystolic = chartReadings.map { it.systolic }.average()
                        val avgDiastolic = chartReadings.map { it.diastolic }.average()
                        val avgPulse = chartReadings.map { it.pulse }.average()
                        
                        StatRow("Average Systolic", "${avgSystolic.toInt()} mmHg")
                        StatRow("Average Diastolic", "${avgDiastolic.toInt()} mmHg")
                        StatRow("Average Pulse", "${avgPulse.toInt()} bpm")
                    }
                }
            }
        }
    }
}

@Composable
fun BPChart(
    readings: List<BPReading>,
    modifier: Modifier = Modifier
) {
    // Modern color scheme for BP chart
    val systolicColor = Color.parseColor("#E63946") // Modern coral red
    val diastolicColor = Color.parseColor("#457B9D") // Modern teal blue
    val gridLineColor = Color.parseColor("#E0E0E0") // Light gray for grid
    val axisTextColor = Color.parseColor("#424242") // Dark gray for axis text
    val backgroundColor = Color.parseColor("#FAFAFA") // Light background
    
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                setTouchEnabled(true)
                setDragEnabled(true)
                setScaleEnabled(true)
                setPinchZoom(true)
                setBackgroundColor(backgroundColor)
                setDrawGridBackground(false)
                setDrawBorders(true)
                
                // Configure X-axis
                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(true)
                    gridColor = gridLineColor
                    gridLineWidth = 1f
                    enableGridDashedLine(5f, 5f, 0f) // Dashed grid lines
                    granularity = 1f
                    textColor = axisTextColor
                    textSize = 11f
                    setDrawAxisLine(true)
                    axisLineColor = gridLineColor
                    axisLineWidth = 1f
                }
                
                // Configure left Y-axis (Systolic)
                axisLeft.apply {
                    setDrawGridLines(true)
                    gridColor = gridLineColor
                    gridLineWidth = 1f
                    enableGridDashedLine(5f, 5f, 0f) // Dashed grid lines
                    axisMinimum = 0f
                    axisMaximum = 200f
                    labelCount = 5
                    textColor = systolicColor
                    textSize = 11f
                    setDrawAxisLine(true)
                    axisLineColor = systolicColor
                    axisLineWidth = 2f
                }
                
                // Configure right Y-axis (Diastolic)
                axisRight.apply {
                    setDrawGridLines(false)
                    axisMinimum = 0f
                    axisMaximum = 120f
                    labelCount = 5
                    textColor = diastolicColor
                    textSize = 11f
                    setDrawAxisLine(true)
                    axisLineColor = diastolicColor
                    axisLineWidth = 2f
                }
                
                // Configure legend
                legend.apply {
                    isEnabled = true
                    textSize = 12f
                    textColor = axisTextColor
                    formSize = 12f
                    xEntrySpace = 20f
                    yEntrySpace = 5f
                }
                
                // Enable animation
                animateX(800)
                animateY(800)
            }
        },
        modifier = modifier,
        update = { chart ->
            if (readings.isNotEmpty()) {
                // Update X-axis formatter with current readings
                chart.xAxis.valueFormatter = object : ValueFormatter() {
                    private val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
                    override fun getFormattedValue(value: Float): String {
                        val index = value.toInt()
                        if (index >= 0 && index < readings.size) {
                            val timestamp = readings[index].timestamp
                            return dateFormat.format(Date(timestamp))
                        }
                        return ""
                    }
                }
                chart.xAxis.labelCount = minOf(6, readings.size)
                
                // Create entries for Systolic
                val systolicEntries = readings.mapIndexed { index, reading ->
                    Entry(index.toFloat(), reading.systolic.toFloat())
                }
                
                // Create entries for Diastolic
                val diastolicEntries = readings.mapIndexed { index, reading ->
                    Entry(index.toFloat(), reading.diastolic.toFloat())
                }
                
                // Systolic dataset with improved styling
                val systolicDataSet = LineDataSet(systolicEntries, "Systolic").apply {
                    color = systolicColor
                    setCircleColor(systolicColor)
                    circleHoleColor = Color.WHITE
                    lineWidth = 3f
                    circleRadius = 6f
                    setDrawCircleHole(true)
                    circleHoleRadius = 3f
                    axisDependency = YAxis.AxisDependency.LEFT
                    valueTextColor = Color.TRANSPARENT
                    setDrawValues(false)
                    mode = LineDataSet.Mode.CUBIC_BEZIER // Smooth curves
                    cubicIntensity = 0.2f
                    setDrawFilled(true)
                    fillColor = systolicColor
                    fillAlpha = 30 // Semi-transparent fill
                    setDrawHorizontalHighlightIndicator(false)
                    setHighLightColor(systolicColor)
                    setDrawHighlightIndicators(true)
                }
                
                // Diastolic dataset with improved styling
                val diastolicDataSet = LineDataSet(diastolicEntries, "Diastolic").apply {
                    color = diastolicColor
                    setCircleColor(diastolicColor)
                    circleHoleColor = Color.WHITE
                    lineWidth = 3f
                    circleRadius = 6f
                    setDrawCircleHole(true)
                    circleHoleRadius = 3f
                    axisDependency = YAxis.AxisDependency.RIGHT
                    valueTextColor = Color.TRANSPARENT
                    setDrawValues(false)
                    mode = LineDataSet.Mode.CUBIC_BEZIER // Smooth curves
                    cubicIntensity = 0.2f
                    setDrawFilled(true)
                    fillColor = diastolicColor
                    fillAlpha = 30 // Semi-transparent fill
                    setDrawHorizontalHighlightIndicator(false)
                    setHighLightColor(diastolicColor)
                    setDrawHighlightIndicators(true)
                }
                
                val lineData = LineData(systolicDataSet, diastolicDataSet)
                lineData.setValueTextColor(axisTextColor)
                lineData.setValueTextSize(10f)
                
                chart.data = lineData
                chart.invalidate()
            } else {
                chart.data = null
                chart.invalidate()
            }
        }
    )
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

