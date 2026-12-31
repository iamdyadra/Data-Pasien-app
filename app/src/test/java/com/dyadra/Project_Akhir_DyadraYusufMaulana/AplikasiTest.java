package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SearchView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AplikasiTest {
    private AkunManager akun;
    private DatabaseHelper db;

    @Before
    public void siapkan() {
        Context context = RuntimeEnvironment.getApplication();
        akun = new AkunManager(context);
        db = new DatabaseHelper(context);
    }

    private <T extends Activity> T buka(Class<T> kelas) {
        T activity = Robolectric.buildActivity(kelas).setup().get();
        shadowOf(Looper.getMainLooper()).idle();
        return activity;
    }

    private void login() {
        akun.buatAkun("perawat", "rahasia1");
        assertTrue(akun.masuk("perawat", "rahasia1"));
    }

    private void isiLogin(Activity a, String username, String password) {
        ((EditText) a.findViewById(R.id.etUsername)).setText(username);
        ((EditText) a.findViewById(R.id.etPassword)).setText(password);
        a.findViewById(R.id.btnLogin).performClick();
    }

    private int jumlahTampil(Activity a) {
        return ((RecyclerView) a.findViewById(R.id.recyclerPasien)).getAdapter().getItemCount();
    }

    @Test
    public void akunDibuatSaatPertamaDibuka() {
        MainActivity a = buka(MainActivity.class);
        isiLogin(a, "perawat", "123");
        assertFalse("password pendek ditolak", akun.sudahAdaAkun());

        isiLogin(a, "perawat", "rahasia1");
        assertTrue(akun.sesiAktif());
        Intent berikutnya = shadowOf(a).getNextStartedActivity();
        assertEquals(DashboardActivity.class.getName(), berikutnya.getComponent().getClassName());
    }

    @Test
    public void passwordSalahDitolak() {
        akun.buatAkun("perawat", "rahasia1");
        MainActivity a = buka(MainActivity.class);
        isiLogin(a, "perawat", "salah123");
        assertFalse(akun.sesiAktif());
        assertNull(shadowOf(a).getNextStartedActivity());
    }

    @Test
    public void halamanTerkunciTanpaLogin() {
        DataPasienActivity a = buka(DataPasienActivity.class);
        assertTrue(a.isFinishing());
        assertEquals(MainActivity.class.getName(), shadowOf(a).getNextStartedActivity().getComponent().getClassName());
    }

    @Test
    public void keluarTidakMenghapusAkun() {
        login();
        DashboardActivity a = buka(DashboardActivity.class);
        a.logout();
        assertFalse(akun.sesiAktif());
        assertTrue(akun.masuk("perawat", "rahasia1"));
    }

    @Test
    public void tambahPasienLewatForm() {
        login();
        DataPasienActivity a = buka(DataPasienActivity.class);
        assertEquals(View.VISIBLE, a.findViewById(R.id.textKosong).getVisibility());

        a.findViewById(R.id.fabTambah).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        AlertDialog form = (AlertDialog) ShadowDialog.getLatestDialog();
        assertNotNull(form);
        ((EditText) form.findViewById(R.id.inputNama)).setText("Rina");
        ((EditText) form.findViewById(R.id.inputAlamat)).setText("Tangerang");
        ((EditText) form.findViewById(R.id.inputTanggalLahir)).setText("1999-05-01");
        ((EditText) form.findViewById(R.id.inputKeluhan)).setText("Demam");

        form.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        assertEquals("jenis kelamin wajib dipilih", 0, jumlahTampil(a));

        ((RadioGroup) form.findViewById(R.id.inputJenisKelamin)).check(R.id.radioP);
        form.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, jumlahTampil(a));
        assertEquals(View.GONE, a.findViewById(R.id.textKosong).getVisibility());
        assertFalse(form.isShowing());
    }

    @Test
    public void pencarianMenyaringNama() {
        login();
        db.insertPasien("Rina", "Tangerang", "P", "1999-05-01", "Demam");
        db.insertPasien("Budi", "Jakarta", "L", "1990-01-01", "Batuk");
        DataPasienActivity a = buka(DataPasienActivity.class);
        assertEquals(2, jumlahTampil(a));
        ((SearchView) a.findViewById(R.id.searchView)).setQuery("RIN", false);
        assertEquals(1, jumlahTampil(a));
    }

    @Test
    public void petaTerbukaTanpaIzinLokasi() {
        login();
        MapActivity a = buka(MapActivity.class);
        assertFalse(a.isFinishing());
    }
}
