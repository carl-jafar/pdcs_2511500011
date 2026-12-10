package com.a2511500011.mahasiswa.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.a2511500011.mahasiswa.databinding.ItemMahasiswaBinding
import com.a2511500011.mahasiswa.model.Mahasiswa

class MahasiswaAdapter(
    private val onDetails: (Mahasiswa) -> Unit,
    private val onEdit: (Mahasiswa) -> Unit,
    private val onDelete: (Mahasiswa) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.MahasiswaViewHolder>() {

    private val items = mutableListOf<Mahasiswa>()

    fun submitList(data: List<Mahasiswa>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MahasiswaViewHolder {
        val binding = ItemMahasiswaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MahasiswaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MahasiswaViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class MahasiswaViewHolder(
        private val binding: ItemMahasiswaBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Mahasiswa) {
            binding.tvNama.text = item.nama
            binding.tvNim.text = itemView.context.getString(
                com.a2511500011.mahasiswa.R.string.nim_label,
                item.nim
            )
            binding.tvJurusan.text = item.jurusan.orEmpty()
            binding.root.setOnClickListener { onDetails(item) }
            binding.btnEdit.setOnClickListener { onEdit(item) }
            binding.btnHapus.setOnClickListener { onDelete(item) }
        }
    }
}
