package com.sensedia.sample.consents.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.sensedia.sample.consents.domain.Consent;

public interface ConsentRepository extends MongoRepository<Consent, String> {

	List<Consent> findAllByOrderByCreationDateDesc();

}
