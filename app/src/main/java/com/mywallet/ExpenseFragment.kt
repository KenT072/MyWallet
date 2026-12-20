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
import com.mywallet.databinding.FragmentExpenseBinding
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

class ExpenseFragment : Fragment() {

    private lateinit var binding: FragmentExpenseBinding
    private lateinit var arKategori: ArrayList<DcKategori>
    private lateinit var arExpense: ArrayList<DcTransaksi>
    private lateinit var adapterExpense: AdapterTransaksi

    private val kategoriExpense = ArrayList<DcKategori>()
    private var posisiEdit = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arKategori = (requireActivity() as MainActivity).arKategori
        arExpense = (requireActivity() as MainActivity).arExpense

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
            { _, selectedYear, selectedMonth, selectedDay -> val tanggal = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                binding.edtTanggal.setText(tanggal)
            },
            year,
            month,
            day
        )

        datePickerDialog.show()
    }

    private fun tampilkanKategori() {
        kategoriExpense.clear()
        val namaKategori = ArrayList<String>()
        for (kategori in arKategori) {
            if (kategori.jenis == "Expense") {
                kategoriExpense.add(kategori)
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
        binding.rvExpense.layoutManager =
            LinearLayoutManager(requireContext())

        adapterExpense = AdapterTransaksi(arExpense, arKategori)

        adapterExpense.setOnItemClickCallback(
            object : AdapterTransaksi.OnItemClickCallback {
                override fun ubahData(pos: Int) {
                    editData(pos)
                }
                override fun delData(pos: Int) {
                    DeleteData(pos)
                }
            }
        )

        binding.rvExpense.adapter = adapterExpense
    }

    private fun tambahData() {
        val keterangan = binding.edtKeterangan.text.toString()
        val nominal = binding.edtNominal.text.toString().toLongOrNull()
        val tanggal = binding.edtTanggal.text.toString()

        if (kategoriExpense.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Buat kategori Expense lebih dulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (keterangan.isBlank() || nominal == null || nominal <= 0) {
            Toast.makeText(
                requireContext(),
                "Keterangan dan nominalnya diisi dengan benar",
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
            kategoriExpense[binding.spKategori.selectedItemPosition]

        val expense = DcTransaksi(
            UUID.randomUUID().toString(),
            kategori.id,
            keterangan,
            nominal,
            tanggal
        )
        arExpense.add(expense)
        adapterExpense.notifyItemInserted(arExpense.size - 1)
        (requireActivity() as MainActivity).simpanKeSP()
        resetForm()
        Toast.makeText(
            requireContext(),
            "Expense berhasil ditambahkan",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun editData(pos: Int) {
        posisiEdit = pos
        val expense = arExpense[pos]
        binding.edtKeterangan.setText(expense.keterangan)
        binding.edtNominal.setText(expense.nominal.toString())
        binding.edtTanggal.setText(expense.tanggal)

        for (i in kategoriExpense.indices) {
            if (kategoriExpense[i].id == expense.idKategori) {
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
        if (kategoriExpense.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Buat kategori Expense lebih dulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (keterangan.isBlank() || nominal == null || nominal <= 0) {
            Toast.makeText(
                requireContext(),
                "Keterangan dan nominal diisi dengan benar",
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
        val kategori = kategoriExpense[binding.spKategori.selectedItemPosition]
        arExpense[posisiEdit].idKategori = kategori.id
        arExpense[posisiEdit].keterangan = keterangan
        arExpense[posisiEdit].nominal = nominal
        arExpense[posisiEdit].tanggal = tanggal
        adapterExpense.notifyItemChanged(posisiEdit)
        (requireActivity() as MainActivity).simpanKeSP()
        resetForm()
        Toast.makeText(
            requireContext(),
            "Expense berhasil diubah",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun DeleteData(pos: Int) {
        arExpense.removeAt(pos)
        adapterExpense.notifyItemRemoved(pos)
        (requireActivity() as MainActivity).simpanKeSP()
        resetForm()
        Toast.makeText(
            requireContext(),
            "Expense berhasil dihapus",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun resetForm() {
        posisiEdit = -1
        binding.edtKeterangan.text.clear()
        binding.edtNominal.text.clear()
        binding.edtTanggal.text.clear()
        if (kategoriExpense.isNotEmpty()) {
            binding.spKategori.setSelection(0)
        }

        binding.btnSimpan.text = "Save"
        binding.btnBatal.visibility = View.GONE
    }
}