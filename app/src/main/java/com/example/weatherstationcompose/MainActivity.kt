package com.example.weatherstationcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.serialization.Serializable
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.formatter.ValueFormatter
import java.time.Instant
import java.util.TimeZone

@Serializable
object SelectionRoute
@Serializable
object TemperatureRoute
@Serializable
object HumidityRoute
@Serializable
object PressureRoute

class MainActivity: ComponentActivity() {
    lateinit var navCtl: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            navCtl = rememberNavController()
            Content()
        }
    }

    @Composable
    fun Content(){
        MaterialTheme(
            colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
        ) {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                NavHost(
                    navController = navCtl,
                    startDestination = SelectionRoute,
                    modifier = Modifier.padding(innerPadding)){
                    composable<SelectionRoute>{
                        SelectionScreen()
                    }
                    composable<TemperatureRoute>{
                        TemperatureScreen()
                    }
                    composable<HumidityRoute>{
                        HumidityScreen()
                    }
                    composable<PressureRoute>{
                        PressureScreen()
                    }
                }
            }
        }

    }
    @Composable
    fun SelectionScreen(){
        Column (Modifier.padding(10.dp).fillMaxSize(),
            Arrangement.Center,
            Alignment.CenterHorizontally) {
            Button({
                navCtl.navigate(TemperatureRoute)
            }, Modifier.width(200.dp)) {
                Text("Temperature")
            }
            Button({
                navCtl.navigate(HumidityRoute)
            }, Modifier.width(200.dp)) {
                Text("Humidity")
            }
            Button({
                navCtl.navigate(PressureRoute)
            }, Modifier.width(200.dp)) {
                Text("Pressure")
            }
            Button({
                (application as MyApp).readRequest = true
            }, Modifier.width(200.dp)) {
                Text("update")
            }
            val t = (application as MyApp).time
            TextField(t.value, {text->
                t.value = text
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.width(100.dp),
                textStyle = TextStyle(textAlign = TextAlign.Center) )
        }
    }
    @Composable
    fun TemperatureScreen(){
        val background = MaterialTheme.colorScheme.background.toArgb()
        val text       = MaterialTheme.colorScheme.onBackground.toArgb()
        val grids      = MaterialTheme.colorScheme.primaryFixed.toArgb()
        val secondLine = Color.Red.toArgb()

        AndroidView(
            factory = { context ->
                val chart = LineChart(context)
                chart.setBackgroundColor(background)
                chart.setBorderColor(grids)
                chart.setGridBackgroundColor(grids)
                chart.xAxis.textColor = text
                chart.axisLeft.textColor = text
                chart.axisRight.isEnabled = false
                chart.xAxis.labelRotationAngle = -45f
                chart.xAxis.valueFormatter = object: ValueFormatter(){
                    override fun getAxisLabel(value: Float, axis: AxisBase?): String {
                        val time = Instant.ofEpochSecond(value.toLong()+(application as MyApp).t0)
                            .atZone(TimeZone.getDefault().toZoneId())
                        return "%d.%d %02d:%02d".format(time.dayOfMonth, time.monthValue, time.hour, time.minute)
                    }
                }
//                chart.legend.isEnabled = false
                chart.legend.textColor = text
                chart.description.isEnabled = false
                return@AndroidView chart
            },
            modifier = Modifier.fillMaxSize().padding(10.dp),
            update = { chart ->
                val data = (application as MyApp).temperatureBMA.value
                val line = LineDataSet(data,"BMA")
                line.setColor(text)
                line.setDrawCircles(false)
                line.lineWidth = 3f
                line.setDrawValues(false)

                val data2 = (application as MyApp).temperatureDHT.value
                val line2 = LineDataSet(data2,"DHT")
                line2.setColor(secondLine)
                line2.setDrawCircles(false)
                line2.lineWidth = 3f
                line2.setDrawValues(false)

                chart.notifyDataSetChanged()
                chart.setData(LineData(line, line2))
                chart.invalidate()
            }
        )
    }
    @Composable
    fun HumidityScreen(){
        val background = MaterialTheme.colorScheme.background.toArgb()
        val text       = MaterialTheme.colorScheme.onBackground.toArgb()
        val grids      = MaterialTheme.colorScheme.primaryFixed.toArgb()

        AndroidView(
            factory = { context ->
                val chart = LineChart(context)
                chart.setBackgroundColor(background)
                chart.setBorderColor(grids)
                chart.setGridBackgroundColor(grids)
                chart.xAxis.textColor = text
                chart.axisLeft.textColor = text
                chart.axisRight.isEnabled = false
                chart.xAxis.labelRotationAngle = -45f
                chart.xAxis.valueFormatter = object: ValueFormatter(){
                    override fun getAxisLabel(value: Float, axis: AxisBase?): String {
                        val time = Instant.ofEpochSecond(value.toLong()+(application as MyApp).t0)
                            .atZone(TimeZone.getDefault().toZoneId())
                        return "%d.%d %02d:%02d".format(time.dayOfMonth, time.monthValue, time.hour, time.minute)
                    }
                }
                chart.legend.isEnabled = false
                chart.description.isEnabled = false
                return@AndroidView chart
            },
            modifier = Modifier.fillMaxSize().padding(10.dp),
            update = { chart ->
                val data = (application as MyApp).humidity.value
                val line = LineDataSet(data,null)
                line.setColor(text)
                line.setDrawCircles(false)
                line.lineWidth = 3f
                line.setDrawValues(false)

                chart.notifyDataSetChanged()
                chart.setData(LineData(line))
                chart.invalidate()
            }
        )
    }
    @Composable
    fun PressureScreen(){
        val background = MaterialTheme.colorScheme.background.toArgb()
        val text       = MaterialTheme.colorScheme.onBackground.toArgb()
        val grids      = MaterialTheme.colorScheme.primaryFixed.toArgb()

        AndroidView(
            factory = { context ->
                val chart = LineChart(context)
                chart.setBackgroundColor(background)
                chart.setBorderColor(grids)
                chart.setGridBackgroundColor(grids)
                chart.xAxis.textColor = text
                chart.axisLeft.textColor = text
                chart.axisRight.isEnabled = false
                chart.xAxis.labelRotationAngle = -45f
                chart.xAxis.valueFormatter = object: ValueFormatter(){
                    override fun getAxisLabel(value: Float, axis: AxisBase?): String {
                        val time = Instant.ofEpochSecond(value.toLong()+(application as MyApp).t0)
                            .atZone(TimeZone.getDefault().toZoneId())
                        return "%d.%d %02d:%02d".format(time.dayOfMonth, time.monthValue, time.hour, time.minute)
                    }
                }
                chart.legend.isEnabled = false
                chart.description.isEnabled = false
                return@AndroidView chart
            },
            modifier = Modifier.fillMaxSize().padding(10.dp),
            update = { chart ->
                val data = (application as MyApp).pressure.value
                val line = LineDataSet(data,null)
                line.setColor(text)
                line.setDrawCircles(false)
                line.lineWidth = 3f
                line.setDrawValues(false)

                chart.notifyDataSetChanged()
                chart.setData(LineData(line))
                chart.invalidate()
            }
        )
    }
}