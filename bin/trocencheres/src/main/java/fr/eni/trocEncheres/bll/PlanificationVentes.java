package fr.eni.trocEncheres.bll;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


 //Le "CRON" du projet : chaque nuit à minuit, les ventes changent d'état toutes seules.
 
 
@Component
@EnableScheduling
public class PlanificationVentes {

    private final ArticleAVendreService articleService;

    public PlanificationVentes(ArticleAVendreService articleService) {
        this.articleService = articleService;
    }

    
     //Cron Spring : seconde minute heure jour mois jour-de-semaine -> tous les jours à 00h00.
     //1. on clôture les ventes dont la date de fin est passée 
     //2. on active les ventes dont la date de début est arrivée.
     
    @Scheduled(cron = "0 0 0 * * *")
    public void miseAJourQuotidienne() {
        articleService.cloturerVentes();
        articleService.activerVentes();
    }
}