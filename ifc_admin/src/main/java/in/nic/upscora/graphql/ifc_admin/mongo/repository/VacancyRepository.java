package in.nic.upscora.graphql.ifc_admin.mongo.repository;

import java.util.List;

import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import io.quarkus.mongodb.panache.PanacheMongoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ApplicationScoped
public class VacancyRepository implements PanacheMongoRepository<Vacancy> {

    public Vacancy findByVacancyId(String vacancyId) {
        return find("vacancyId", vacancyId).firstResult();
    }

    public Vacancy findByVacancyNumber(String vacancyNumber) {
        return find("vacancyNumber", vacancyNumber).firstResult();
    }

    public List<Vacancy> findAllVacancies() {
        return listAll();
    }

}
