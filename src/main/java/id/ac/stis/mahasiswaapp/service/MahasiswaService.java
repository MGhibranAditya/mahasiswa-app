package id.ac.stis.mahasiswaapp.service;

import id.ac.stis.mahasiswaapp.entity.Mahasiswa;
import id.ac.stis.mahasiswaapp.repository.JurusanCount;
import id.ac.stis.mahasiswaapp.repository.MahasiswaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
@Service
@Transactional
public class MahasiswaService {
    private final MahasiswaRepository repository;
    public MahasiswaService(MahasiswaRepository repository) {
        this.repository = repository;
    }
    @Transactional(readOnly = true)
    public List<Mahasiswa> findAll() {
        return repository.findAll();
    }
    @Transactional(readOnly = true)
    public Mahasiswa findByNim(String nim) {
        return repository.findById(nim)
                .orElseThrow(() ->
                        new MahasiswaNotFoundException("Mahasiswa tidak ditemukan: " + nim));
    }
    /** Menambah mahasiswa baru; menolak NIM yang sudah dipakai. */
    public Mahasiswa create(Mahasiswa mahasiswa) {
        if (repository.existsById(mahasiswa.getNim())) {
            throw new NimException("NIM " + mahasiswa.getNim() + " sudah digunakan");
        }
        return repository.save(mahasiswa);
    }
    public Mahasiswa update(String nim, Mahasiswa data) {
        Mahasiswa existing = findByNim(nim);
        existing.setNama(data.getNama());
        existing.setJurusan(data.getJurusan());
        existing.setTanggalLahir(data.getTanggalLahir());
        return repository.save(existing);
    }
    public void deleteByNim(String nim) {
        Mahasiswa mahasiswa = findByNim(nim);
        repository.delete(mahasiswa);
    }
    @Transactional(readOnly = true)
    public List<Mahasiswa> search(String keyword) {
        return repository.findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(
                keyword, keyword
        );
    }
    private static final Set<String> KOLOM_URUT = Set.of("nim", "nama", "jurusan", "tanggalLahir");

    @Transactional(readOnly = true)
    public Page<Mahasiswa> findPage(String keyword, int page, int size, String sortBy, String dir) {
        // whitelist kolom agar parameter URL tidak bisa mengurutkan sembarang properti
        String kolom = KOLOM_URUT.contains(sortBy) ? sortBy : "nim";
        Sort sort = "desc".equalsIgnoreCase(dir) ? Sort.by(kolom).descending() : Sort.by(kolom).ascending();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sort);

        if (keyword == null || keyword.isBlank()) {
            return repository.findAll(pageable);
        }
        String k = keyword.trim();
        return repository.findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(k, k, pageable);
    }

    @Transactional(readOnly = true)
    public List<JurusanCount> jumlahPerJurusan() {
        return repository.countPerJurusan();
    }
}