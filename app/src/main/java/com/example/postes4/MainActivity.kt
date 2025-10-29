package com.example.postes4

import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.postes4.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        tampilkanData()

        // Tombol SIMPAN
        binding.button.setOnClickListener {
            val nama = binding.nama.text.toString().trim()
            val nik = binding.nik.text.toString().trim()
            val kabupaten = binding.kabupaten.text.toString().trim()
            val kecamatan = binding.kecamatan.text.toString().trim()
            val desa = binding.desa.text.toString().trim()
            val rt = binding.rt.text.toString().trim()
            val rw = binding.rw.text.toString().trim()

            val selectedGenderId = binding.radioGroup.checkedRadioButtonId
            val selectedGender = if (selectedGenderId != -1) {
                findViewById<RadioButton>(selectedGenderId).text.toString()
            } else {
                ""
            }

            val status = binding.spinner2.selectedItem?.toString() ?: ""

            // --- START: LOGIKA VALIDASI DI KOTLIN ---

            // Cek apakah semua field WAJIB terisi
            val isAllFieldsFilled = nama.isNotEmpty() && nik.isNotEmpty() && selectedGender.isNotEmpty()
                    && kabupaten.isNotEmpty() && kecamatan.isNotEmpty()
                    && desa.isNotEmpty() && rt.isNotEmpty() && rw.isNotEmpty()
                    && status.isNotEmpty()

            if (!isAllFieldsFilled) {
                Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validasi NIK harus tepat 16 digit (walaupun sudah dibatasi max 16 di XML)
            if (nik.length != 16) {
                Toast.makeText(this, "NIK harus tepat 16 digit!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // --- END: LOGIKA VALIDASI DI KOTLIN ---

            // Proses penyimpanan data jika semua validasi LULUS
            lifecycleScope.launch {
                db.dataDAO().insertData(
                    Data(
                        nama = nama,
                        nik = nik,
                        kabupaten = kabupaten,
                        kecamatan = kecamatan,
                        desa = desa,
                        rt = rt,
                        rw = rw,
                        jenisKelamin = selectedGender,
                        statusPernikahan = status
                    )
                )

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    tampilkanData()
                }
            }

            // Kosongkan input
            binding.nama.text?.clear()
            binding.nik.text?.clear()
            binding.kabupaten.text?.clear()
            binding.kecamatan.text?.clear()
            binding.desa.text?.clear()
            binding.rt.text?.clear()
            binding.rw.text?.clear()
            binding.radioGroup.clearCheck()
            binding.spinner2.setSelection(0)
        }

        // Tombol RESET
        binding.button2.setOnClickListener {
            lifecycleScope.launch {
                val dataList = db.dataDAO().getAllData()
                if (dataList.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Database sudah kosong.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    db.dataDAO().deleteAll()
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        tampilkanData()
                    }
                }
            }
        }
    }

    // Fungsi untuk menampilkan semua data
    private fun tampilkanData() {
        lifecycleScope.launch {
            val dataList = withContext(Dispatchers.IO) { db.dataDAO().getAllData() }

            withContext(Dispatchers.Main) {
                if (dataList.isEmpty()) {
                    binding.textView4.text = "Belum ada data warga."
                } else {
                    val stringBuilder = StringBuilder()

                    dataList.forEachIndexed { index, data ->
                        stringBuilder.append("${index + 1}. ${data.nama} (${data.jenisKelamin}) - ${data.statusPernikahan}\n")
                        stringBuilder.append("NIK: ${data.nik}\n")
                        stringBuilder.append("Alamat: RT ${data.rt}/RW ${data.rw}, ${data.desa}, ${data.kecamatan}, ${data.kabupaten}\n\n")
                    }

                    binding.textView4.text = stringBuilder.toString()
                }
            }
        }
    }
}