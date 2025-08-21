package com.skd.qwikbit.Repository;

import com.skd.qwikbit.models.UrlMapping;
import com.skd.qwikbit.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {
    UrlMapping findByShortUrl (String shortUrl);
    List<UrlMapping> findByUser (User user);


    Optional<UrlMapping> findByShortUrlAndUser(String shortUrl, User user);

    boolean existsByShortUrl(String newShortUrl);
}
