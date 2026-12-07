package id.ac.stis.mahasiswaapp.repository;

import id.ac.stis.mahasiswaapp.entity.Mahasiswa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

public interface MahasiswaRepository extends JpaRepository<Mahasiswa, String> {
    List<Mahasiswa> findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(
            String nim, String nama
    );

    Page<Mahasiswa> findByNimContainingIgnoreCaseOrNamaContainingIgnoreCase(
            String nim, String nama, Pageable pageable);

    @Query("select m.jurusan as jurusan, count(m) as jumlah " +
            "from Mahasiswa m group by m.jurusan order by m.jurusan")
    List<JurusanCount> countPerJurusan();
}