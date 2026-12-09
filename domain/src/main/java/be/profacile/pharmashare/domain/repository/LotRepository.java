package be.profacile.pharmashare.domain.repository;
import be.profacile.pharmashare.domain.model.Lot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LotRepository extends JpaRepository <Lot, Long> {
      List<Lot> findByPharmacieId(Long pharmacieId);
}

