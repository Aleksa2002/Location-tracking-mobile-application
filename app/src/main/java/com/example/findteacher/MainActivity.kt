 package com.example.findteacher

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.core.app.ActivityCompat
import com.example.findteacher.navigation.AppNavigation
import com.example.findteacher.services.location.LocationService
import com.example.findteacher.ui.theme.FindTeacherTheme

 class MainActivity : ComponentActivity() {
     @RequiresApi(Build.VERSION_CODES.TIRAMISU)
     override fun onCreate(savedInstanceState: Bundle?) {
         val sharedPreferences = applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
         val isTrackingServiceEnabled = sharedPreferences.getBoolean("tracking_location", false)

         if (ActivityCompat.checkSelfPermission(
                 this,
                 Manifest.permission.ACCESS_FINE_LOCATION
             ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                 this,
                 Manifest.permission.ACCESS_COARSE_LOCATION
             ) != PackageManager.PERMISSION_GRANTED
         ) {
             ActivityCompat.requestPermissions(
                 this,
                 arrayOf(
                     Manifest.permission.ACCESS_FINE_LOCATION,
                     Manifest.permission.ACCESS_COARSE_LOCATION
                 ),
                 1
             )
         } else {
             if(isTrackingServiceEnabled) {
                 Intent(applicationContext, LocationService::class.java).also {
                     it.action = LocationService.ACTION_FIND_NEARBY
                     startForegroundService(it)
                 }
             }else{
                 Intent(applicationContext, LocationService::class.java).also {
                     it.action = LocationService.ACTION_START
                     startForegroundService(it)
                 }
             }
         }
         enableEdgeToEdge()
         super.onCreate(savedInstanceState)
         setContent {
             FindTeacherTheme {
                Surface(
                    modifier = Modifier.padding(top = dimensionResource(id = R.dimen.padding_large))
                ) {
                    FindTeacherApp()
                }
             }
         }
     }

     @RequiresApi(Build.VERSION_CODES.O)
     override fun onDestroy() {
         super.onDestroy()
         Intent(applicationContext, LocationService::class.java).also {
             it.action = LocationService.ACTION_STOP
             startForegroundService(it)
         }
     }
 }
