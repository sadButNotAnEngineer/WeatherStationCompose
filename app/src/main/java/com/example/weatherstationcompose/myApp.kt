package com.example.weatherstationcompose
import android.app.Application
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.github.mikephil.charting.data.Entry
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.Socket

class MyApp: Application() {
    val humidity: MutableState<List<Entry>> = mutableStateOf(listOf())
    val temperatureDHT: MutableState<List<Entry>> = mutableStateOf(listOf())
    val pressure: MutableState<List<Entry>> = mutableStateOf(listOf())
    val temperatureBMA: MutableState<List<Entry>> = mutableStateOf(listOf())
    var t0: Long = 0
    var threadCondition = true
    var readRequest = true
    val time = mutableStateOf("24")

    override fun onCreate() {
        super.onCreate()
        thread.start()
    }

    val thread = Thread {
        var temp1: MutableList<Entry> = mutableListOf()
        var temp2: MutableList<Entry> = mutableListOf()
        var temp3: MutableList<Entry> = mutableListOf()
        var temp4: MutableList<Entry> = mutableListOf()
        while (threadCondition) {
            Log.d("MySocket", "attempting connection")
            readRequest = false
            temp1.clear()
            temp2.clear()
            temp3.clear()
            temp4.clear()

            var t = 24
            try {
                t = time.value.toInt()
            } catch (e: Exception) {
                Log.e("MySocket", "invalid time format")
                time.value = "24"
                t = 24
            }
            try {
                val socket = Socket("szymon.jgr-it.pl", 20000)
                socket.outputStream.write("get $t".toByteArray())
                val reader = BufferedReader(InputStreamReader(socket.inputStream))
                var line = reader.readLine()

                t0 = line.split(",")[0].toLong()

                while (line != null) {
                    try {
                        val elements = line.split(",")
                        val t = (elements[0].toInt() - t0).toFloat()
                        if (elements[1] != "None")
                            temp1.add(Entry(t, elements[1].toFloat()))
                        if (elements[2] != "None")
                            temp2.add(Entry(t, elements[2].toFloat()))
                        if (elements[3] != "None")
                            temp3.add(Entry(t, elements[3].toFloat()))
                        if (elements[4] != "None")
                            temp4.add(Entry(t, elements[4].toFloat()))
                    } catch (e: Exception){
                        Log.e("MySocket", "response parser exception: \"$e\", Line: $line")
                    }

                    line = reader.readLine()
                }
                socket.close()
            } catch (e: Exception) {
                Log.e("MySocket", "API exception $e")
            }
            if (temp1.isNotEmpty())
                humidity.value = temp1.toList()
            if (temp2.isNotEmpty())
                temperatureDHT.value = temp2.toList()
            if (temp3.isNotEmpty())
                pressure.value = temp3.toList()
            if (temp4.isNotEmpty())
                temperatureBMA.value = temp4.toList()
            Log.d("MySocket", "done")
            while (!readRequest)
                Thread.sleep(500)
        }
    }
}