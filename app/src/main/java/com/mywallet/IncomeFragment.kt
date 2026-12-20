package com.mywallet

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.mywallet.databinding.FragmentIncomeBinding
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

class IncomeFragment : Fragment() {

    private lateinit var binding: FragmentIncomeBinding
    private lateinit var arKategori: ArrayList<DcKategori>
    private lateinit var arIncome: ArrayList<DcTransaksi>
    private lateinit var adapterIncome: AdapterTransaksi

    private val kategoriIncome = ArrayList<DcKategori>()
    private var posisiEdit = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentIncomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arKategori = (requireActivity() as MainActivity).arKategori
        arIncome = (requireActivity() as MainActivity).arIncome
        tampilkanKategori()
        tampilkanData()

        binding.edtTanggal.setOnClickListener {
            pilihTanggal()
        }

        binding.btnSimpan.setOnClickListener {
            if (posisiEdit == -1) {
                tambahData()
            } else {
                SavePerubahan()
            }
        }
        binding.btnBatal.setOnClickListener {
            resetForm()
        }
    }

    private fun pilihTanggal() {
        val calendar = Calendar.getInstance(
            TimeZone.getTimeZone("Asia/Jakarta")
        )
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val tanggal = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                binding.edtTanggal.setText(tanggal)
            },
            year,
            month,
            day
        )

        datePickerDialog.show()
    }

    private fun tampilkanKategori() {
        kategoriIncome.clear()
        val namaKategori = ArrayList<String>()
        for (kategori in arKategori) {
            if (kategori.jenis == "Income") {
                kategoriIncome.add(kategori)
                namaKategori.add(kategori.nama)
            }
        }

        val adapterKategori = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            namaKategori
        )

        adapterKategori.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        binding.spKategori.adapter = adapterKategori
    }

    private fun tampilkanData() {
        binding.rvIncome.layoutManager = LinearLayoutManager(requireContext())
        adapterIncome = AdapterTransaksi(arIncome, arKategori)
        adapterIncome.setOnItemClickCallback(
            object : AdapterTransaksi.OnItemClickCallback {
                override fun ubahData(pos: Int) {
                    editData(pos)
                }
                override fun delData(pos: Int) {
                    DeleteData(pos)
                }
            }
        )
        binding.rvIncome.adapter = adapterIncome
    }

    private fun tambahData() {
        val keterangan = binding.edtKeterangan.text.toString()
        val nominal = binding.edtNominal.text.toString().toLongOrNull()
        val tanggal = binding.edtTanggal.text.toString()

        if (kategoriIncome.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Buat kategori Income dulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (keterangan.isBlank() || nominal == null || nominal <= 0) {
            Toast.makeText(
                requireContext(),
                "Keterangan dan nominal harus diisinya benar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (tanggal.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Pilih tanggal dulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val kategori =
            kategoriIncome[binding.spKategori.selectedItemPosition]
        val income = DcTransaksi(
            UUID.randomUUID().toString(),
            kategori.id,
            keterangan,
            nominal,
            tanggal
        )

        arIncome.add(income)
        adapterIncome.notifyItemInserted(arIncome.size - 1)
        (requireActivity() as MainActivity).simpanKeSP()
        resetForm()
        Toast.makeText(
            requireContext(),
            "Income sukses ditambah",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun editData(pos: Int) {
        posisiEdit = pos
        val income = arIncome[pos]
        binding.edtKeterangan.setText(income.keterangan)
        binding.edtNominal.setText(income.nominal.toString())
        binding.edtTanggal.setText(income.tanggal)

        for (i in kategoriIncome.indices) {
            if (kategoriIncome[i].id == income.idKategori) {
                binding.spKategori.setSelection(i)
                break
            }
        }

        binding.btnSimpan.text = "Update"
        binding.btnBatal.visibility = View.VISIBLE
    }

    private fun SavePerubahan() {
        val keterangan = binding.edtKeterangan.text.toString()
        val nominal = binding.edtNominal.text.toString().toLongOrNull()
        val tanggal = binding.edtTanggal.text.toString()

        if (kategoriIncome.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Buat kategori Income lebih dulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (keterangan.isBlank() || nominal == null || nominal <= 0) {
            Toast.makeText(
                requireContext(),
                "Keterangan dan nominal harus diisi dengan benar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (tanggal.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Pilih tanggal lebih dulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val kategori =
            kategoriIncome[binding.spKategori.selectedItemPosition]

        arIncome[posisiEdit].idKategori = kategori.id
        arIncome[posisiEdit].keterangan = keterangan
        arIncome[posisiEdit].nominal = nominal
        arIncome[posisiEdit].tanggal = tanggal
        adapterIncome.notifyItemChanged(posisiEdit)
        (requireActivity() as MainActivity).simpanKeSP()
        resetForm()
        Toast.makeText(
            requireContext(),
            "Income sukses diubah",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun DeleteData(pos: Int) {
        arIncome.removeAt(pos)
        adapterIncome.notifyItemRemoved(pos)
        (requireActivity() as MainActivity).simpanKeSP()
        resetForm()
        Toast.makeText(
            requireContext(),
            "Income sukses dihapus",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun resetForm() {
        posisiEdit = -1
        binding.edtKeterangan.text.clear()
        binding.edtNominal.text.clear()
        binding.edtTanggal.text.clear()
        if (kategoriIncome.isNotEmpty()) {
            binding.spKategori.setSelection(0)
        }

        binding.btnSimpan.text = "Save"
        binding.btnBatal.visibility = View.GONE
    }
}