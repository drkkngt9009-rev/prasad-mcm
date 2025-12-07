package com.revdau.mcm.repository;

import com.revdau.mcm.domain.EmailConfig;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmailConfigRepository extends MongoRepository<EmailConfig, String> {
}
