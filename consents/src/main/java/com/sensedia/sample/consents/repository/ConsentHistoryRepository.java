package com.sensedia.sample.consents.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.sensedia.sample.consents.domain.ConsentHistory;

public interface ConsentHistoryRepository extends MongoRepository<ConsentHistory, String> {

}
