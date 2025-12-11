package com.example.weatherstationcompose

import android.app.Application
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import java.net.Socket
import com.github.mikephil.charting.data.Entry
import java.io.BufferedReader
import java.io.InputStreamReader

class MyApp: Application() {
    val d: MutableState<List<Entry>> = mutableStateOf(listOf())

    val humidity       : MutableState<List<Entry>> = mutableStateOf(listOf())
    val temperatureDHT : MutableState<List<Entry>> = mutableStateOf(listOf())
    val pressure       : MutableState<List<Entry>> = mutableStateOf(listOf())
    val temperatureBMA : MutableState<List<Entry>> = mutableStateOf(listOf())

    var threadCondition = true
    var readRequest     = true
    val time = mutableStateOf("24")

    override fun onCreate() {
        super.onCreate()
        thread.start()
    }
    val thread = Thread{
        var temp1 : MutableList<Entry> = mutableListOf()
        var temp2 : MutableList<Entry> = mutableListOf()
        var temp3 : MutableList<Entry> = mutableListOf()
        var temp4 : MutableList<Entry> = mutableListOf()
        while (threadCondition) {
            readRequest = false
            temp1.clear()
            temp2.clear()
            temp3.clear()
            temp4.clear()

            var t = 24
            try {
                t = time.value.toInt()
            } catch (e: Exception){
                Log.e("MySocket", "invalid time format")
                time.value = "24"
            }

            try {
                val socket = Socket("szymon.jgr-it.pl", 20000)
                socket.outputStream.write( "get $t".toByteArray())
                val reader = BufferedReader(InputStreamReader(socket.inputStream))
                reader.forEachLine { text ->
                    val elements = text.split(",")
                    temp1.add(Entry(elements[0].toFloat(), elements[1].toFloat()))
                    temp2.add(Entry(elements[0].toFloat(), elements[2].toFloat()))
                    temp3.add(Entry(elements[0].toFloat(), elements[3].toFloat()))
                    temp4.add(Entry(elements[0].toFloat(), elements[4].toFloat()))
                }
                socket.close()
            } catch (e: Exception) {
                Log.e("MySocket", e.toString())
                threadCondition = false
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