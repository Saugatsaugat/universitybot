package com.saugat.universitybot.repository;

import com.saugat.universitybot.model.CrawledPage;
import org.springframework.stereotype.Repository;

@Repository
public interface CrawledPageRepository extends IBaseRepo<CrawledPage, Long> {
}
