package com.example.aplicaciondecmaraconpersistencia.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicaciondecmaraconpersistencia.databinding.ActivityMainBinding
import com.example.aplicaciondecmaraconpersistencia.model.AppDatabase
import com.example.aplicaciondecmaraconpersistencia.model.Foto
import com.example.aplicaciondecmaraconpersistencia.repository.FotoRepository
import com.example.aplicaciondecmaraconpersistencia.viewmodel.FotoViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var fotoAdapter: FotoAdapter
    private lateinit var viewModel: FotoViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Launchers
    private lateinit var takePictureLauncher: ActivityResultLauncher<Intent>
    private lateinit var requestCameraPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var requestLocationPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // RecyclerView
        fotoAdapter = FotoAdapter(emptyList())
        binding.rvFotos.layoutManager = LinearLayoutManager(this)
        binding.rvFotos.adapter = fotoAdapter

        // ViewModel y Repository
        val dao = AppDatabase.getDatabase(this).fotoDao()
        val repository = FotoRepository(dao)
        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FotoViewModel(repository) as T
            }
        })[FotoViewModel::class.java]

        viewModel.allFotos.observe(this) { fotos ->
            fotoAdapter.actualizarLista(fotos)
        }

        // FusedLocationClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Inicializar launchers
        requestCameraPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) abrirCamara()
                else Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }

        requestLocationPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) pedirUbicacion()
            }

        takePictureLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
                if (result.resultCode == RESULT_OK) {
                    val bitmap = result.data?.extras?.get("data") as? Bitmap
                    bitmap?.let { takePictureResult(it) }
                }
            }

        // Pedir ubicación al inicio
        pedirUbicacion()

        // Botón tomar foto
        binding.btnTomarFoto.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            } else abrirCamara()
        }
    }

    // Abrir cámara
    private fun abrirCamara() {
        val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
        takePictureLauncher.launch(intent)
    }

    // Guardar bitmap en cache y crear objeto Foto
    private fun takePictureResult(bitmap: Bitmap) {
        val uri = saveBitmapToCache(bitmap)
        val fechaHora = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())

        val foto = Foto(
            uri = uri,
            fechaHora = fechaHora,
            latitud = ultimaLatitud,
            longitud = ultimaLongitud
        )

        viewModel.guardarFoto(foto)
    }

    // Guardar bitmap temporal
    private fun saveBitmapToCache(bitmap: Bitmap): Uri {
        val filename = "foto_${System.currentTimeMillis()}.jpg"
        val file = File(cacheDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }
        return Uri.fromFile(file)
    }

    // Ubicación
    private var ultimaLatitud: Double = 0.0
    private var ultimaLongitud: Double = 0.0

    private fun pedirUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    ultimaLatitud = it.latitude
                    ultimaLongitud = it.longitude
                }
            }
        }
    }
}
