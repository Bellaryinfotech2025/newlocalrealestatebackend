package in.bellaryinfotech.com.LreRealStateProject.repository;

import in.bellaryinfotech.com.LreRealStateProject.model.RealStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RealStateRepository extends JpaRepository<RealStateEntity,String> {
}
