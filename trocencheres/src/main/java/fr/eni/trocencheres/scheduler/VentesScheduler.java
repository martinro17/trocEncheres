package fr.eni.trocencheres.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fr.eni.trocencheres.bll.ArticleAVendreService;

@Component
public class VentesScheduler {

    private final ArticleAVendreService articleAVendreService;

    public VentesScheduler(ArticleAVendreService articleAVendreService) {
        this.articleAVendreService = articleAVendreService;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Paris")
    public void activerVentesChaqueJour() {
        articleAVendreService.activerVentes();
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Paris")
    public void cloturerVentesChaqueJour() {
        articleAVendreService.cloturerVentes();
    }
}
