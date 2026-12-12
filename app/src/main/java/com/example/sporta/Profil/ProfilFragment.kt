package com.example.sporta.Profil

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.sporta.LoginActivity
import com.example.sporta.R
import com.example.sporta.data.Sesi
import com.example.sporta.databinding.FragmentProfilBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfilFragment : Fragment(R.layout.fragment_profil) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentProfilBinding.bind(view)
        val tamu = Sesi.pemilik(requireContext()) == Sesi.TAMU
        b.nama.text = Sesi.nama(requireContext())
        b.status.setText(if (tamu) R.string.mode_tamu else R.string.akun_sporta)
        b.penjelasan.setText(if (tamu) R.string.auth_guest_note else R.string.riwayat_perangkat)
        b.sesi.setText(if (tamu) R.string.masuk_daftar else R.string.keluar)
        b.sesi.setOnClickListener {
            if (tamu) bukaLogin() else MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.konfirmasi_keluar)
                .setPositiveButton(R.string.keluar) { _, _ -> bukaLogin() }
                .setNegativeButton(android.R.string.cancel, null).show()
        }
    }

    private fun bukaLogin() {
        Sesi.keluar(requireContext())
        startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
    }
}
