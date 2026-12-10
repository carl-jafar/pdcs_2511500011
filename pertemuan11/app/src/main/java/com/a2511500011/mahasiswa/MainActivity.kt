package com.a2511500011.mahasiswa

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.a2511500011.mahasiswa.adapter.MahasiswaAdapter
import com.a2511500011.mahasiswa.api.ApiConfig
import com.a2511500011.mahasiswa.databinding.ActivityMainBinding
import com.a2511500011.mahasiswa.model.Mahasiswa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var mahasiswaAdapter: MahasiswaAdapter

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) loadMahasiswa()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mahasiswaAdapter = MahasiswaAdapter(
            onDetails = ::showDetails,
            onEdit = ::openEditForm,
            onDelete = ::confirmDelete
        )
        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = mahasiswaAdapter

        binding.btnTambah.setOnClickListener { openAddForm() }
        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text?.toString()?.trim().orEmpty()
            loadMahasiswa(keyword.ifBlank { null })
        }
        binding.btnReset.setOnClickListener {
            binding.etSearch.text?.clear()
            loadMahasiswa()
        }
        loadMahasiswa()
    }

    private fun loadMahasiswa(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrBlank()) {
                        ApiConfig.getService().getMahasiswa()
                    } else {
                        ApiConfig.getService().searchMahasiswa(keyword)
                    }
                }

                val body = response.body()
                if (response.isSuccessful && body?.status == true) {
                    val records = body.data.orEmpty()
                    mahasiswaAdapter.submitList(records)
                    binding.tvHeader.text = getString(
                        R.string.student_count,
                        records.size
                    )
                    binding.tvEmpty.visibility =
                        if (records.isEmpty()) View.VISIBLE else View.GONE
                    if (records.isEmpty()) {
                        binding.tvEmpty.text = if (keyword.isNullOrBlank()) {
                            getString(R.string.no_students)
                        } else {
                            getString(R.string.no_search_results, keyword)
                        }
                    }
                } else {
                    showLoadError(response, body?.message)
                }
            } catch (error: IOException) {
                showLoadError(message = getString(R.string.network_error, error.localizedMessage.orEmpty()))
            } catch (error: Exception) {
                showLoadError(message = getString(R.string.generic_error, error.localizedMessage.orEmpty()))
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun showLoadError(response: Response<*>? = null, message: String? = null) {
        val errorText = message ?: response?.let {
            "HTTP ${it.code()}: ${readErrorMessage(it)}"
        } ?: getString(R.string.unknown_error)
        binding.tvEmpty.text = errorText
        binding.tvEmpty.visibility = View.VISIBLE
        mahasiswaAdapter.submitList(emptyList())
    }

    private fun showDetails(item: Mahasiswa) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getService().getMahasiswaById(item.id)
                }
                val record = response.body()?.data
                if (response.isSuccessful && response.body()?.status == true && record != null) {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle(record.nama)
                        .setMessage(
                            getString(
                                R.string.student_details,
                                record.id,
                                record.nim,
                                record.jurusan.orEmpty()
                            )
                        )
                        .setPositiveButton(R.string.close, null)
                        .show()
                } else {
                    showToast(response.body()?.message ?: "HTTP ${response.code()}")
                }
            } catch (error: Exception) {
                showToast(getString(R.string.generic_error, error.localizedMessage.orEmpty()))
            }
        }
    }

    private fun openAddForm() {
        formLauncher.launch(Intent(this, MahasiswaFormActivity::class.java))
    }

    private fun openEditForm(item: Mahasiswa) {
        val intent = Intent(this, MahasiswaFormActivity::class.java).apply {
            putExtra(MahasiswaFormActivity.EXTRA_ID, item.id)
            putExtra(MahasiswaFormActivity.EXTRA_NAME, item.nama)
            putExtra(MahasiswaFormActivity.EXTRA_NIM, item.nim)
            putExtra(MahasiswaFormActivity.EXTRA_MAJOR_ID, item.jurusanId)
        }
        formLauncher.launch(intent)
    }

    private fun confirmDelete(item: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_confirmation, item.nama))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> deleteMahasiswa(item.id) }
            .show()
    }

    private fun deleteMahasiswa(id: String) {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            var reloadList = false
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getService().deleteMahasiswa(id)
                }
                val body = response.body()
                if (response.isSuccessful && body?.status == true) {
                    showToast(body.message ?: getString(R.string.delete_success))
                    reloadList = true
                } else {
                    showToast(
                        "HTTP ${response.code()}: ${body?.message ?: readErrorMessage(response)}"
                    )
                }
            } catch (error: Exception) {
                showToast(getString(R.string.generic_error, error.localizedMessage.orEmpty()))
            } finally {
                binding.progressBar.visibility = View.GONE
                if (reloadList) loadMahasiswa()
            }
        }
    }

    private fun readErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrBlank()) response.message()
            else JSONObject(raw).optString("message", response.message())
        } catch (_: Exception) {
            response.message()
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
