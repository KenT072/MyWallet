package com.mywallet

data class DcTransaksi(
    var id: String,
    var idKategori: String,
    var keterangan: String,
    var nominal: Long,
    var tanggal: String
)
