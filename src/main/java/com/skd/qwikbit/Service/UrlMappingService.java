package com.skd.qwikbit.Service;

import com.skd.qwikbit.Dto.ClickEventDTO;
import com.skd.qwikbit.Dto.UrlMappingDTO;
import com.skd.qwikbit.Repository.ClickEventRepository;
import com.skd.qwikbit.Repository.UrlMappingRepository;
import com.skd.qwikbit.models.ClickEvent;
import com.skd.qwikbit.models.UrlMapping;
import com.skd.qwikbit.models.User;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class UrlMappingService {

    private UrlMappingRepository urlMappingRepository;
    private ClickEventRepository clickEventRepository;



    public UrlMappingDTO createShortUrl(String originalUrl, User user) {
        String shortUrl = generateShortUrl();
        UrlMapping urlMapping = new UrlMapping();
        urlMapping.setOriginalUrl(originalUrl);
        urlMapping.setUser(user);
        urlMapping.setShortUrl(shortUrl);
        urlMapping.setCreatedDate(LocalDateTime.now());
        UrlMapping savedUrlMapping =urlMappingRepository.save(urlMapping);
        return convertToDto(urlMapping);
    }


    private UrlMappingDTO convertToDto(UrlMapping urlMapping){
        UrlMappingDTO urlMappingDTO = new UrlMappingDTO();
        urlMappingDTO.setId(urlMapping.getId());
        urlMappingDTO.setOriginalUrl(urlMapping.getOriginalUrl());
        urlMappingDTO.setShortUrl(urlMapping.getShortUrl());
        urlMappingDTO.setCreatedDate(urlMapping.getCreatedDate());
        urlMappingDTO.setUsername(urlMapping.getUser().getUsername());

/// /neww
        urlMappingDTO.setClickCount((int) clickEventRepository.countByUrlMapping(urlMapping));
        return urlMappingDTO;
    }




    public String generateShortUrl(){
        //String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        String characters = "abcdefghijklmnopqrstuvwxyz";

        Random random = new Random();
        StringBuilder shortUrl = new StringBuilder(5);

        for(int i=0; i<5;i++){
            shortUrl.append(characters.charAt(random.nextInt(characters.length())));
        }

        return shortUrl.toString();
    }


    public List<UrlMappingDTO> getUrlsByUser(User user) {
         return urlMappingRepository.findByUser(user).stream()
                 .map(this:: convertToDto).toList();
    }

    @Transactional
    public boolean deleteShortUrl(String shortUrl, User user) {
        Optional<UrlMapping> urlMappingOpt = urlMappingRepository.findByShortUrlAndUser(shortUrl, user);

        if (urlMappingOpt.isPresent()) {
            UrlMapping urlMapping = urlMappingOpt.get();

            // Delete related click events first
            clickEventRepository.deleteByUrlMapping(urlMapping);

            // Now delete the URL mapping itself
            urlMappingRepository.delete(urlMapping);

            return true;
        }
        return false;
    }




    public List<ClickEventDTO> getClickEventsByDate(String shortUrl, LocalDateTime start, LocalDateTime end) throws Throwable {
        UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl);

        if(urlMapping!=null){

            return clickEventRepository.findByUrlMappingAndClickDateBetween(urlMapping, start, end)
                    .stream()
                    //Grouping the data by clickdate -*/**
                    .collect(Collectors
                            .groupingBy(click -> click.getClickDate().toLocalDate(), Collectors.counting()))
                    .entrySet().stream()
                    .map(entry -> {
                        ClickEventDTO clickEventDTO = new ClickEventDTO();
                        clickEventDTO.setClickDate(entry.getKey());
                        clickEventDTO.setCount(entry.getValue());
                        return clickEventDTO;
                    }).collect(Collectors.toList());  ///collect all the clickEventDTO and make a one list of ClickEventDTO which consist of multiple clickEventDTOs
        }
        return null;
    }




    public Map<LocalDate, Long> getTotalClicksByUserAndDate(User user, LocalDate start, LocalDate end) {

        List<UrlMapping> urlMappings = urlMappingRepository.findByUser(user);
        List<ClickEvent> clickEvents = clickEventRepository.findByUrlMappingAndClickDateBetween(urlMappings, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        return clickEvents.stream()
                .collect(Collectors.groupingBy(click -> click.getClickDate().toLocalDate(), Collectors.counting()));

    }

    public UrlMapping getOriginalUrl(String shortUrl) {
        UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl);
        //.orElseThrow(() -> new RuntimeException("not found")); //new
        if (urlMapping != null) {
            urlMapping.setClickCount(urlMapping.getClickCount() + 1);
            urlMappingRepository.save(urlMapping);

            // Record click event
            ClickEvent clickEvent = new ClickEvent();
            clickEvent.setClickDate(LocalDateTime.now());
            clickEvent.setUrlMapping(urlMapping);
            clickEventRepository.save(clickEvent);
        }
        return urlMapping;
    }

    public Map<LocalDateTime, Long> getTotalClicksByUserAndDateTime(User user, LocalDateTime start, LocalDateTime end) {
        List<UrlMapping> urlMappings = urlMappingRepository.findByUser(user);

        List<ClickEvent> clickEvents = clickEventRepository.findClicksByDateAndTimeRange(urlMappings, start, end);

        return clickEvents.stream()
                .collect(Collectors.groupingBy(click -> click.getClickDate(), Collectors.counting()));
    }


    public UrlMappingDTO updateShortUrl(String shortUrl, String newShortUrl, User user) throws Exception {
        UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl);

        // validate the user ownership
        if(!urlMapping.getUser().getUsername().equals(user.getUsername())){
            throw new RuntimeException("User is not allowed");
        }

        //check the custom url for uniquenesss
        if(urlMappingRepository.existsByShortUrl(newShortUrl)){
            throw new RuntimeException("This url is already taken, please try another one!");
        }

        //
        if(newShortUrl.length()>15){
            throw new Exception("The custom url should be under 15 characters");
        }

        //update the generated short url
        urlMapping.setShortUrl(newShortUrl);
        UrlMapping updatedMapping = urlMappingRepository.save(urlMapping);

        return convertToDto(updatedMapping);
    }
}
