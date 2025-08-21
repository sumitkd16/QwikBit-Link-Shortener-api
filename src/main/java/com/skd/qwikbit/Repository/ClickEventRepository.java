package com.skd.qwikbit.Repository;

import com.skd.qwikbit.models.ClickEvent;
import com.skd.qwikbit.models.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent,Long> {
    List<ClickEvent> findByUrlMappingAndClickDateBetween(UrlMapping mapping, LocalDateTime startDate, LocalDateTime endDate);


    @Query("SELECT ce FROM ClickEvent ce WHERE ce.urlMapping IN :urlMappings AND ce.clickDate BETWEEN :startDate AND :endDate")
    List<ClickEvent> findByUrlMappingAndClickDateBetween(
            @Param("urlMappings") List<UrlMapping> urlMappings,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);


    void deleteByUrlMapping(UrlMapping urlMapping);

    @Query("SELECT ce FROM ClickEvent ce WHERE ce.urlMapping IN :urlMappings AND ce.clickDate BETWEEN :startDateTime AND :endDateTime")
    List<ClickEvent> findClicksByDateAndTimeRange(
            @Param("urlMappings") List<UrlMapping> urlMappings,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime);



/// //////////////////newww

    long countByUrlMapping(UrlMapping urlMapping);






}
