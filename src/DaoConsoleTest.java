import dao.TreatmentDAO;
import model.Treatment;
import java.util.List;

/** Tes DAO lewat console (tanpa GUI): jalankan ini dulu untuk memastikan database dan CRUD beres. */
public class DaoConsoleTest {
    public static void main(String[] args) throws Exception {
        TreatmentDAO dao = new TreatmentDAO();

        int id = dao.insert(new Treatment("Tes Facial", "Facial", 60, 150000));
        System.out.println("[CREATE] id baru = " + id);

        printAll(dao.findAll(""), "[READ] setelah insert");

        int u = dao.update(new Treatment(id, "Tes Facial Premium", "Facial", 75, 200000));
        System.out.println("[UPDATE] baris berubah = " + u);

        int p = dao.adjustPriceByCategory("Facial", 10);
        System.out.println("[TRANSACTION] harga kategori Facial naik 10%, baris = " + p);
        printAll(dao.findAll("Facial"), "[READ] setelah update + naik harga");

        int d = dao.delete(id);
        System.out.println("[DELETE] baris terhapus = " + d);
        printAll(dao.findAll(""), "[READ] setelah delete");
    }

    private static void printAll(List<Treatment> list, String title) {
        System.out.println("== " + title + " (" + list.size() + " baris) ==");
        for (Treatment t : list) {
            System.out.printf("%d | %s | %s | %d mnt | Rp %d%n",
                    t.getId(), t.getNamaPerawatan(), t.getKategori(), t.getDurasiMenit(), t.getHarga());
        }
    }
}
