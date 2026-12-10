package com.a2511500011.mahasiswa

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.a2511500011.mahasiswa.api.ApiConfig
import com.a2511500011.mahasiswa.databinding.ActivityMahasiswaFormBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MahasiswaFormActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ID = "mahasiswa_id"
        const val EXTRA_NAME = "mahasiswa_name"
        const val EXTRA_NIM = "mahasiswa_nim"
        const val EXTRA_MAJOR_ID = "major_id"
    }

    private lateinit var binding: ActivityMahasiswaFormBinding
    private val mahasiswaId: String? by lazy { intent.getStringExtra(EXTRA_ID) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMahasiswaFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val editing = !mahasiswaId.isNullOrBlank()
        title = getString(if (editing) R.string.edit_student else R.string.add_student)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.tvFormTitle.setText(if (editing) R.string.edit_student else R.string.add_student)
        binding.btnSave.setText(if (editing) R.string.update else R.string.save)
        binding.etNama.setText(intent.getStringExtra(EXTRA_NAME).orEmpty())
        binding.etNim.setText(intent.getStringExtra(EXTRA_NIM).orEmpty())
        binding.etJurusanId.setText(intent.getStringExtra(EXTRA_MAJOR_ID).orEmpty())
        binding.btnSave.setOnClickListener { save(editing) }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun save(editing: Boolean) {
        val nama = binding.etNama.text?.toString()?.trim().orEmpty()
        val nim = binding.etNim.text?.toString()?.trim().orEmpty()
        val jurusanId = binding.etJurusanId.text?.toString()?.trim().orEmpty()

        if (nama.isBlank()) {
            binding.etNama.error = getString(R.string.required_field)
            return
        }
        if (nim.length < 8) {
            binding.etNim.error = getString(R.string.nim_min_length)
            return
        }
        if (jurusanId.toIntOrNull()?.let { it > 0 } != true) {
            binding.etJurusanId.error = getString(R.string.invalid_major_id)
            return
        }

        binding.btnSave.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val fields = mapOf(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusanId
                )
                val response = withContext(Dispatchers.IO) {
                    if (editing) {
                        ApiConfig.getService().updateMahasiswa(mahasiswaId.orEmpty(), fields)
                    } else {
                        ApiConfig.getService().addMahasiswa(fields)
                    }
                }
                val body = response.body()
                if (response.isSuccessful && body?.status == true) {
                    Toast.makeText(
                        this@MahasiswaFormActivity,
                        body.message ?: getString(R.string.save_success),
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@MahasiswaFormActivity,
                        "HTTP ${response.code()}: ${body?.message ?: response.message()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (error: Exception) {
                Toast.makeText(
                    this@MahasiswaFormActivity,
                    getString(R.string.generic_error, error.localizedMessage.orEmpty()),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.btnSave.isEnabled = true
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
