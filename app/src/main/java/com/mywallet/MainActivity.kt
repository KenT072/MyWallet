package com.mywallet

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.mywallet.databinding.ActivityMainBinding
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sp: SharedPreferences
    var arKategori = ArrayList<DcKategori>()
    var arIncome = ArrayList<DcTransaksi>()
    var arExpense = ArrayList<DcTransaksi>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sp = getSharedPreferences("dataSP", MODE_PRIVATE)
        val gson = Gson()

        val isiKategori = sp.getString("spKategori", null)
        val typeKategori = object : TypeToken<ArrayList<DcKategori>>() {}.type
        if (isiKategori != null) {
            arKategori = gson.fromJson(isiKategori, typeKategori)
        }

        val isiIncome = sp.getString("spIncome", null)
        val typeTransaksi = object : TypeToken<ArrayList<DcTransaksi>>() {}.type
        if (isiIncome != null) {
            arIncome = gson.fromJson(isiIncome, typeTransaksi)
        }

        val isiExpense = sp.getString("spExpense", null)
        if (isiExpense != null) {
            arExpense = gson.fromJson(isiExpense, typeTransaksi)
        }

        if (savedInstanceState == null) {
            replaceFragment(KategoriFragment())
        }

        binding.btnKategori.setOnClickListener {
            replaceFragment(KategoriFragment())
        }

        binding.btnIncome.setOnClickListener {
            replaceFragment(IncomeFragment())
        }

        binding.btnExpense.setOnClickListener {
            replaceFragment(ExpenseFragment())
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()

        fragmentTransaction.replace(R.id.fragment_container, fragment)
        fragmentTransaction.commit()
    }

    fun simpanKeSP() {
        val gson = Gson()

        val jsonKategori = gson.toJson(arKategori)
        val jsonIncome = gson.toJson(arIncome)
        val jsonExpense = gson.toJson(arExpense)

        sp.edit {
            putString("spKategori", jsonKategori)
            putString("spIncome", jsonIncome)
            putString("spExpense", jsonExpense)
        }
    }
}