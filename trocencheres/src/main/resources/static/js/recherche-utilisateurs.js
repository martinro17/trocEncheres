document.addEventListener('DOMContentLoaded', () => {

    const champRecherche = document.getElementById('recherche-utilisateur');
    const lignes = document.querySelectorAll('.ligne-utilisateur');
    const aucunResultat = document.getElementById('aucun-resultat');

    champRecherche.addEventListener('input', () => {

        const recherche = champRecherche.value.toLowerCase().trim();
        let nombreResultats = 0;

        lignes.forEach(ligne => {

            const contenu = ligne.textContent.toLowerCase();
            const correspond = contenu.includes(recherche);

            ligne.style.display = correspond ? '' : 'none';

            if (correspond) {
                nombreResultats++;
            }
        });

        aucunResultat.hidden = nombreResultats > 0;
    });
});
