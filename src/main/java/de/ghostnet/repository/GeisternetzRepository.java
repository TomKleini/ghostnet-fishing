package de.ghostnet.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.NetzStatus;

public interface GeisternetzRepository extends JpaRepository<Geisternetz, Long> {

    List<Geisternetz> findByStatusInOrderByGemeldetAmDesc(Collection<NetzStatus> status);
}
