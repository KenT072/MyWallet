package com.mywallet

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mywallet.databinding.ItemRecyclerBinding

class AdapterTransaksi(
    private val listTransaksi: ArrayList<DcTransaksi>,
    private val listKategori: ArrayList<DcKategori>
) : RecyclerView.Adapter<AdapterTransaksi.ListViewHolder>() {

    private lateinit var onItemClickCallback: OnItemClickCallback

    interface OnItemClickCallback {
        fun ubahData(pos: Int)
        fun delData(pos: Int)
    }

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    inner class ListViewHolder(val binding: ItemRecyclerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ListViewHolder {

        val binding = ItemRecyclerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ListViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return listTransaksi.size
    }

    override fun onBindViewHolder(
        holder: ListViewHolder,
        position: Int
    ) {
        val transaksi = listTransaksi[position]
        var namaKategori = "Kategori ga ketemu"

        for (kategori in listKategori) {
            if (kategori.id == transaksi.idKategori) {
                namaKategori = kategori.nama
                break
            }
        }

        holder.binding.tvData.text = "${transaksi.keterangan}\n" + "$namaKategori\n" + "Rp ${transaksi.nominal}\n" + transaksi.tanggal
        holder.binding.btnUbah.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized) {
                onItemClickCallback.ubahData(currentPosition)
            }
        }

        holder.binding.btnHapus.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized) {
                onItemClickCallback.delData(currentPosition)
            }
        }
    }
}